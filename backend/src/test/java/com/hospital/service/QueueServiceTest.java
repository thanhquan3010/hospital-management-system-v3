package com.hospital.service;

import com.hospital.dto.QueueTicketDTO;
import com.hospital.entity.*;
import com.hospital.enums.QueueStatus;
import com.hospital.event.CheckInCompletedEvent;
import com.hospital.event.QueuePositionChangedEvent;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.QueueTicketRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class QueueServiceTest {

    @Mock private QueueTicketRepository queueTicketRepository;
    @Mock private AppointmentRepository appointmentRepository;
    @Mock private ApplicationEventPublisher eventPublisher;
    @Mock private SimpMessagingTemplate messagingTemplate;

    @InjectMocks private QueueService queueService;

    private Appointment appointment;
    private Department department;
    private PatientProfile patient;

    @BeforeEach
    void setUp() {
        User user = new User();
        user.setId(1L);

        patient = new PatientProfile();
        patient.setId(10L);
        patient.setUser(user);
        patient.setFullName("John Doe");

        department = new Department();
        department.setId(1L);
        department.setName("Cardiology");

        Doctor doctor = new Doctor();
        doctor.setId(20L);
        doctor.setFullName("Dr. Smith");
        doctor.setDepartment(department);

        appointment = new Appointment();
        appointment.setId(100L);
        appointment.setPatientProfile(patient);
        appointment.setDoctor(doctor);
        appointment.setDepartment(department);
    }

    @Test
    void enqueue_Success() {
        when(appointmentRepository.findById(100L)).thenReturn(Optional.of(appointment));
        when(queueTicketRepository.findByAppointmentIdAndQueueDate(eq(100L), any(LocalDate.class)))
                .thenReturn(Optional.empty());
        when(queueTicketRepository.findMaxQueueNumberByDepartmentAndDate(eq(1L), any(LocalDate.class)))
                .thenReturn(0);
        when(queueTicketRepository.countByDepartmentIdAndQueueDateAndStatus(eq(1L), any(LocalDate.class), eq(QueueStatus.WAITING)))
                .thenReturn(0L);
        when(queueTicketRepository.save(any(QueueTicket.class))).thenAnswer(inv -> {
            QueueTicket t = inv.getArgument(0);
            t.setId(1L);
            return t;
        });

        QueueTicketDTO result = queueService.enqueue(100L);

        assertNotNull(result);
        assertEquals(1, result.getQueueNumber());
        verify(eventPublisher).publishEvent(any(CheckInCompletedEvent.class));
        verify(messagingTemplate).convertAndSend(eq("/topic/queue/1"), eq("update"));
    }

    @Test
    void enqueue_Fails_WhenAlreadyInQueue() {
        when(appointmentRepository.findById(100L)).thenReturn(Optional.of(appointment));
        when(queueTicketRepository.findByAppointmentIdAndQueueDate(eq(100L), any(LocalDate.class)))
                .thenReturn(Optional.of(new QueueTicket()));

        assertThrows(RuntimeException.class, () -> queueService.enqueue(100L));
    }

    @Test
    void callNext_Success_PublishesPositionEvents() {
        QueueTicket t1 = QueueTicket.builder().id(1L).appointment(appointment).department(department)
                .queueNumber(1).status(QueueStatus.WAITING).build();
        QueueTicket t2 = QueueTicket.builder().id(2L).appointment(appointment).department(department)
                .queueNumber(2).status(QueueStatus.WAITING).estimatedWaitMinutes(15).build();

        when(queueTicketRepository.findByDepartmentIdAndQueueDateAndStatusOrderByQueueNumberAsc(
                eq(1L), any(LocalDate.class), eq(QueueStatus.WAITING)))
                .thenReturn(List.of(t1, t2));
        when(queueTicketRepository.save(any(QueueTicket.class))).thenAnswer(inv -> inv.getArgument(0));

        queueService.callNext(1L);

        assertEquals(QueueStatus.CALLED, t1.getStatus());
        assertNotNull(t1.getCalledAt());
        verify(eventPublisher).publishEvent(any(QueuePositionChangedEvent.class));
    }

    @Test
    void callNext_Fails_WhenNoWaiting() {
        when(queueTicketRepository.findByDepartmentIdAndQueueDateAndStatusOrderByQueueNumberAsc(
                eq(1L), any(LocalDate.class), eq(QueueStatus.WAITING)))
                .thenReturn(List.of());

        assertThrows(RuntimeException.class, () -> queueService.callNext(1L));
    }
}
