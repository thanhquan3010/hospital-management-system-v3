package com.hospital.service;

import com.hospital.dto.LoyaltyAccountDTO;
import com.hospital.dto.PointTransactionDTO;
import com.hospital.entity.LoyaltyAccount;
import com.hospital.entity.PointTransaction;
import com.hospital.entity.User;
import com.hospital.enums.LoyaltyTier;
import com.hospital.enums.PointAction;
import com.hospital.repository.LoyaltyAccountRepository;
import com.hospital.repository.PointTransactionRepository;
import com.hospital.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LoyaltyService {

    private final LoyaltyAccountRepository accountRepository;
    private final PointTransactionRepository transactionRepository;
    private final UserRepository userRepository;

    @Transactional
    public LoyaltyAccountDTO getOrCreateAccount(Long userId) {
        return toDTO(accountRepository.findByUserId(userId).orElseGet(() -> {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            String referralCode = UUID.randomUUID().toString().substring(0, 8).toUpperCase();

            LoyaltyAccount account = LoyaltyAccount.builder()
                    .user(user)
                    .totalPoints(0)
                    .currentTier(LoyaltyTier.BRONZE)
                    .streakCount(0)
                    .referralCode(referralCode)
                    .build();
            return accountRepository.save(account);
        }));
    }

    @Transactional
    public LoyaltyAccountDTO addPoints(Long userId, Integer points, PointAction action, String description,
            Long referenceId) {
        LoyaltyAccount account = accountRepository.findByUserId(userId)
                .orElseGet(() -> {
                    getOrCreateAccount(userId);
                    return accountRepository.findByUserId(userId).get();
                });

        account.setTotalPoints(account.getTotalPoints() + points);
        calculateTier(account);

        PointTransaction transaction = PointTransaction.builder()
                .loyaltyAccount(account)
                .action(action)
                .points(points)
                .description(description)
                .referenceId(referenceId)
                .build();

        transactionRepository.save(transaction);
        return toDTO(accountRepository.save(account));
    }

    @Transactional
    public LoyaltyAccountDTO redeemPoints(Long userId, Integer points, String description) {
        LoyaltyAccount account = accountRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Loyalty account not found"));

        if (account.getTotalPoints() < points) {
            throw new RuntimeException("Insufficient points");
        }

        account.setTotalPoints(account.getTotalPoints() - points);

        // We do typically NOT downgrade tiers upon redemption, but we could. For now,
        // keep current tier.

        PointTransaction transaction = PointTransaction.builder()
                .loyaltyAccount(account)
                .action(PointAction.REDEEMED)
                .points(-points)
                .description(description)
                .build();

        transactionRepository.save(transaction);
        return toDTO(accountRepository.save(account));
    }

    public List<PointTransactionDTO> getTransactions(Long userId) {
        LoyaltyAccount account = accountRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Loyalty account not found"));

        return transactionRepository.findByLoyaltyAccountIdOrderByCreatedAtDesc(account.getId())
                .stream().map(this::toTxDTO).collect(Collectors.toList());
    }

    @Transactional
    public LoyaltyAccountDTO applyReferral(Long newUserId, String referralCode) {
        LoyaltyAccount referrerAccount = accountRepository.findByReferralCode(referralCode)
                .orElseThrow(() -> new RuntimeException("Invalid referral code"));

        // Give points to the referrer
        addPoints(referrerAccount.getUser().getId(), 500, PointAction.REFERRAL, "Referred new patient", newUserId);

        // Give points to the new user
        return addPoints(newUserId, 250, PointAction.REFERRAL, "Used referral code upon joining",
                referrerAccount.getUser().getId());
    }

    public List<LoyaltyAccountDTO> getLeaderboard() {
        // Just return top 10 by points (a real impl would need a query in repo)
        return accountRepository.findAll().stream()
                .sorted((a, b) -> b.getTotalPoints().compareTo(a.getTotalPoints()))
                .limit(10)
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    private void calculateTier(LoyaltyAccount account) {
        int points = account.getTotalPoints();
        if (points >= 5000)
            account.setCurrentTier(LoyaltyTier.PLATINUM);
        else if (points >= 2000)
            account.setCurrentTier(LoyaltyTier.GOLD);
        else if (points >= 500)
            account.setCurrentTier(LoyaltyTier.SILVER);
        else
            account.setCurrentTier(LoyaltyTier.BRONZE);
    }

    private LoyaltyAccountDTO toDTO(LoyaltyAccount account) {
        int points = account.getTotalPoints();
        int nextThreshold = 500;
        if (points >= 5000)
            nextThreshold = points; // Max tier
        else if (points >= 2000)
            nextThreshold = 5000;
        else if (points >= 500)
            nextThreshold = 2000;

        return LoyaltyAccountDTO.builder()
                .id(account.getId())
                .userId(account.getUser().getId())
                .totalPoints(account.getTotalPoints())
                .currentTier(account.getCurrentTier())
                .streakCount(account.getStreakCount())
                .referralCode(account.getReferralCode())
                .nextTierThreshold(nextThreshold)
                .build();
    }

    private PointTransactionDTO toTxDTO(PointTransaction tx) {
        return PointTransactionDTO.builder()
                .id(tx.getId())
                .loyaltyAccountId(tx.getLoyaltyAccount().getId())
                .action(tx.getAction())
                .points(tx.getPoints())
                .description(tx.getDescription())
                .createdAt(tx.getCreatedAt())
                .build();
    }
}
