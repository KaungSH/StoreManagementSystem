package com.store.entities;

import java.time.Instant;
import java.util.UUID;

import com.store.entities.enums.OtpPurpose;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(
    name = "otp_challenges",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_otp_email_purpose",
            columnNames = {"email", "purpose"}
        )
    }
)
@Getter
@Setter
public class OtpChallenge {

    @Id
    @Column(length = 36)
    private String id;

    @Column(nullable = false, length = 255)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private OtpPurpose purpose;

    @Column(name = "otp_hash", length = 64)
    private String otpHash;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "last_sent_at")
    private Instant lastSentAt;

    @Column(name = "attempts")
    private int attempts;

    @Column(name = "request_count")
    private int requestCount;

    @Column(name = "request_window_started_at")
    private Instant requestWindowStartedAt;

    @Column(name = "verified_at")
    private Instant verifiedAt;

    @Column(name = "reset_token_hash", length = 64)
    private String resetTokenHash;

    @Column(name = "reset_token_expires_at")
    private Instant resetTokenExpiresAt;

    @PrePersist
    public void initialize() {

        if (id == null) {
            id = UUID.randomUUID().toString();
        }

        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}