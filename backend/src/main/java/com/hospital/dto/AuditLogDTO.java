package com.hospital.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLogDTO {
    private Long id;
    private String action;
    private String entityName;
    private Long entityId;
    private Long userId;
    private String username;
    private String details;
    private LocalDateTime createdAt;
}
