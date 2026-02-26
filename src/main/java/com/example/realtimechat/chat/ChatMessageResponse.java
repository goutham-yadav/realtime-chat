package com.example.realtimechat.chat;

import java.time.Instant;

public record ChatMessageResponse(
        Long id,
        Long roomId,
        Long senderId,
        String senderUsername,
        String content,
        MessageStatus status,
        ModerationStatus moderationStatus,
        String clientMessageId,
        Instant createdAt
) {
}

