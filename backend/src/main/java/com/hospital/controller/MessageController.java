package com.hospital.controller;

import com.hospital.dto.ConversationDTO;
import com.hospital.dto.MessageDTO;
import com.hospital.dto.MessageRequest;
import com.hospital.security.UserDetailsImpl;
import com.hospital.service.MessageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    @PostMapping
    public ResponseEntity<MessageDTO> sendMessage(
            @Valid @RequestBody MessageRequest request,
            Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return ResponseEntity.ok(messageService.sendMessage(userDetails.getId(), request));
    }

    @GetMapping("/conversations")
    public ResponseEntity<List<ConversationDTO>> getConversations(Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return ResponseEntity.ok(messageService.getConversations(userDetails.getId()));
    }

    @GetMapping("/conversation/{userId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF') or @securityService.isParticipantInConversation(#userId)")
    public ResponseEntity<List<MessageDTO>> getConversation(
            @PathVariable Long userId,
            Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return ResponseEntity.ok(messageService.getConversation(userDetails.getId(), userId));
    }

    @PatchMapping("/{id}/read")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF') or @securityService.isMessageReceiver(#id)")
    public ResponseEntity<Void> markAsRead(@PathVariable Long id,
                                           Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        messageService.markAsRead(id, userDetails.getId());
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/conversation/{userId}/read-all")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF') or @securityService.isParticipantInConversation(#userId)")
    public ResponseEntity<Void> markConversationAsRead(
            @PathVariable Long userId,
            Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        messageService.markConversationAsRead(userDetails.getId(), userId);
        return ResponseEntity.ok().build();
    }
}
