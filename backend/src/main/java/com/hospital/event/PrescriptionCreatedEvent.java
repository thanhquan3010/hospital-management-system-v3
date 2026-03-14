package com.hospital.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class PrescriptionCreatedEvent extends ApplicationEvent {
    private final Long prescriptionId;
    private final Long patientUserId;

    public PrescriptionCreatedEvent(Object source, Long prescriptionId, Long patientUserId) {
        super(source);
        this.prescriptionId = prescriptionId;
        this.patientUserId = patientUserId;
    }
}
