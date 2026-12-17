package com.pulsegate.quota;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/quotas")
public class TenantQuotaController {

    private final TenantQuotaService quotaService;

    public TenantQuotaController(TenantQuotaService quotaService) {
        this.quotaService = quotaService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TenantQuotaResponse register(@Valid @RequestBody TenantQuotaRequest request) {
        return quotaService.register(request);
    }

    @GetMapping
    public List<TenantQuotaResponse> listAll() {
        return quotaService.listAll();
    }

    @GetMapping("/{quotaId}")
    public TenantQuotaResponse fetchById(@PathVariable UUID quotaId) {
        return quotaService.fetchById(quotaId);
    }

    @PutMapping("/{quotaId}")
    public TenantQuotaResponse revise(
            @PathVariable UUID quotaId,
            @Valid @RequestBody TenantQuotaRequest request) {
        return quotaService.revise(quotaId, request);
    }

    @DeleteMapping("/{quotaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@PathVariable UUID quotaId) {
        quotaService.remove(quotaId);
    }
}