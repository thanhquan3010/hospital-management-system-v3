package com.hospital.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConversationDTO {
    private Long userId;
    private String userName;
    private String userRole;
    private String lastMessage;
    private LocalDateTime lastMessageTime;
    private long unreadCount;
}
