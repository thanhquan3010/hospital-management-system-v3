package com.hospital.service;

import com.hospital.dto.QueueTicketDTO;
import com.hospital.entity.Appointment;
import com.hospital.entity.QueueTicket;
import com.hospital.enums.QueueStatus;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.QueueTicketRepository;
import com.hospital.event.CheckInCompletedEvent;
import com.hospital.event.QueuePositionChangedEvent;
import org.springframework.context.ApplicationEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class QueueService {

    private final QueueTicketRepository queueTicketRepository;
    private final AppointmentRepository appointmentRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final SimpMessagingTemplate messagingTemplate;

    private static final int AVG_MINUTES_PER_PATIENT = 15;

    @Transactional
    public QueueTicketDTO enqueue(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        LocalDate today = LocalDate.now();

        // Check if already in queue today
        if (queueTicketRepository.findByAppointmentIdAndQueueDate(appointmentId, today).isPresent()) {
            throw new RuntimeException("Appointment is already in today's queue");
        }

        int nextNumber = queueTicketRepository.findMaxQueueNumberByDepartmentAndDate(
                appointment.getDepartment().getId(), today) + 1;

        long waitingCount = queueTicketRepository.countByDepartmentIdAndQueueDateAndStatus(
                appointment.getDepartment().getId(), today, QueueStatus.WAITING);

        QueueTicket ticket = QueueTicket.builder()
                .appointment(appointment)
                .department(appointment.getDepartment())
                .queueNumber(nextNumber)
                .status(QueueStatus.WAITING)
                .queueDate(today)
                .estimatedWaitMinutes((int) (waitingCount * AVG_MINUTES_PER_PATIENT))
                .build();

        QueueTicket saved = queueTicketRepository.save(ticket);

        eventPublisher.publishEvent(new CheckInCompletedEvent(
                this,
                saved.getId(),
                saved.getAppointment().getPatientProfile().getUser().getId(),
                saved.getQueueNumber()));

        messagingTemplate.convertAndSend("/topic/queue/" + saved.getDepartment().getId(), "update");

        return toDTO(saved, 0);
    }

    @Transactional
    public QueueTicketDTO callNext(Long departmentId) {
        LocalDate today = LocalDate.now();
        List<QueueTicket> waiting = queueTicketRepository
                .findByDepartmentIdAndQueueDateAndStatusOrderByQueueNumberAsc(departmentId, today, QueueStatus.WAITING);

        if (waiting.isEmpty()) {
            throw new RuntimeException("No patients waiting in queue");
        }

        QueueTicket next = waiting.get(0);
        next.setStatus(QueueStatus.CALLED);
        next.setCalledAt(LocalDateTime.now());
        QueueTicket saved = queueTicketRepository.save(next);
        messagingTemplate.convertAndSend("/topic/queue/" + saved.getDepartment().getId(), "update");

        // Publish position updates for remaining waiting patients
        for (int i = 1; i < waiting.size(); i++) {
            QueueTicket w = waiting.get(i);
            int newPosition = i; // position is now 1-indexed after removing the called patient
            int estimatedWait = newPosition * AVG_MINUTES_PER_PATIENT;
            w.setEstimatedWaitMinutes(estimatedWait);
            queueTicketRepository.save(w);
            eventPublisher.publishEvent(new QueuePositionChangedEvent(
                    this,
                    w.getId(),
                    w.getAppointment().getPatientProfile().getUser().getId(),
                    departmentId,
                    newPosition,
                    estimatedWait));
        }

        return toDTO(saved, 0);
    }

    @Transactional
    public QueueTicketDTO markServing(Long ticketId) {
        QueueTicket ticket = queueTicketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Queue ticket not found"));
        ticket.setStatus(QueueStatus.SERVING);
        QueueTicket saved = queueTicketRepository.save(ticket);
        messagingTemplate.convertAndSend("/topic/queue/" + saved.getDepartment().getId(), "update");
        return toDTO(saved, 0);
    }

    @Transactional
    public QueueTicketDTO markServed(Long ticketId) {
        QueueTicket ticket = queueTicketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Queue ticket not found"));
        ticket.setStatus(QueueStatus.SERVED);
        ticket.setServedAt(LocalDateTime.now());
        QueueTicket saved = queueTicketRepository.save(ticket);
        messagingTemplate.convertAndSend("/topic/queue/" + saved.getDepartment().getId(), "update");
        return toDTO(saved, 0);
    }

    @Transactional
    public QueueTicketDTO skip(Long ticketId) {
        QueueTicket ticket = queueTicketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Queue ticket not found"));
        ticket.setStatus(QueueStatus.SKIPPED);
        QueueTicket saved = queueTicketRepository.save(ticket);
        messagingTemplate.convertAndSend("/topic/queue/" + saved.getDepartment().getId(), "update");
        return toDTO(saved, 0);
    }

    public List<QueueTicketDTO> getDepartmentQueue(Long departmentId) {
        LocalDate today = LocalDate.now();
        List<QueueTicket> tickets = queueTicketRepository
                .findByDepartmentIdAndQueueDateOrderByQueueNumberAsc(departmentId, today);

        int position = 0;
        List<QueueTicketDTO> dtos = new java.util.ArrayList<>();
        for (QueueTicket t : tickets) {
            if (t.getStatus() == QueueStatus.WAITING) {
                position++;
            }
            dtos.add(toDTO(t, t.getStatus() == QueueStatus.WAITING ? position : 0));
        }
        return dtos;
    }

    public QueueTicketDTO getMyQueuePosition(Long appointmentId) {
        LocalDate today = LocalDate.now();
        QueueTicket ticket = queueTicketRepository.findByAppointmentIdAndQueueDate(appointmentId, today)
                .orElseThrow(() -> new RuntimeException("Not in queue today"));

        // Calculate position
        List<QueueTicket> waiting = queueTicketRepository
                .findByDepartmentIdAndQueueDateAndStatusOrderByQueueNumberAsc(
                        ticket.getDepartment().getId(), today, QueueStatus.WAITING);

        int position = 0;
        for (int i = 0; i < waiting.size(); i++) {
            if (waiting.get(i).getId().equals(ticket.getId())) {
                position = i + 1;
                break;
            }
        }

        return toDTO(ticket, position);
    }

    private QueueTicketDTO toDTO(QueueTicket t, int position) {
        return QueueTicketDTO.builder()
                .id(t.getId())
                .appointmentId(t.getAppointment().getId())
                .patientName(t.getAppointment().getPatientProfile().getFullName())
                .departmentName(t.getDepartment().getName())
                .departmentId(t.getDepartment().getId())
                .doctorName(t.getAppointment().getDoctor().getFullName())
                .queueNumber(t.getQueueNumber())
                .status(t.getStatus())
                .estimatedWaitMinutes(t.getEstimatedWaitMinutes())
                .positionInQueue(position)
                .calledAt(t.getCalledAt())
                .servedAt(t.getServedAt())
                .createdAt(t.getCreatedAt())
                .build();
    }
}
