package com.pulsewatch.Dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record CreateEndpointRequest(@NotBlank String name , @NotBlank String url, @Positive Integer checkIntervalSeconds , @Positive Integer timeoutMs ,@Positive Integer slowThresholdMs ,@Positive Integer failureThreshold)  {

}
