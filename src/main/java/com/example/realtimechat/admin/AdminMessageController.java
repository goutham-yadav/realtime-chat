package com.example.realtimechat.admin;

import com.example.realtimechat.chat.Message;
import com.example.realtimechat.chat.MessageRepository;
import com.example.realtimechat.chat.MessageStatus;
import com.example.realtimechat.chat.ModerationStatus;
import com.example.realtimechat.moderation.ModerationAction;
import com.example.realtimechat.moderation.ModerationEvent;
import com.example.realtimechat.moderation.ModerationEventRepository;
import com.example.realtimechat.user.User;
import com.example.realtimechat.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/messages")
@RequiredArgsConstructor
public class AdminMessageController {

    private final MessageRepository messageRepository;
    private final ModerationEventRepository moderationEventRepository;
    private final UserRepository userRepository;

    @GetMapping
    public Page<Message> listMessages(@RequestParam Long roomId,
                                      @RequestParam(defaultValue = "0") int page,
                                      @RequestParam(defaultValue = "50") int size) {
        return messageRepository.findByRoomIdOrderByCreatedAtAsc(roomId, PageRequest.of(page, size));
    }

    @PatchMapping("/{id}/delete")
    public ResponseEntity<?> softDelete(@PathVariable Long id,
                                        @RequestBody(required = false) Map<String, String> body,
                                        Authentication authentication) {
        Message message = messageRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Message not found"));
        Long adminId = Long.parseLong(authentication.getName());
        User admin = userRepository.findById(adminId).orElseThrow();

        message.setStatus(MessageStatus.DELETED);
        message.setModerationStatus(ModerationStatus.MANUAL_REVIEWED);
        message.setDeletedBy(admin);
        messageRepository.save(message);

        String reason = body != null ? body.getOrDefault("reason", "deleted by admin") : "deleted by admin";

        ModerationEvent event = ModerationEvent.builder()
                .message(message)
                .user(message.getSender())
                .action(ModerationAction.MANUAL_DELETE)
                .details(reason)
                .performedBy(admin)
                .build();
        moderationEventRepository.save(event);

        return ResponseEntity.ok(Map.of("status", "deleted"));
    }
}

