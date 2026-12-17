package com.pulsegate.event;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/events")
public class GateEventController {

    private final GateEventService gateEventService;

    public GateEventController(GateEventService gateEventService) {
        this.gateEventService = gateEventService;
    }

    @GetMapping("/{clientKey}")
    public List<GateEvent> getEvents(
            @PathVariable String clientKey,
            @RequestParam(defaultValue = "50") int limit) {
        return gateEventService.listRecent(clientKey, limit);
    }
}
