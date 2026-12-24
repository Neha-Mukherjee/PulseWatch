package com.pulsewatch.Service;

import com.pulsewatch.Dto.EndpointAnalyticsResponse;

import java.util.List;

public interface AnalyticsService {
    EndpointAnalyticsResponse getEndpointAnalytics(Long endpointId);
    List<EndpointAnalyticsResponse> getAllEndpointAnalytics();

}
