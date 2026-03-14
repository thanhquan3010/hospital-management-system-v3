package com.hospital.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReferenceDocumentLinkDTO {
    private Long id;
    private Long fileMetadataId;
    private String originalName;
    private String storedName;
    private String contentType;
    private String url;
    private String domainType;
    private Long domainEntityId;
    private String label;
    private String linkedByEmail;
    private LocalDateTime createdAt;
}
