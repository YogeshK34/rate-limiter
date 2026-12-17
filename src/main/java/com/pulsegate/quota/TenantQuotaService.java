package com.pulsegate.quota;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class TenantQuotaService {

    private final TenantQuotaRepository quotaRepository;

    public TenantQuotaService(TenantQuotaRepository quotaRepository) {
        this.quotaRepository = quotaRepository;
    }

    @Transactional
    public TenantQuotaResponse register(TenantQuotaRequest request) {
        if (quotaRepository.existsByClientKey(request.clientKey())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Client key already registered");
        }
        TenantQuota entity = new TenantQuota(
                request.clientKey(),
                request.tenantName(),
                request.bucketCapacity(),
                request.refillPerSecond(),
                request.isEnabledOrDefault()
        );
        return TenantQuotaResponse.from(quotaRepository.save(entity));
    }

    public List<TenantQuotaResponse> listAll() {
        return quotaRepository.findAll()
                .stream()
                .map(TenantQuotaResponse::from)
                .toList();
    }

    public TenantQuotaResponse fetchById(UUID quotaId) {
        return TenantQuotaResponse.from(requireQuota(quotaId));
    }

    @Transactional
    public TenantQuotaResponse revise(UUID quotaId, TenantQuotaRequest request) {
        TenantQuota existing = requireQuota(quotaId);
        if (!existing.getClientKey().equals(request.clientKey())
                && quotaRepository.existsByClientKey(request.clientKey())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Client key already assigned to another tenant");
        }
        existing.setClientKey(request.clientKey());
        existing.setTenantName(request.tenantName());
        existing.setBucketCapacity(request.bucketCapacity());
        existing.setRefillPerSecond(request.refillPerSecond());
        existing.setEnabled(request.isEnabledOrDefault());
        return TenantQuotaResponse.from(quotaRepository.save(existing));
    }

    @Transactional
    public void remove(UUID quotaId) {
        if (!quotaRepository.existsById(quotaId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Quota record missing");
        }
        quotaRepository.deleteById(quotaId);
    }

    public TenantQuota requireByClientKey(String clientKey) {
        return quotaRepository.findByClientKey(clientKey)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown client key"));
    }

    private TenantQuota requireQuota(UUID quotaId) {
        return quotaRepository.findById(quotaId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Quota record missing"));
    }
}
