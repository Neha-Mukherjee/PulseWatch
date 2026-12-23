package com.pulsewatch.scheduler;

import com.pulsewatch.Service.HealthCheckService;
import com.pulsewatch.entity.MonitoredEndpoint;
import com.pulsewatch.repository.MonitoredEndpointRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.RejectedExecutionException;

@Component
@Slf4j
public class HealthCheckScheduler {

    private final MonitoredEndpointRepository endpointRepository;
    private final HealthCheckService healthCheckService;
    private final ThreadPoolTaskExecutor healthCheckExecutor;

    private final Set<Long> scheduledChecks =
            ConcurrentHashMap.newKeySet();

    public HealthCheckScheduler(
            MonitoredEndpointRepository endpointRepository,
            HealthCheckService healthCheckService,
            @Qualifier("healthCheckExecutor")
            ThreadPoolTaskExecutor healthCheckExecutor) {

        this.endpointRepository = endpointRepository;
        this.healthCheckService = healthCheckService;
        this.healthCheckExecutor = healthCheckExecutor;
    }

    private boolean isDue(MonitoredEndpoint endpoint) {

        if (endpoint.getLastCheckedAt() == null) {
            return true;
        }

        Instant nextCheckAt = endpoint.getLastCheckedAt()
                .plusSeconds(endpoint.getCheckIntervalSeconds());

        return !Instant.now().isBefore(nextCheckAt);
    }

    @Scheduled(fixedDelay = 5000)
    public void scheduleHealthChecks() {

        List<MonitoredEndpoint> endpoints =
                endpointRepository.findByActiveTrueAndDeletedFalse();

        for (MonitoredEndpoint endpoint : endpoints) {

            Long endpointId = endpoint.getId();

            if (!isDue(endpoint)) {
                continue;
            }

            if (!scheduledChecks.add(endpointId)) {
                continue;
            }

            try {
                healthCheckExecutor.execute(
                        () -> processEndpoint(endpointId));

            } catch (RejectedExecutionException e) {

                scheduledChecks.remove(endpointId);

                log.warn("Health check queue is full for endpoint: {}",
                        endpointId);
            }
        }
    }

    private void processEndpoint(Long endpointId) {

        try {
            MonitoredEndpoint endpoint = endpointRepository
                    .findByDeletedFalseAndId(endpointId)
                    .orElse(null);

            if (endpoint == null || !endpoint.isActive()) {
                return;
            }

            if (isDue(endpoint)) {
                healthCheckService.performCheck(endpoint);
            }

        } catch (RuntimeException e) {

            log.error("Health check failed for endpoint ID: {}",
                    endpointId, e);

        } finally {
            scheduledChecks.remove(endpointId);
        }
    }
}