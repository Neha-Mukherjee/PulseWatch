package com.pulsewatch.Service.impl;

import com.pulsewatch.Dto.CheckResultResponse;
import com.pulsewatch.Service.HealthCheckService;
import com.pulsewatch.entity.CheckResult;
import com.pulsewatch.entity.MonitoredEndpoint;
import com.pulsewatch.repository.CheckResultRepository;
import com.pulsewatch.repository.MonitoredEndpointRepository;
import com.pulsewatch.exception.EndpointNotFoundException;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.time.Instant;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class HealthCheckServiceImpl implements HealthCheckService {

    private final HttpClient httpClient;
    private final CheckResultRepository checkResultRepository;
    private final MonitoredEndpointRepository endpointRepository;
    private final TransactionTemplate transactionTemplate;
    private final Set<Long> runningChecks = ConcurrentHashMap.newKeySet();
    @Override
    public CheckResult performCheck(MonitoredEndpoint endpoint) {

        Long endpointId = endpoint.getId();

        if (!runningChecks.add(endpointId)) {
            throw new IllegalStateException(
                    "Health check already running for endpoint: " + endpointId);
        }

        try {
            MonitoredEndpoint currentEndpoint = endpointRepository
                    .findByDeletedFalseAndId(endpointId)
                    .orElseThrow(() -> new EndpointNotFoundException(
                            "Endpoint not found with ID: " + endpointId));

            return executeCheck(currentEndpoint);

        } finally {
            runningChecks.remove(endpointId);
        }
    }
    private CheckResult executeCheck(MonitoredEndpoint endpoint) {

        // 1. Validate endpoint state
        if (!endpoint.isActive() || endpoint.isDeleted()) {
            throw new IllegalArgumentException(
                    "Endpoint is inactive or deleted");
        }

        // 2. Validate URL
        if (!isValidUrl(endpoint.getUrl())) {
            throw new IllegalArgumentException(
                    "URL is not allowed");
        }

        // 3. Build HTTP request
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(endpoint.getUrl()))
                .timeout(Duration.ofMillis(endpoint.getTimeoutMs()))
                .GET()
                .build();

        // 4. Declare variables
        Integer httpStatus = null;
        long latencyMs;
        CheckResult.CheckStatus status;
        String errorMessage = null;

        // 5. Record start time
        long startTime = System.nanoTime();

        try {

            // 6. Send HTTP request
            HttpResponse<Void> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.discarding()
            );

            // 7. Calculate latency
            latencyMs = (System.nanoTime() - startTime)
                    / 1_000_000;

            httpStatus = response.statusCode();

            // 8. Classify response
            if (httpStatus >= 200 && httpStatus < 300) {

                if (latencyMs >= endpoint.getSlowThresholdMs()) {
                    status = CheckResult.CheckStatus.SLOW;
                } else {
                    status = CheckResult.CheckStatus.HEALTHY;
                }

            } else {
                status = CheckResult.CheckStatus.HTTP_ERROR;
                errorMessage = "HTTP error: " + httpStatus;
            }

        } catch (HttpTimeoutException e) {

            latencyMs = (System.nanoTime() - startTime)
                    / 1_000_000;

            status = CheckResult.CheckStatus.TIMEOUT;
            errorMessage = e.getMessage();

        } catch (IOException e) {

            latencyMs = (System.nanoTime() - startTime)
                    / 1_000_000;

            status = CheckResult.CheckStatus.NETWORK_ERROR;
            errorMessage = e.getMessage();

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                    "Health check interrupted", e);
        }

        // 9. Create CheckResult
        CheckResult checkResult = new CheckResult();

        checkResult.setHttpStatus(httpStatus);
        checkResult.setLatencyMs(latencyMs);
        checkResult.setStatus(status);
        checkResult.setErrorMessage(errorMessage);
        checkResult.setCheckedAt(Instant.now());

        // 10. Persist result and update endpoint
        return persistCheckResult(endpoint.getId(), checkResult);
    }
    
    @Override
    public CheckResultResponse checkEndpointById(Long id) {

        MonitoredEndpoint endpoint = endpointRepository
                .findByDeletedFalseAndId(id)
                .orElseThrow(() -> new EndpointNotFoundException(
                        "Endpoint not found with ID: " + id));

        CheckResult result = performCheck(endpoint);

        return toResponse(result);
    }

    private CheckResultResponse toResponse(CheckResult result) {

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



    private CheckResult persistCheckResult(
            Long endpointId, CheckResult checkResult) {

        return transactionTemplate.execute(transactionStatus -> {

            // Reload endpoint from database
            MonitoredEndpoint endpoint = endpointRepository
                    .findByDeletedFalseAndId(endpointId)
                    .orElseThrow(() -> new EndpointNotFoundException(
                            "Endpoint not found with ID: " + endpointId));

            if (!endpoint.isActive()) {
                throw new IllegalArgumentException(
                        "Endpoint is inactive");
            }

            // Associate result with endpoint
            checkResult.setEndpoint(endpoint);

            // Update consecutive failures
            if (checkResult.getStatus() == CheckResult.CheckStatus.HEALTHY
                    || checkResult.getStatus() == CheckResult.CheckStatus.SLOW) {

                endpoint.setConsecutiveFailures(0);

            } else {

                endpoint.setConsecutiveFailures(
                        endpoint.getConsecutiveFailures() + 1);
            }

            // Update last checked timestamp
            endpoint.setLastCheckedAt(checkResult.getCheckedAt());

            // Save both database changes
            endpointRepository.save(endpoint);

            return checkResultRepository.save(checkResult);
        });
    }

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
                    && uri.getRawFragment() == null
                    && uri.getRawQuery() == null;

        } catch (URISyntaxException e) {
            return false;
        }
    }
}