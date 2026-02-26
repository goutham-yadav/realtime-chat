package com.example.realtimechat.moderation;

import java.time.Instant;

public record ModerationRequest(
        Long userId,
        Long roomId,
        String rawText,
        Instant timestamp
) {
}

