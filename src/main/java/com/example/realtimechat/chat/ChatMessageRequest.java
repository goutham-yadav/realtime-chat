package com.example.realtimechat.chat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ChatMessageRequest(
        @NotNull Long roomId,
        String clientMessageId,
        @NotBlank String content
) {
}

