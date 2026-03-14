package com.hospital.service;

import com.hospital.entity.Appointment;
import com.hospital.entity.AppointmentSlot;
import com.hospital.enums.AppointmentStatus;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.AppointmentSlotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AutoRescheduleService {

    private final AppointmentRepository appointmentRepository;
    private final AppointmentSlotRepository appointmentSlotRepository;
    private final AuditLogService auditLogService;

    @Transactional
    public void massCancelAndReschedule(Long doctorId, LocalDate cancelDate) {
        List<AppointmentSlot> slots = appointmentSlotRepository
                .findByDoctorScheduleDoctorIdAndDoctorScheduleWorkDate(doctorId, cancelDate);

        for (AppointmentSlot slot : slots) {
            List<Appointment> appointments = appointmentRepository.findBySlotId(slot.getId());

            for (Appointment appt : appointments) {
                if (appt.getStatus() == AppointmentStatus.CONFIRMED || appt.getStatus() == AppointmentStatus.PENDING) {
                    appt.setStatus(AppointmentStatus.CANCELLED);
                    appointmentRepository.save(appt);
                    auditLogService.logAction("CANCEL", "Appointment", appt.getId(),
                            "Auto-cancelled due to doctor unavailability on " + cancelDate);
                    // Emit notification/email here in a real implementation
                }
            }
            appointmentSlotRepository.delete(slot);
        }
    }
}
