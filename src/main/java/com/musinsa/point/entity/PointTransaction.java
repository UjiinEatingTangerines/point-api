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
        name = "point_transaction",
        uniqueConstraints = @UniqueConstraint(name = "uk_point_transaction_point_key", columnNames = "point_key"),
        indexes = @Index(name = "idx_point_transaction_account_created", columnList = "account_id, created_at")
)
public class PointTransaction {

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
    private TransactionType type;

    @Column(name = "amount", nullable = false)
    private long amount;

    @Column(name = "order_no")
    private String orderNo;

    @Column(name = "related_tx_key")
    private String relatedTxKey;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected PointTransaction() {
    }

    public PointTransaction(
            String pointKey,
            PointAccount account,
            TransactionType type,
            long amount,
            String orderNo,
            String relatedTxKey,
            Instant createdAt
    ) {
        this.pointKey = pointKey;
        this.account = account;
        this.type = type;
        this.amount = amount;
        this.orderNo = orderNo;
        this.relatedTxKey = relatedTxKey;
        this.createdAt = createdAt;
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

    public TransactionType getType() {
        return type;
    }

    public long getAmount() {
        return amount;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public String getRelatedTxKey() {
        return relatedTxKey;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
