package com.pulsegate.quota;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record TenantQuotaRequest(
        @NotBlank @Size(max = 128) String clientKey,
        @NotBlank @Size(max = 120) String tenantName,
        @NotNull @Positive Long bucketCapacity,
        @NotNull @Positive Double refillPerSecond,
        Boolean enabled
) {
    public boolean isEnabledOrDefault() {
        return enabled == null || enabled;
    }
}
