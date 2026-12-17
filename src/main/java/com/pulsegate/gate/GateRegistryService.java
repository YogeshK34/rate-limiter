package com.pulsegate.gate;

import com.pulsegate.event.GateEventService;
import com.pulsegate.quota.TenantQuota;
import com.pulsegate.quota.TenantQuotaService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.concurrent.ConcurrentHashMap;

@Service
public class GateRegistryService {

    private final TenantQuotaService tenantQuotaService;
    private final GateEventService gateEventService;
    private final ConcurrentHashMap<String, QuotaBucket> buckets = new ConcurrentHashMap<>();

    public GateRegistryService(TenantQuotaService tenantQuotaService, GateEventService gateEventService) {
        this.tenantQuotaService = tenantQuotaService;
        this.gateEventService = gateEventService;
    }

    public GateDecision verify(String clientKey) {
        if (clientKey == null || clientKey.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing X-Client-Key header");
        }

        TenantQuota quota = tenantQuotaService.requireByClientKey(clientKey);
        if (!quota.isEnabled()) {
            buckets.remove(clientKey);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Client key is disabled");
        }

        QuotaBucket bucket = buckets.computeIfAbsent(
                clientKey,
                key -> new QuotaBucket(quota.getBucketCapacity(), quota.getRefillPerSecond())
        );

        GateDecision decision;
        synchronized (bucket) {
            if (bucket.getCapacity() != quota.getBucketCapacity()
                    || Double.compare(bucket.getRefillPerSecond(), quota.getRefillPerSecond()) != 0) {
                bucket.syncLimits(quota.getBucketCapacity(), quota.getRefillPerSecond());
            }
            boolean allowed = bucket.consumeToken();
            long remaining = bucket.remainingTokens();
            long retryAfter = allowed ? 0L : bucket.secondsUntilNextToken();
            decision = new GateDecision(allowed, quota.getBucketCapacity(), remaining, retryAfter);
        }

        gateEventService.record(quota.getId(), clientKey, decision.allowed(), decision.remaining());
        return decision;
    }

    public record GateDecision(boolean allowed, long limit, long remaining, long retryAfterSeconds) {
    }
}
