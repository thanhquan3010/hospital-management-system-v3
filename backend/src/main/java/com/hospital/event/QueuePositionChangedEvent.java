package com.hospital.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * Published when a patient's queue position changes significantly,
 * enabling real-time notifications (e.g., "Your turn in ~5 min").
 */
@Getter
public class QueuePositionChangedEvent extends ApplicationEvent {
    private final Long queueTicketId;
    private final Long patientUserId;
    private final Long departmentId;
    private final Integer currentPosition;
    private final Integer estimatedWaitMinutes;

    public QueuePositionChangedEvent(Object source, Long queueTicketId, Long patientUserId,
            Long departmentId, Integer currentPosition, Integer estimatedWaitMinutes) {
        super(source);
        this.queueTicketId = queueTicketId;
        this.patientUserId = patientUserId;
        this.departmentId = departmentId;
        this.currentPosition = currentPosition;
        this.estimatedWaitMinutes = estimatedWaitMinutes;
    }
}
