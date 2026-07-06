package com.musinsa.point.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;

@Entity
@Table(
        name = "point_account",
        uniqueConstraints = @UniqueConstraint(name = "uk_point_account_user_id", columnNames = "user_id")
)
public class PointAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected PointAccount() {
    }

    public PointAccount(String userId, Instant createdAt) {
        this.userId = userId;
        this.createdAt = createdAt;
    }

    public static PointAccount create(String userId, Instant now) {
        return new PointAccount(userId, now);
    }

    public Long getId() {
        return id;
    }

    public String getUserId() {
        return userId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
