package com.pulsewatch.repository;

import com.pulsewatch.entity.MonitoredEndpoint;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MonitoredEndpointRepository extends JpaRepository<MonitoredEndpoint , Long> {
    List<MonitoredEndpoint> findByDeletedFalse();
    List<MonitoredEndpoint> findByActiveTrueAndDeletedFalse();
    Optional<MonitoredEndpoint> findByDeletedFalseAndId(Long endpointId);
}
