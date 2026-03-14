package com.hospital.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.time.LocalDate;

/**
 * Published when a staff credential is approaching expiry or has expired,
 * triggering scheduling blocks and admin notifications.
 */
@Getter
public class CredentialExpiringEvent extends ApplicationEvent {
    private final Long credentialId;
    private final Long staffUserId;
    private final String credentialType;
    private final LocalDate expiryDate;
    private final boolean alreadyExpired;

    public CredentialExpiringEvent(Object source, Long credentialId, Long staffUserId,
            String credentialType, LocalDate expiryDate, boolean alreadyExpired) {
        super(source);
        this.credentialId = credentialId;
        this.staffUserId = staffUserId;
        this.credentialType = credentialType;
        this.expiryDate = expiryDate;
        this.alreadyExpired = alreadyExpired;
    }
}
