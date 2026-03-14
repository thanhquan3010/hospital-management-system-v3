package com.hospital.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class AppointmentCreatedEvent extends ApplicationEvent {
    private final Long appointmentId;
    private final Long patientUserId;
    private final String doctorName;
    private final String appointmentDate;

    public AppointmentCreatedEvent(Object source, Long appointmentId, Long patientUserId, String doctorName,
            String appointmentDate) {
        super(source);
        this.appointmentId = appointmentId;
        this.patientUserId = patientUserId;
        this.doctorName = doctorName;
        this.appointmentDate = appointmentDate;
    }
}
