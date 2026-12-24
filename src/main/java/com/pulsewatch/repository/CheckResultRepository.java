package com.pulsewatch.repository;

import com.pulsewatch.entity.CheckResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CheckResultRepository extends JpaRepository<CheckResult , Long> {
    List<CheckResult> findByEndpoint_Id(Long endpointId);
    List<CheckResult> findTop10ByEndpoint_IdOrderByCheckedAtDesc(Long endpointId);

    long countByEndpoint_Id(Long endpointId);
    long countByEndpoint_IdAndStatusIn(Long endpointId,List<CheckResult.CheckStatus>statuses);
    Optional<CheckResult> findFirstByEndpoint_IdOrderByCheckedAtDesc(Long endpointId);
    @Query("SELECT AVG(c.latencyMs) FROM CheckResult c WHERE c.endpoint.id = :endpointId")
    Double findAverageLatencyByEndpointId(@Param("endpointId") Long endpointId);

}
