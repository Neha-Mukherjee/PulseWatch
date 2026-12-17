package com.pulsewatch.Service.impl;

import com.pulsewatch.repository.CheckResultRepository;
import com.pulsewatch.repository.MonitoredEndpointRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.net.http.HttpClient;

@Service
@RequiredArgsConstructor
public class HealthCheckServiceImpl {
    private final HttpClient httpClient;
    private final CheckResultRepository checkResultRepository;
    private final MonitoredEndpointRepository endpointRepository;
}
