package com.pulsegate.event;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface GateEventRepository extends JpaRepository<GateEvent, UUID> {

    List<GateEvent> findByClientKeyOrderByRecordedAtDesc(String clientKey, Pageable pageable);
}
