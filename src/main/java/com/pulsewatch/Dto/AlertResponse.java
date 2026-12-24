package com.pulsewatch.Dto;

import com.pulsewatch.entity.Alert;

import java.time.Instant;

public record AlertResponse(Long id, Long endpointId, String endpointName, Alert.AlertStatus status , String message, int failureCountAtTrigger,
                            Instant openedAt, Instant resolvedAt) {
}
