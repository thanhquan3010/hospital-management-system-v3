package com.hospital.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReferenceDocumentLinkRequest {
    @NotNull(message = "File metadata id is required")
    private Long fileMetadataId;

    @NotBlank(message = "Domain type is required")
    private String domainType;

    @NotNull(message = "Domain entity id is required")
    private Long domainEntityId;

    private String label;
}
