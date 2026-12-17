package com.pulsegate.quota;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface TenantQuotaRepository extends JpaRepository<TenantQuota, UUID> {

    Optional<TenantQuota> findByClientKey(String clientKey);

    boolean existsByClientKey(String clientKey);
}
