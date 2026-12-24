package com.pulsewatch.Service.impl;

import com.pulsewatch.Dto.CheckResultResponse;
import com.pulsewatch.Dto.EndpointAnalyticsResponse;
import com.pulsewatch.Service.AnalyticsService;
import com.pulsewatch.entity.CheckResult;
import com.pulsewatch.entity.MonitoredEndpoint;
import com.pulsewatch.exception.EndpointNotFoundException;
import com.pulsewatch.repository.CheckResultRepository;
import com.pulsewatch.repository.MonitoredEndpointRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true,
        isolation = Isolation.REPEATABLE_READ
)
public class AnalyticsServiceImpl implements AnalyticsService{
    private final CheckResultRepository checkResultRepository;
    private final MonitoredEndpointRepository endpointRepository;

    @Override
    public EndpointAnalyticsResponse getEndpointAnalytics(Long endpointId) {
        MonitoredEndpoint endpoint=endpointRepository.findByDeletedFalseAndId(endpointId)
                .orElseThrow(()->new EndpointNotFoundException("Endpoint not found with ID"+endpointId));

        return buildAnalytics(endpoint);
    }

    @Override
    public List<EndpointAnalyticsResponse> getAllEndpointAnalytics() {
        return endpointRepository.findByDeletedFalse()
                .stream()
                .map(this::buildAnalytics)
                .toList();
    }
    private EndpointAnalyticsResponse buildAnalytics(
            MonitoredEndpoint endpoint) {

        Long endpointId = endpoint.getId();

        long totalChecks =
                checkResultRepository.countByEndpoint_Id(endpointId);

        long successfulChecks =
                checkResultRepository.countByEndpoint_IdAndStatusIn(
                        endpointId,
                        List.of(
                                CheckResult.CheckStatus.HEALTHY,
                                CheckResult.CheckStatus.SLOW
                        )
                );

        long failedChecks = totalChecks - successfulChecks;

        Double uptimePercentage = totalChecks == 0
                ? null
                : (successfulChecks * 100.0) / totalChecks;

        Double averageLatencyMs =
                checkResultRepository.findAverageLatencyByEndpointId(endpointId);
        CheckResult.CheckStatus latestStatus =
                checkResultRepository
                        .findFirstByEndpoint_IdOrderByCheckedAtDesc(endpointId)
                        .map(CheckResult::getStatus)
                        .orElse(null);
        List<CheckResultResponse> recentChecks =
                checkResultRepository
                        .findTop10ByEndpoint_IdOrderByCheckedAtDesc(endpointId)
                        .stream()
                        .map(this::toCheckResultResponse)
                        .toList();
        return new EndpointAnalyticsResponse(
                endpointId,
                endpoint.getName(),
                totalChecks,
                successfulChecks,
                failedChecks,
                uptimePercentage,
                averageLatencyMs,
                endpoint.getConsecutiveFailures(),
                latestStatus,
                endpoint.getLastCheckedAt(),
                recentChecks
        );
    }
    private CheckResultResponse toCheckResultResponse(CheckResult result) {
        return new CheckResultResponse(
                result.getId(),
                result.getEndpoint().getId(),
                result.getHttpStatus(),
                result.getLatencyMs(),
                result.getStatus(),
                result.getErrorMessage(),
                result.getCheckedAt()
        );
    }
}