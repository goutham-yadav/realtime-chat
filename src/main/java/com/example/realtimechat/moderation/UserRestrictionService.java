package com.example.realtimechat.moderation;

import com.example.realtimechat.chat.Room;
import com.example.realtimechat.chat.RoomRepository;
import com.example.realtimechat.user.User;
import com.example.realtimechat.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserRestrictionService {

    private final UserBanRepository banRepository;
    private final UserMuteRepository muteRepository;
    private final UserRepository userRepository;
    private final RoomRepository roomRepository;

    public boolean isBanned(Long userId, Long roomId) {
        List<UserBan> bans = banRepository.findActiveBans(userId, Instant.now());
        for (UserBan ban : bans) {
            if (ban.getScope() == UserRestrictionScope.GLOBAL) {
                return true;
            }
            if (ban.getScope() == UserRestrictionScope.ROOM &&
                    ban.getRoom() != null &&
                    ban.getRoom().getId().equals(roomId)) {
                return true;
            }
        }
        return false;
    }

    public boolean isMuted(Long userId, Long roomId) {
        List<UserMute> mutes = muteRepository.findActiveMutes(userId, Instant.now());
        for (UserMute mute : mutes) {
            if (mute.getScope() == UserRestrictionScope.GLOBAL) {
                return true;
            }
            if (mute.getScope() == UserRestrictionScope.ROOM &&
                    mute.getRoom() != null &&
                    mute.getRoom().getId().equals(roomId)) {
                return true;
            }
        }
        return false;
    }

    public UserBan banUser(Long targetUserId, UserRestrictionScope scope, Long roomId, String reason, Long performedById) {
        User target = userRepository.findById(targetUserId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Room room = null;
        if (scope == UserRestrictionScope.ROOM && roomId != null) {
            room = roomRepository.findById(roomId)
                    .orElseThrow(() -> new IllegalArgumentException("Room not found"));
        }
        User performedBy = performedById != null
                ? userRepository.findById(performedById).orElse(null)
                : null;
        UserBan ban = UserBan.builder()
                .user(target)
                .scope(scope)
                .room(room)
                .reason(reason)
                .createdBy(performedBy)
                .build();
        return banRepository.save(ban);
    }

    public UserMute muteUser(Long targetUserId, UserRestrictionScope scope, Long roomId, String reason, Long performedById) {
        User target = userRepository.findById(targetUserId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Room room = null;
        if (scope == UserRestrictionScope.ROOM && roomId != null) {
            room = roomRepository.findById(roomId)
                    .orElseThrow(() -> new IllegalArgumentException("Room not found"));
        }
        User performedBy = performedById != null
                ? userRepository.findById(performedById).orElse(null)
                : null;
        UserMute mute = UserMute.builder()
                .user(target)
                .scope(scope)
                .room(room)
                .reason(reason)
                .createdBy(performedBy)
                .build();
        return muteRepository.save(mute);
    }
}

