package com.pulsewatch.Service.impl;

import com.pulsewatch.Dto.CreateEndpointRequest;
import com.pulsewatch.Dto.EndpointResponse;
import com.pulsewatch.Dto.UpdateEndpointRequest;
import com.pulsewatch.Service.MonitoredEndpointService;
import com.pulsewatch.entity.MonitoredEndpoint;
import com.pulsewatch.exception.EndpointNotFoundException;
import com.pulsewatch.repository.MonitoredEndpointRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MonitoredEndpointServiceImpl implements MonitoredEndpointService {
    private final MonitoredEndpointRepository repository;

    private boolean isValidUrl(String url) {
        if (url == null || url.isBlank()) {
            return false;
        }
        try {
            URI uri = new URI(url);
            return "http".equals(uri.getScheme())
                    && "localhost".equals(uri.getHost())
                    && uri.getPort() == 8081
                    && "/health".equals(uri.getRawPath())
                    && uri.getRawUserInfo() == null
                    && uri.getFragment() == null
                    && uri.getRawQuery() == null;

        } catch (URISyntaxException e) {
            return false;
        }
    }


    @Override
    @Transactional
    public EndpointResponse createEndpoint(CreateEndpointRequest request) {
        if (request.name() == null || request.name().isBlank()) {
            throw new IllegalArgumentException("Name cannot be blank");
        }
        if (!isValidUrl(request.url())) {
            throw new IllegalArgumentException("Invalid or disallowed URL");
        }
        MonitoredEndpoint endpoint = new MonitoredEndpoint();

        endpoint.setName(request.name());
        endpoint.setUrl(request.url());
        if (request.timeoutMs() != null) {
            endpoint.setTimeoutMs(request.timeoutMs());
        }
        if (request.checkIntervalSeconds() != null) {
            endpoint.setCheckIntervalSeconds(request.checkIntervalSeconds());
        }
        if (request.slowThresholdMs() != null) {
            endpoint.setSlowThresholdMs(request.slowThresholdMs());
        }
        if (request.failureThreshold() != null) {
            endpoint.setFailureThreshold(request.failureThreshold());
        }
        validateConfiguration(endpoint);
        MonitoredEndpoint savedEndpoint = repository.save(endpoint);
        return toResponse(savedEndpoint);
    }

    private void validateConfiguration(MonitoredEndpoint endpoint) {

        if (endpoint.getCheckIntervalSeconds() <= 0) {
            throw new IllegalArgumentException(
                    "Check interval must be positive");
        }

        if (endpoint.getTimeoutMs() <= 0) {
            throw new IllegalArgumentException(
                    "Timeout must be positive");
        }

        if (endpoint.getSlowThresholdMs() <= 0) {
            throw new IllegalArgumentException(
                    "Slow threshold must be positive");
        }

        if (endpoint.getFailureThreshold() <= 0) {
            throw new IllegalArgumentException(
                    "Failure threshold must be positive");
        }

        if (endpoint.getSlowThresholdMs() >= endpoint.getTimeoutMs()) {
            throw new IllegalArgumentException(
                    "Slow threshold must be less than timeout");
        }
    }

    private EndpointResponse toResponse(MonitoredEndpoint endpoint) {
        return new EndpointResponse(endpoint.getId(),
                endpoint.getName(),
                endpoint.getUrl(),
                endpoint.getCheckIntervalSeconds(),
                endpoint.getTimeoutMs(),
                endpoint.getSlowThresholdMs(),
                endpoint.getFailureThreshold(),
                endpoint.getConsecutiveFailures(),
                endpoint.isActive(),
                endpoint.getLastCheckedAt(),
                endpoint.getCreatedAt(),
                endpoint.getUpdatedAt());
    }

    @Override
    public List<EndpointResponse> getAllEndpoints() {
        List<MonitoredEndpoint> endpoints = repository.findByDeletedFalse();

        return endpoints.stream().map(this::toResponse).toList();
    }

    private MonitoredEndpoint findEndpoint(Long id) {
        return repository.findByDeletedFalseAndId(id)
                .orElseThrow(() -> new EndpointNotFoundException(
                        "Endpoint not found with ID: " + id));

    }

    @Override
    public EndpointResponse getEndpointById(Long id) {
        MonitoredEndpoint endpoint = findEndpoint(id);

        return toResponse(endpoint);
    }

    @Override
    @Transactional
    public EndpointResponse updateEndpoint(Long id, UpdateEndpointRequest request) {
        MonitoredEndpoint endpoint = findEndpoint(id);
        if (request.name() != null) {
            if (request.name().isBlank()) {
                throw new IllegalArgumentException("Name cannot be blank");
            }
            endpoint.setName(request.name());
        }
        if (request.url() != null) {
            if (!isValidUrl(request.url())) {
                throw new IllegalArgumentException("Invalid or disallowed URL");
            }
            endpoint.setUrl(request.url());
        }
        if (request.checkIntervalSeconds() != null) {
            endpoint.setCheckIntervalSeconds(request.checkIntervalSeconds());

        }
        if (request.slowThresholdMs() != null) {
            endpoint.setSlowThresholdMs(request.slowThresholdMs());
        }
        if (request.timeoutMs() != null) {
            endpoint.setTimeoutMs(request.timeoutMs());
        }
        if (request.failureThreshold() != null)
            endpoint.setFailureThreshold(request.failureThreshold());
        validateConfiguration(endpoint);
        MonitoredEndpoint savedEndpoint = repository.save(endpoint);
        return toResponse(savedEndpoint);
    }

    @Override
    @Transactional
    public EndpointResponse pauseEndpoint(Long id) {
        MonitoredEndpoint endpoint = findEndpoint(id);
        endpoint.setActive(false);
        return toResponse(repository.save(endpoint));
    }

    @Override
    @Transactional
    public EndpointResponse resumeEndpoint(Long id) {
        MonitoredEndpoint endpoint = findEndpoint(id);
        endpoint.setActive(true);
        return toResponse(repository.save(endpoint));
    }

    @Override
    @Transactional
    public void deleteEndpoint(Long id) {
        MonitoredEndpoint endpoint = findEndpoint(id);
        endpoint.setDeleted(true);
        endpoint.setActive(false);

        repository.save(endpoint);

    }

}
