package com.pulsewatch.repository;

import com.pulsewatch.entity.Alert;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AlertRepository extends JpaRepository<Alert , Long> {
    Optional<Alert> findByEndpoint_IdAndStatus(Long endpointId, Alert.AlertStatus status);
    List<Alert> findByEndpoint_Id(Long endpointId);
    List<Alert> findAllByOrderByOpenedAtDesc();

    List<Alert> findByEndpoint_IdOrderByOpenedAtDesc(Long endpointId);
}
