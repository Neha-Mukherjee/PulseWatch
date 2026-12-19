package com.pulsewatch.scheduler;

import com.pulsewatch.Service.HealthCheckService;
import com.pulsewatch.entity.MonitoredEndpoint;
import com.pulsewatch.repository.MonitoredEndpointRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
@RequiredArgsConstructor
public class HealthCheckScheduler {
    private final MonitoredEndpointRepository endpointRepository;
    private final HealthCheckService healthCheckService;

    private boolean isDue(MonitoredEndpoint endpoint) {

        if (endpoint.getLastCheckedAt() == null) {
            return true;
        }

        Instant nextCheckAt = endpoint.getLastCheckedAt()
                .plusSeconds(endpoint.getCheckIntervalSeconds());

        return !Instant.now().isBefore(nextCheckAt);
    }
    @Scheduled(fixedDelay = 5000)
    public void scheduleHealthChecks(){
        List<MonitoredEndpoint> endpoints= endpointRepository.findByActiveTrueAndDeletedFalse();
        for(MonitoredEndpoint endpoint:endpoints){
            if(isDue(endpoint))
                healthCheckService.performCheck(endpoint);
        }
    }
}
