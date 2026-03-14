package com.hospital.controller;

import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import lombok.RequiredArgsConstructor;

import java.util.Map;

@Controller
@RequiredArgsConstructor
public class WebSocketController {

    private final SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/chat.typing.{receiverId}")
    public void handleTypingIndicator(@DestinationVariable Long receiverId, Map<String, Object> payload) {
        // payload expects {"senderId": 123, "isTyping": true}
        messagingTemplate.convertAndSend("/topic/typing/" + receiverId, payload);
    }
}
