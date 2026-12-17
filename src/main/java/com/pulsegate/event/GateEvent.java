package com.pulsegate.event;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "gate_events",
        indexes = @Index(name = "idx_gate_events_client_recorded", columnList = "client_key, recorded_at DESC")
)
public class GateEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "client_key", nullable = false, length = 128)
    private String clientKey;

    @Column(nullable = false)
    private boolean allowed;

    @Column(name = "remaining_tokens", nullable = false)
    private long remainingTokens;

    @Column(name = "recorded_at", nullable = false, updatable = false)
    private Instant recordedAt;

    protected GateEvent() {
    }

    public GateEvent(UUID tenantId, String clientKey, boolean allowed, long remainingTokens) {
        this.tenantId = tenantId;
        this.clientKey = clientKey;
        this.allowed = allowed;
        this.remainingTokens = remainingTokens;
    }

    @PrePersist
    void onRecord() {
        if (this.recordedAt == null) {
            this.recordedAt = Instant.now();
        }
    }

    public UUID getId() {
        return id;
    }

    public UUID getTenantId() {
        return tenantId;
    }

    public String getClientKey() {
        return clientKey;
    }

    public boolean isAllowed() {
        return allowed;
    }

    public long getRemainingTokens() {
        return remainingTokens;
    }

    public Instant getRecordedAt() {
        return recordedAt;
    }
}
