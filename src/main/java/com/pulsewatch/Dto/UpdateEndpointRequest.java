package com.pulsewatch.Dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record UpdateEndpointRequest( String name ,  String url , @Positive Integer checkIntervalSeconds, @Positive Integer timeoutMs , @Positive Integer slowThresholdMs,@Positive Integer failureThreshold) {
}
