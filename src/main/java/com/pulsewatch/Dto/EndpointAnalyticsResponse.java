package com.pulsewatch.Dto;

import com.pulsewatch.entity.CheckResult;

import java.time.Instant;
import java.util.List;

public record EndpointAnalyticsResponse(Long endpointId, String endpointName, long totalChecks , long successfulChecks, long failedChecks, Double uptimePercentage, Double averageLatencyMs , int consecutiveFailures ,
                                        CheckResult.CheckStatus latestStatus , Instant lastCheckedAt,
                                        List<CheckResultResponse> recentChecks) {

}
