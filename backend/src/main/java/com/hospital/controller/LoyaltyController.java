package com.hospital.controller;

import com.hospital.dto.LoyaltyAccountDTO;
import com.hospital.dto.PointTransactionDTO;
import com.hospital.enums.PointAction;
import com.hospital.security.UserDetailsImpl;
import com.hospital.service.LoyaltyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/loyalty")
@RequiredArgsConstructor
public class LoyaltyController {

    private final LoyaltyService loyaltyService;

    @GetMapping("/my")
    public ResponseEntity<LoyaltyAccountDTO> getMyAccount(Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return ResponseEntity.ok(loyaltyService.getOrCreateAccount(userDetails.getId()));
    }

    @GetMapping("/transactions")
    public ResponseEntity<List<PointTransactionDTO>> getMyTransactions(Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return ResponseEntity.ok(loyaltyService.getTransactions(userDetails.getId()));
    }

    @PostMapping("/redeem")
    public ResponseEntity<LoyaltyAccountDTO> redeemPoints(
            Authentication authentication,
            @RequestParam Integer points,
            @RequestParam String description) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return ResponseEntity.ok(loyaltyService.redeemPoints(userDetails.getId(), points, description));
    }

    @PostMapping("/referral/{code}")
    public ResponseEntity<LoyaltyAccountDTO> applyReferral(
            Authentication authentication,
            @PathVariable String code) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return ResponseEntity.ok(loyaltyService.applyReferral(userDetails.getId(), code));
    }

    @PostMapping("/award")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<LoyaltyAccountDTO> awardPoints(
            @RequestParam Long userId,
            @RequestParam Integer points,
            @RequestParam String description) {
        return ResponseEntity
                .ok(loyaltyService.addPoints(userId, points, PointAction.MANUAL_ADJUSTMENT, description, null));
    }

    @GetMapping("/leaderboard")
    public ResponseEntity<List<LoyaltyAccountDTO>> getLeaderboard() {
        return ResponseEntity.ok(loyaltyService.getLeaderboard());
    }
}
