package com.hospital.controller;

import com.hospital.dto.QueueTicketDTO;
import com.hospital.service.QueueService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/queue")
@RequiredArgsConstructor
public class QueueController {

    private final QueueService queueService;

    @PostMapping("/enqueue/{appointmentId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<QueueTicketDTO> enqueue(@PathVariable Long appointmentId) {
        return ResponseEntity.ok(queueService.enqueue(appointmentId));
    }

    @PatchMapping("/call-next/{departmentId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<QueueTicketDTO> callNext(@PathVariable Long departmentId) {
        return ResponseEntity.ok(queueService.callNext(departmentId));
    }

    @PatchMapping("/{id}/serving")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF') or hasRole('DOCTOR')")
    public ResponseEntity<QueueTicketDTO> markServing(@PathVariable Long id) {
        return ResponseEntity.ok(queueService.markServing(id));
    }

    @PatchMapping("/{id}/served")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF') or hasRole('DOCTOR')")
    public ResponseEntity<QueueTicketDTO> markServed(@PathVariable Long id) {
        return ResponseEntity.ok(queueService.markServed(id));
    }

    @PatchMapping("/{id}/skip")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<QueueTicketDTO> skip(@PathVariable Long id) {
        return ResponseEntity.ok(queueService.skip(id));
    }

    @GetMapping("/department/{departmentId}")
    public ResponseEntity<List<QueueTicketDTO>> getDepartmentQueue(@PathVariable Long departmentId) {
        return ResponseEntity.ok(queueService.getDepartmentQueue(departmentId));
    }

    @GetMapping("/my-position/{appointmentId}")
    public ResponseEntity<QueueTicketDTO> getMyPosition(@PathVariable Long appointmentId) {
        return ResponseEntity.ok(queueService.getMyQueuePosition(appointmentId));
    }
}
