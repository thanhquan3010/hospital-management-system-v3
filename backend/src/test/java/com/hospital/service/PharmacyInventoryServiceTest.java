package com.hospital.service;

import com.hospital.entity.Appointment;
import com.hospital.entity.Medication;
import com.hospital.entity.Prescription;
import com.hospital.entity.PrescriptionItem;
import com.hospital.entity.RxDispense;
import com.hospital.entity.RxDispenseAllocation;
import com.hospital.entity.RxDispenseItem;
import com.hospital.entity.RxInventoryBatch;
import com.hospital.entity.RxStockMovement;
import com.hospital.entity.User;
import com.hospital.enums.RxStockMovementType;
import com.hospital.repository.FacilityRepository;
import com.hospital.repository.MedicationRepository;
import com.hospital.repository.RxInventoryBatchRepository;
import com.hospital.repository.RxStockMovementRepository;
import com.hospital.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PharmacyInventoryServiceTest {

    @Mock
    private RxInventoryBatchRepository rxInventoryBatchRepository;
    @Mock
    private RxStockMovementRepository rxStockMovementRepository;
    @Mock
    private MedicationRepository medicationRepository;
    @Mock
    private FacilityRepository facilityRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private PharmacyInventoryService pharmacyInventoryService;

    @Test
    void allocateForDispense_usesFefoAcrossMultipleBatches() {
        Medication medication = Medication.builder()
                .id(10L)
                .name("Paracetamol 500mg")
                .unit("tablet")
                .build();

        PrescriptionItem prescriptionItem = PrescriptionItem.builder()
                .id(20L)
                .medication(medication)
                .medicationName("Paracetamol 500mg")
                .dosage("1 tablet")
                .frequency("Twice daily")
                .durationDays(3)
                .build();

        RxDispenseItem dispenseItem = RxDispenseItem.builder()
                .id(30L)
                .prescriptionItem(prescriptionItem)
                .medicationName("Paracetamol 500mg")
                .dosage("1 tablet")
                .frequency("Twice daily")
                .durationDays(3)
                .quantityRequired(6)
                .build();

        Appointment appointment = Appointment.builder()
                .id(40L)
                .bookingCode("APP-1001")
                .build();

        Prescription prescription = Prescription.builder()
                .id(50L)
                .appointment(appointment)
                .build();

        RxDispense dispense = RxDispense.builder()
                .id(60L)
                .prescription(prescription)
                .items(new ArrayList<>(List.of(dispenseItem)))
                .build();
        dispenseItem.setDispense(dispense);

        RxInventoryBatch earliestBatch = RxInventoryBatch.builder()
                .id(70L)
                .medication(medication)
                .batchNumber("LOT-A")
                .expiryDate(LocalDate.now().plusDays(5))
                .quantityReceived(4)
                .quantityOnHand(4)
                .build();

        RxInventoryBatch laterBatch = RxInventoryBatch.builder()
                .id(71L)
                .medication(medication)
                .batchNumber("LOT-B")
                .expiryDate(LocalDate.now().plusDays(20))
                .quantityReceived(5)
                .quantityOnHand(5)
                .build();

        User actor = User.builder()
                .id(1L)
                .email("staff@hospital.com")
                .build();

        when(rxInventoryBatchRepository.findAllocatableBatches(eq(10L), isNull(), any(LocalDate.class)))
                .thenReturn(List.of(earliestBatch, laterBatch));
        when(rxStockMovementRepository.save(any(RxStockMovement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        pharmacyInventoryService.allocateForDispense(dispense, actor, actor.getEmail(), "FEFO allocation");

        assertEquals(0, earliestBatch.getQuantityOnHand());
        assertEquals(3, laterBatch.getQuantityOnHand());
        assertEquals(2, dispense.getAllocations().size());
        assertEquals(2, dispenseItem.getAllocations().size());
        assertEquals(6, dispense.getAllocations().stream().mapToInt(RxDispenseAllocation::getQuantityAllocated).sum());

        ArgumentCaptor<RxStockMovement> captor = ArgumentCaptor.forClass(RxStockMovement.class);
        verify(rxStockMovementRepository, times(2)).save(captor.capture());
        assertEquals(RxStockMovementType.ALLOCATION, captor.getAllValues().get(0).getMovementType());
        assertEquals(-4, captor.getAllValues().get(0).getQuantityChange());
        assertEquals(-2, captor.getAllValues().get(1).getQuantityChange());
        verify(auditLogService).logAction(eq("ALLOCATE_STOCK"), eq("RxDispense"), eq(60L), any(String.class));
    }

    @Test
    void releaseAllocationForCancelledDispense_restoresBatchQuantity() {
        Medication medication = Medication.builder()
                .id(10L)
                .name("Paracetamol 500mg")
                .unit("tablet")
                .build();

        RxInventoryBatch batch = RxInventoryBatch.builder()
                .id(70L)
                .medication(medication)
                .batchNumber("LOT-A")
                .expiryDate(LocalDate.now().plusDays(5))
                .quantityReceived(3)
                .quantityOnHand(1)
                .build();

        RxDispenseItem dispenseItem = RxDispenseItem.builder()
                .id(30L)
                .medicationName("Paracetamol 500mg")
                .dosage("1 tablet")
                .frequency("Twice daily")
                .durationDays(3)
                .quantityRequired(2)
                .build();

        Appointment appointment = Appointment.builder()
                .id(40L)
                .bookingCode("APP-1001")
                .build();

        Prescription prescription = Prescription.builder()
                .id(50L)
                .appointment(appointment)
                .build();

        RxDispense dispense = RxDispense.builder()
                .id(60L)
                .prescription(prescription)
                .items(new ArrayList<>(List.of(dispenseItem)))
                .allocations(new ArrayList<>())
                .build();
        dispenseItem.setDispense(dispense);

        RxDispenseAllocation allocation = RxDispenseAllocation.builder()
                .id(80L)
                .dispense(dispense)
                .dispenseItem(dispenseItem)
                .inventoryBatch(batch)
                .quantityAllocated(2)
                .build();

        dispense.getAllocations().add(allocation);
        dispenseItem.getAllocations().add(allocation);

        User actor = User.builder()
                .id(1L)
                .email("staff@hospital.com")
                .build();

        when(rxStockMovementRepository.save(any(RxStockMovement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        pharmacyInventoryService.releaseAllocationForCancelledDispense(dispense, actor, actor.getEmail(), "Cancelled");

        assertEquals(3, batch.getQuantityOnHand());
        assertTrue(dispense.getAllocations().isEmpty());
        assertTrue(dispenseItem.getAllocations().isEmpty());

        ArgumentCaptor<RxStockMovement> captor = ArgumentCaptor.forClass(RxStockMovement.class);
        verify(rxStockMovementRepository).save(captor.capture());
        assertEquals(RxStockMovementType.RETURN, captor.getValue().getMovementType());
        assertEquals(2, captor.getValue().getQuantityChange());
        verify(auditLogService).logAction(eq("RETURN_STOCK"), eq("RxDispense"), eq(60L), any(String.class));
    }
}
