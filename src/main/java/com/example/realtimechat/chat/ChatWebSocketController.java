package com.example.realtimechat.chat;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class ChatWebSocketController {

    private final MessageService messageService;

    @MessageMapping("/rooms.{roomId}.send")
    public void sendMessage(@DestinationVariable Long roomId,
                            @Valid @Payload ChatMessageRequest request,
                            SimpMessageHeaderAccessor headers) {
        String principalName = headers.getUser() != null ? headers.getUser().getName() : null;
        if (principalName == null) {
            throw new IllegalStateException("Unauthenticated WebSocket user");
        }
        Long userId = Long.parseLong(principalName);
        if (!roomId.equals(request.roomId())) {
            throw new IllegalArgumentException("Room id mismatch");
        }
        messageService.sendMessage(userId, roomId, request.content(), request.clientMessageId());
    }
}

