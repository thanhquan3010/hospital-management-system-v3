package com.hospital.service;

import com.hospital.dto.PharmacyDispenseDTO;
import com.hospital.dto.PharmacyDispenseStatusUpdateRequest;
import com.hospital.entity.Appointment;
import com.hospital.entity.Doctor;
import com.hospital.entity.PatientProfile;
import com.hospital.entity.Prescription;
import com.hospital.entity.PrescriptionItem;
import com.hospital.entity.RxDispense;
import com.hospital.entity.User;
import com.hospital.enums.Role;
import com.hospital.enums.RxDispenseStatus;
import com.hospital.event.PrescriptionCreatedEvent;
import com.hospital.repository.PrescriptionRepository;
import com.hospital.repository.RxDispenseRepository;
import com.hospital.repository.RxInventoryBatchRepository;
import com.hospital.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PharmacyDispenseServiceTest {

    @Mock
    private RxDispenseRepository rxDispenseRepository;
    @Mock
    private PrescriptionRepository prescriptionRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private AuditLogService auditLogService;
    @Mock
    private NotificationService notificationService;
    @Mock
    private PharmacyInventoryService pharmacyInventoryService;
    @Mock
    private RxInventoryBatchRepository rxInventoryBatchRepository;

    @InjectMocks
    private PharmacyDispenseService pharmacyDispenseService;

    private Prescription prescription;
    private User patientUser;

    @BeforeEach
    void setUp() {
        patientUser = User.builder()
                .id(30L)
                .email("patient@example.com")
                .role(Role.PATIENT)
                .build();

        PatientProfile patientProfile = PatientProfile.builder()
                .id(20L)
                .fullName("John Doe")
                .user(patientUser)
                .build();

        Doctor doctor = Doctor.builder()
                .id(10L)
                .fullName("Dr. House")
                .build();

        Appointment appointment = Appointment.builder()
                .id(40L)
                .bookingCode("APP-1001")
                .patientProfile(patientProfile)
                .doctor(doctor)
                .build();

        PrescriptionItem item = PrescriptionItem.builder()
                .id(50L)
                .medicationName("Paracetamol 500mg")
                .dosage("1 tablet")
                .frequency("Twice daily")
                .durationDays(5)
                .instructions("After meals")
                .build();

        List<PrescriptionItem> items = new ArrayList<>();
        items.add(item);

        prescription = Prescription.builder()
                .id(60L)
                .appointment(appointment)
                .patientProfile(patientProfile)
                .doctor(doctor)
                .diagnosis("Seasonal Flu")
                .items(items)
                .build();

        item.setPrescription(prescription);
    }

    @Test
    void handlePrescriptionCreated_createsDispenseQueueAndNotifiesStaff() {
        User adminUser = User.builder().id(1L).email("admin@hospital.com").role(Role.ADMIN).build();

        when(rxDispenseRepository.existsByPrescriptionId(60L)).thenReturn(false);
        when(prescriptionRepository.findById(60L)).thenReturn(Optional.of(prescription));
        when(rxDispenseRepository.save(any(RxDispense.class))).thenAnswer(invocation -> {
            RxDispense dispense = invocation.getArgument(0);
            dispense.setId(70L);
            return dispense;
        });
        when(userRepository.findByRoleIn(anyCollection())).thenReturn(List.of(adminUser));

        pharmacyDispenseService.handlePrescriptionCreated(new PrescriptionCreatedEvent(this, 60L, patientUser.getId()));

        ArgumentCaptor<RxDispense> captor = ArgumentCaptor.forClass(RxDispense.class);
        verify(rxDispenseRepository).save(captor.capture());

        RxDispense savedDispense = captor.getValue();
        assertEquals(RxDispenseStatus.PENDING_VERIFICATION, savedDispense.getStatus());
        assertEquals(1, savedDispense.getItems().size());
        assertNotNull(savedDispense.getItems().get(0).getDispense());
        assertEquals("Paracetamol 500mg", savedDispense.getItems().get(0).getMedicationName());

        verify(auditLogService).logAction(eq("CREATE"), eq("RxDispense"), anyLong(), anyString());
        verify(notificationService).createNotification(
                eq(adminUser.getId()),
                eq(com.hospital.enums.NotificationType.SYSTEM_ALERT),
                eq("Prescription queued for pharmacy"),
                anyString(),
                eq(70L),
                eq("RX_DISPENSE"));
    }

    @Test
    void updateStatus_marksReadyForPickupAndNotifiesPatient() {
        User staffUser = User.builder().id(2L).email("staff@hospital.com").role(Role.STAFF).build();
        RxDispense dispense = RxDispense.builder()
                .id(70L)
                .prescription(prescription)
                .status(RxDispenseStatus.VERIFIED)
                .build();

        when(rxDispenseRepository.findById(70L)).thenReturn(Optional.of(dispense));
        when(userRepository.findById(2L)).thenReturn(Optional.of(staffUser));
        when(rxDispenseRepository.save(any(RxDispense.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PharmacyDispenseDTO result = pharmacyDispenseService.updateStatus(
                70L,
                2L,
                "staff@hospital.com",
                PharmacyDispenseStatusUpdateRequest.builder()
                        .status(RxDispenseStatus.READY_FOR_PICKUP)
                        .build());

        assertEquals(RxDispenseStatus.READY_FOR_PICKUP, result.getStatus());
        assertEquals("staff@hospital.com", result.getProcessedByEmail());
        assertNotNull(result.getReadyAt());
        assertNull(result.getDispensedAt());

        verify(auditLogService, times(1)).logAction(eq("UPDATE_STATUS"), eq("RxDispense"), eq(70L), anyString());
        verify(pharmacyInventoryService).allocateForDispense(eq(dispense), eq(staffUser), eq("staff@hospital.com"), isNull());
        verify(notificationService).createNotification(
                eq(patientUser.getId()),
                eq(com.hospital.enums.NotificationType.PRESCRIPTION_READY),
                eq("Prescription ready for pickup"),
                anyString(),
                eq(prescription.getId()),
                eq("PRESCRIPTION"));
    }
}
