package com.hospital.entity;

import com.hospital.enums.RxDispenseStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "rx_dispenses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RxDispense {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "prescription_id", nullable = false, unique = true)
    private Prescription prescription;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "processed_by_user_id")
    private User processedBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private RxDispenseStatus status = RxDispenseStatus.PENDING_VERIFICATION;

    @Column(length = 1000)
    private String fulfillmentNotes;

    private LocalDateTime verifiedAt;
    private LocalDateTime readyAt;
    private LocalDateTime dispensedAt;
    private LocalDateTime cancelledAt;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "dispense", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<RxDispenseItem> items = new ArrayList<>();

    @OneToMany(mappedBy = "dispense", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<RxDispenseAllocation> allocations = new ArrayList<>();
}
