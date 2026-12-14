package com.pulsewatch.repository;

import com.pulsewatch.entity.CheckResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CheckResultRepository extends JpaRepository<CheckResult , Long> {
    List<CheckResult> findByEndpoint_Id(Long endpointId);
    List<CheckResult> findTop10ByEndpoint_IdOrderByCheckedAtDesc(Long endpointId);
}
