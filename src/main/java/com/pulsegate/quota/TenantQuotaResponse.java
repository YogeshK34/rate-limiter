package com.pulsegate.quota;

import java.time.Instant;
import java.util.UUID;

public record TenantQuotaResponse(
        UUID id,
        String clientKey,
        String tenantName,
        long bucketCapacity,
        double refillPerSecond,
        boolean enabled,
        Instant createdAt,
        Instant updatedAt
) {
    public static TenantQuotaResponse from(TenantQuota quota) {
        return new TenantQuotaResponse(
                quota.getId(),
                quota.getClientKey(),
                quota.getTenantName(),
                quota.getBucketCapacity(),
                quota.getRefillPerSecond(),
                quota.isEnabled(),
                quota.getCreatedAt(),
                quota.getUpdatedAt()
        );
    }
}
