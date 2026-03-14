package com.hospital.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class LabResultCreatedEvent extends ApplicationEvent {
    private final Long resultId;
    private final Long patientUserId;
    private final String testName;

    public LabResultCreatedEvent(Object source, Long resultId, Long patientUserId, String testName) {
        super(source);
        this.resultId = resultId;
        this.patientUserId = patientUserId;
        this.testName = testName;
    }
}
