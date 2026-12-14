package com.pulsewatch.Dto;

import java.time.Instant;

public record EndpointResponse(Long id, String name , String url , int checkIntervalSeconds , int timeoutMs, int slowThresholdMs, int failureThreshold , int consecutiveFailures, boolean active,
                               Instant lastCheckedAt , Instant createdAt , Instant updatedAt) {
}
