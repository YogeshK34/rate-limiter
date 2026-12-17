package com.pulsegate.event;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class GateEventService {

    private final GateEventRepository eventRepository;

    public GateEventService(GateEventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @Transactional
    public void record(UUID tenantId, String clientKey, boolean allowed, long remainingTokens) {
        eventRepository.save(new GateEvent(tenantId, clientKey, allowed, remainingTokens));
    }

    public List<GateEvent> listRecent(String clientKey, int limit) {
        int boundedLimit = Math.clamp(limit, 1, 200);
        return eventRepository.findByClientKeyOrderByRecordedAtDesc(clientKey, PageRequest.of(0, boundedLimit));
    }
}
