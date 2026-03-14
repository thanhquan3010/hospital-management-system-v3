package com.hospital.security;

import com.hospital.entity.Appointment;
import com.hospital.entity.Invoice;
import com.hospital.entity.LabResult;
import com.hospital.entity.MedicalRecord;
import com.hospital.entity.Message;
import com.hospital.entity.Notification;
import com.hospital.entity.Payment;
import com.hospital.repository.AppointmentRepository;
import com.hospital.entity.PatientProfile;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.InvoiceRepository;
import com.hospital.repository.LabResultRepository;
import com.hospital.repository.MedicalRecordRepository;
import com.hospital.repository.MessageRepository;
import com.hospital.repository.NotificationRepository;
import com.hospital.repository.PatientProfileRepository;
import com.hospital.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service("securityService")
@RequiredArgsConstructor
public class SecurityService {

    private final AppointmentRepository appointmentRepository;
    private final PatientProfileRepository patientProfileRepository;
    private final DoctorRepository doctorRepository;
    private final MedicalRecordRepository medicalRecordRepository;
    private final LabResultRepository labResultRepository;
    private final PaymentRepository paymentRepository;
    private final InvoiceRepository invoiceRepository;
    private final NotificationRepository notificationRepository;
    private final MessageRepository messageRepository;

    public boolean isOwnUser(Long targetUserId) {
        Long currentUserId = getCurrentUserId();
        if (currentUserId == null)
            return false;
        return currentUserId.equals(targetUserId);
    }

    public boolean isOwnProfile(Long patientProfileId) {
        Long currentUserId = getCurrentUserId();
        if (currentUserId == null)
            return false;

        PatientProfile profile = patientProfileRepository.findById(patientProfileId).orElse(null);
        if (profile == null)
            return false;

        return currentUserId.equals(profile.getUser().getId());
    }

    public boolean hasPatientRelationship(Long patientProfileId) {
        Long currentUserId = getCurrentUserId();
        if (currentUserId == null)
            return false;

        List<Appointment> relationship = appointmentRepository.findByDoctorUserIdAndPatientProfileId(currentUserId,
                patientProfileId);
        return !relationship.isEmpty();
    }

    public boolean isParticipantInConversation(Long otherUserId) {
        Long currentUserId = getCurrentUserId();
        if (currentUserId == null)
            return false;
        return !currentUserId.equals(otherUserId);
    }

    public boolean canAccessAppointment(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId).orElse(null);
        if (appointment == null) {
            return false;
        }

        Long currentUserId = getCurrentUserId();
        if (currentUserId == null) {
            return false;
        }

        return currentUserId.equals(appointment.getPatientProfile().getUser().getId())
                || (appointment.getDoctor() != null
                        && appointment.getDoctor().getUser() != null
                        && currentUserId.equals(appointment.getDoctor().getUser().getId()));
    }

    public boolean isAppointmentOwner(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId).orElse(null);
        Long currentUserId = getCurrentUserId();
        return appointment != null
                && currentUserId != null
                && currentUserId.equals(appointment.getPatientProfile().getUser().getId());
    }

    public boolean isAssignedDoctorForAppointment(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId).orElse(null);
        Long currentUserId = getCurrentUserId();
        return appointment != null
                && currentUserId != null
                && appointment.getDoctor() != null
                && appointment.getDoctor().getUser() != null
                && currentUserId.equals(appointment.getDoctor().getUser().getId());
    }

    public boolean canAccessMedicalRecord(Long medicalRecordId) {
        MedicalRecord record = medicalRecordRepository.findById(medicalRecordId).orElse(null);
        return record != null
                && (isOwnProfile(record.getPatientProfile().getId())
                        || hasPatientRelationship(record.getPatientProfile().getId()));
    }

    public boolean canAccessLabResult(Long labResultId) {
        LabResult result = labResultRepository.findById(labResultId).orElse(null);
        return result != null
                && (isOwnProfile(result.getPatientProfile().getId())
                        || hasPatientRelationship(result.getPatientProfile().getId()));
    }

    public boolean canAccessPayment(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId).orElse(null);
        return payment != null && canAccessAppointment(payment.getAppointment().getId());
    }

    public boolean canAccessInvoice(Long invoiceId) {
        Invoice invoice = invoiceRepository.findById(invoiceId).orElse(null);
        return invoice != null && isOwnProfile(invoice.getPatientProfile().getId());
    }

    public boolean ownsNotification(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId).orElse(null);
        Long currentUserId = getCurrentUserId();
        return notification != null
                && currentUserId != null
                && currentUserId.equals(notification.getUser().getId());
    }

    public boolean isMessageReceiver(Long messageId) {
        Message message = messageRepository.findById(messageId).orElse(null);
        Long currentUserId = getCurrentUserId();
        return message != null
                && currentUserId != null
                && currentUserId.equals(message.getReceiver().getId());
    }

    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth.getPrincipal().equals("anonymousUser")) {
            return null;
        }

        try {
            UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
            return userDetails.getId();
        } catch (ClassCastException e) {
            return null;
        }
    }
}
