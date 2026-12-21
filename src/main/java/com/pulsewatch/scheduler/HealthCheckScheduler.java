package com.pulsewatch.scheduler;

import com.pulsewatch.Service.HealthCheckService;
import com.pulsewatch.entity.MonitoredEndpoint;
import com.pulsewatch.repository.MonitoredEndpointRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;


@Component
@RequiredArgsConstructor
@Slf4j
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
           try {

               if (isDue(endpoint))
                   healthCheckService.performCheck(endpoint);
           } catch (Exception e) {
              log.error("Health check failed at endpoint ID : {}",endpoint.getId(),e);
           if(Thread.currentThread().isInterrupted()){
               return;
           }
           }
        }
    }
}
