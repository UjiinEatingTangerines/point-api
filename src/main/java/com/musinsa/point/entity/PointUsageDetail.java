package com.musinsa.point.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
        name = "point_usage_detail",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_point_usage_detail_use_tx_key_seq",
                columnNames = {"use_tx_key", "seq"}
        ),
        indexes = @Index(name = "idx_point_usage_detail_use_tx_seq", columnList = "use_tx_key, seq")
)
public class PointUsageDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "use_tx_key", nullable = false)
    private String useTxKey;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lot_id", nullable = false)
    private PointLot lot;

    @Column(name = "order_no", nullable = false)
    private String orderNo;

    @Column(name = "used_amount", nullable = false)
    private long usedAmount;

    @Column(name = "cancelled_amount", nullable = false)
    private long cancelledAmount;

    @Column(name = "seq", nullable = false)
    private int seq;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected PointUsageDetail() {
    }

    public PointUsageDetail(
            String useTxKey,
            PointLot lot,
            String orderNo,
            long usedAmount,
            long cancelledAmount,
            int seq,
            Instant createdAt,
            Instant updatedAt
    ) {
        this.useTxKey = useTxKey;
        this.lot = lot;
        this.orderNo = orderNo;
        this.usedAmount = usedAmount;
        this.cancelledAmount = cancelledAmount;
        this.seq = seq;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public String getUseTxKey() {
        return useTxKey;
    }

    public PointLot getLot() {
        return lot;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public long getUsedAmount() {
        return usedAmount;
    }

    public long getCancelledAmount() {
        return cancelledAmount;
    }

    public int getSeq() {
        return seq;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public long remainingCancellable() {
        return usedAmount - cancelledAmount;
    }

    public void increaseCancelled(long amount, Instant now) {
        if (amount <= 0 || amount > remainingCancellable()) {
            throw new IllegalArgumentException(
                    "Cancel amount must be positive and not exceed remaining cancellable amount: remaining %d, amount %d"
                            .formatted(remainingCancellable(), amount)
            );
        }

        cancelledAmount += amount;
        updatedAt = now;
    }
}
