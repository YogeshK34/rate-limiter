package com.pulsegate.gate;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/gate")
public class GateVerifyController {

    private final GateRegistryService gateRegistryService;

    public GateVerifyController(GateRegistryService gateRegistryService) {
        this.gateRegistryService = gateRegistryService;
    }

    @GetMapping("/verify")
    public ResponseEntity<GateRegistryService.GateDecision> verify(
            @RequestHeader(value = "X-Client-Key", required = false) String clientKey) {
        GateRegistryService.GateDecision decision = gateRegistryService.verify(clientKey);
        ResponseEntity.BodyBuilder response = decision.allowed()
                ? ResponseEntity.ok()
                : ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                        .header(HttpHeaders.RETRY_AFTER, String.valueOf(decision.retryAfterSeconds()));

        return response
                .header("X-RateLimit-Limit", String.valueOf(decision.limit()))
                .header("X-RateLimit-Remaining", String.valueOf(decision.remaining()))
                .body(decision);
    }
}
