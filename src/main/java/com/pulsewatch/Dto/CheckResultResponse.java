package com.pulsewatch.Dto;

import com.pulsewatch.entity.CheckResult;

import java.time.Instant;

public record CheckResultResponse(Long id,
                                  Long endpointId,
                                  Integer httpStatus,
                                  Long latencyMs,
                                  CheckResult.CheckStatus status,
                                  String errorMessage,
                                  Instant checkedAt
) {
}
