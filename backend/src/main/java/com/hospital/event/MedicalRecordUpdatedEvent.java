package com.hospital.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * Published when a medical record is created or updated,
 * triggering Clinical Decision Support checks and analytics updates.
 */
@Getter
public class MedicalRecordUpdatedEvent extends ApplicationEvent {
    private final Long recordId;
    private final Long patientProfileId;
    private final Long patientUserId;
    private final Long doctorId;
    private final String diagnosis;

    public MedicalRecordUpdatedEvent(Object source, Long recordId, Long patientProfileId,
            Long patientUserId, Long doctorId, String diagnosis) {
        super(source);
        this.recordId = recordId;
        this.patientProfileId = patientProfileId;
        this.patientUserId = patientUserId;
        this.doctorId = doctorId;
        this.diagnosis = diagnosis;
    }
}
