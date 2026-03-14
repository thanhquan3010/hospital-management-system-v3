package com.hospital.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class CheckInCompletedEvent extends ApplicationEvent {
    private final Long queueTicketId;
    private final Long patientUserId;
    private final Integer queueNumber;

    public CheckInCompletedEvent(Object source, Long queueTicketId, Long patientUserId, Integer queueNumber) {
        super(source);
        this.queueTicketId = queueTicketId;
        this.patientUserId = patientUserId;
        this.queueNumber = queueNumber;
    }
}
