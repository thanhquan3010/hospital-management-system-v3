package com.hospital.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * Published when a lab result is flagged as abnormal,
 * triggering follow-up appointment suggestions and doctor notifications.
 */
@Getter
public class LabResultAbnormalEvent extends ApplicationEvent {
    private final Long resultId;
    private final Long patientUserId;
    private final Long doctorId;
    private final String testName;
    private final String abnormalFlag;

    public LabResultAbnormalEvent(Object source, Long resultId, Long patientUserId,
            Long doctorId, String testName, String abnormalFlag) {
        super(source);
        this.resultId = resultId;
        this.patientUserId = patientUserId;
        this.doctorId = doctorId;
        this.testName = testName;
        this.abnormalFlag = abnormalFlag;
    }
}
