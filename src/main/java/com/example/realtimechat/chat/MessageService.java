package com.example.realtimechat.chat;

import com.example.realtimechat.moderation.*;
import com.example.realtimechat.moderation.RateLimitService;
import com.example.realtimechat.moderation.UserRestrictionService;
import com.example.realtimechat.user.User;
import com.example.realtimechat.user.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageRepository messageRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;
    private final ModerationEngine moderationEngine;
    private final ModerationEventRepository moderationEventRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final RateLimitService rateLimitService;
    private final UserRestrictionService userRestrictionService;

    private static final int MESSAGES_PER_MINUTE = 60;

    @Transactional
    public ChatMessageResponse sendMessage(Long userId, Long roomId, String content, String clientMessageId) {
        User sender = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new IllegalArgumentException("Room not found"));

        if (userRestrictionService.isBanned(userId, roomId)) {
            throw new IllegalStateException("User is banned");
        }
        if (userRestrictionService.isMuted(userId, roomId)) {
            throw new IllegalStateException("User is muted");
        }

        String rateKey = "msg:" + roomId + ":" + userId;
        if (!rateLimitService.isAllowed(rateKey, MESSAGES_PER_MINUTE)) {
            throw new IllegalStateException("Rate limit exceeded");
        }

        ModerationResult moderationResult = moderationEngine.evaluate(
                new ModerationRequest(userId, roomId, content, Instant.now())
        );

        MessageStatus status;
        ModerationStatus moderationStatus;
        String sanitized;
        String reason = null;

        switch (moderationResult.decision()) {
            case ALLOW -> {
                status = MessageStatus.VISIBLE;
                moderationStatus = ModerationStatus.NONE;
                sanitized = content;
            }
            case MASK -> {
                status = MessageStatus.MASKED;
                moderationStatus = ModerationStatus.AUTO_FLAGGED;
                sanitized = moderationResult.sanitizedText();
                reason = "Profanity masked: " + String.join(",", moderationResult.matchedTerms());
            }
            case BLOCK -> {
                status = MessageStatus.BLOCKED;
                moderationStatus = ModerationStatus.AUTO_BLOCKED;
                sanitized = "";
                reason = "Message blocked by moderation: " + String.join(",", moderationResult.matchedTerms());
            }
            default -> throw new IllegalStateException("Unexpected value: " + moderationResult.decision());
        }

        Message message = Message.builder()
                .room(room)
                .sender(sender)
                .rawContent(content)
                .sanitizedContent(sanitized)
                .status(status)
                .moderationStatus(moderationStatus)
                .moderationReason(reason)
                .build();

        messageRepository.save(message);

        if (moderationResult.decision() != ModerationDecision.ALLOW) {
            ModerationEvent event = ModerationEvent.builder()
                    .message(message)
                    .user(sender)
                    .action(moderationResult.decision() == ModerationDecision.BLOCK
                            ? ModerationAction.AUTO_BLOCK
                            : ModerationAction.AUTO_MASK)
                    .details(reason)
                    .build();
            moderationEventRepository.save(event);
        }

        ChatMessageResponse response = new ChatMessageResponse(
                message.getId(),
                room.getId(),
                sender.getId(),
                sender.getUsername(),
                sanitized,
                status,
                moderationStatus,
                clientMessageId,
                message.getCreatedAt()
        );

        if (status != MessageStatus.BLOCKED) {
            messagingTemplate.convertAndSend("/topic/rooms." + roomId, response);
        }

        return response;
    }
}

