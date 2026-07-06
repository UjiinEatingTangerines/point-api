package com.musinsa.point.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;

@Entity
@Table(
        name = "point_lot",
        uniqueConstraints = @UniqueConstraint(name = "uk_point_lot_point_key", columnNames = "point_key"),
        indexes = @Index(name = "idx_point_lot_account_status_expires", columnList = "account_id, status, expires_at")
)
public class PointLot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "point_key", nullable = false)
    private String pointKey;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false)
    private PointAccount account;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private LotType type;

    @Column(name = "original_amount", nullable = false)
    private long originalAmount;

    @Column(name = "remaining_amount", nullable = false)
    private long remainingAmount;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "accrued_at", nullable = false)
    private Instant accruedAt;

    @Column(name = "has_been_used", nullable = false)
    private boolean hasBeenUsed;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private LotStatus status;

    @Column(name = "source_tx_key")
    private String sourceTxKey;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected PointLot() {
    }

    public PointLot(
            String pointKey,
            PointAccount account,
            LotType type,
            long originalAmount,
            long remainingAmount,
            Instant expiresAt,
            Instant accruedAt,
            boolean hasBeenUsed,
            LotStatus status,
            String sourceTxKey,
            Instant createdAt,
            Instant updatedAt
    ) {
        this.pointKey = pointKey;
        this.account = account;
        this.type = type;
        this.originalAmount = originalAmount;
        this.remainingAmount = remainingAmount;
        this.expiresAt = expiresAt;
        this.accruedAt = accruedAt;
        this.hasBeenUsed = hasBeenUsed;
        this.status = status;
        this.sourceTxKey = sourceTxKey;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static PointLot createAccrual(
            String pointKey,
            PointAccount account,
            LotType type,
            long amount,
            Instant expiresAt,
            Instant now
    ) {
        return new PointLot(pointKey, account, type, amount, amount, expiresAt, now, false, LotStatus.ACTIVE, null, now, now);
    }

    public static PointLot createReissue(
            String pointKey,
            PointAccount account,
            long amount,
            Instant expiresAt,
            String sourceTxKey,
            Instant now
    ) {
        return new PointLot(
                pointKey,
                account,
                LotType.REISSUE,
                amount,
                amount,
                expiresAt,
                now,
                false,
                LotStatus.ACTIVE,
                sourceTxKey,
                now,
                now
        );
    }

    public void cancel(Instant now) {
        if (status != LotStatus.ACTIVE) {
            throw new IllegalStateException("Only active lot can be cancelled");
        }

        status = LotStatus.CANCELLED;
        updatedAt = now;
    }

    public boolean isUsableAt(Instant now) {
        return status == LotStatus.ACTIVE
                && remainingAmount > 0
                && expiresAt.isAfter(now);
    }

    public void deduct(long amount, Instant now) {
        if (amount <= 0 || amount > remainingAmount) {
            throw new IllegalArgumentException(
                    "Deduct amount must be positive and not exceed remaining amount: remaining %d, amount %d"
                            .formatted(remainingAmount, amount)
            );
        }

        remainingAmount -= amount;
        hasBeenUsed = true;
        updatedAt = now;
    }

    public void restore(long amount, Instant now) {
        if (amount <= 0 || remainingAmount + amount > originalAmount) {
            throw new IllegalArgumentException(
                    "Restore amount must be positive and not exceed original amount: original %d, remaining %d, amount %d"
                            .formatted(originalAmount, remainingAmount, amount)
            );
        }

        remainingAmount += amount;
        updatedAt = now;
    }

    public Long getId() {
        return id;
    }

    public String getPointKey() {
        return pointKey;
    }

    public PointAccount getAccount() {
        return account;
    }

    public LotType getType() {
        return type;
    }

    public long getOriginalAmount() {
        return originalAmount;
    }

    public long getRemainingAmount() {
        return remainingAmount;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public Instant getAccruedAt() {
        return accruedAt;
    }

    public boolean hasBeenUsed() {
        return hasBeenUsed;
    }

    public LotStatus getStatus() {
        return status;
    }

    public String getSourceTxKey() {
        return sourceTxKey;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
