package com.pulsewatch.Service.impl;

import com.pulsewatch.Dto.AlertResponse;
import com.pulsewatch.Service.AlertService;
import com.pulsewatch.entity.Alert;
import com.pulsewatch.entity.CheckResult;
import com.pulsewatch.entity.MonitoredEndpoint;
import com.pulsewatch.repository.AlertRepository;
import com.pulsewatch.repository.MonitoredEndpointRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AlertServiceImpl implements AlertService {

    private final AlertRepository alertRepository;
    private final MonitoredEndpointRepository endpointRepository;
    @Override
    @Transactional(propagation= Propagation.MANDATORY)
    public void processCheckResult(MonitoredEndpoint endpoint, CheckResult checkResult) {
       boolean successful = checkResult.getStatus()== CheckResult.CheckStatus.HEALTHY || checkResult.getStatus()== CheckResult.CheckStatus.SLOW;
        Optional<Alert> existingAlert = alertRepository.findByEndpoint_IdAndStatus(endpoint.getId(),Alert.AlertStatus.OPEN);

        if(successful){
            existingAlert.ifPresent(alert -> {alert.setStatus(Alert.AlertStatus.RESOLVED);
            alert.setResolvedAt(checkResult.getCheckedAt());
            alertRepository.save(alert);
            });
            return;
        }
        if(endpoint.getConsecutiveFailures()>=endpoint.getFailureThreshold()&& existingAlert.isEmpty()){
            Alert alert = new Alert();
            alert.setEndpoint(endpoint);
            alert.setStatus(Alert.AlertStatus.OPEN);
            alert.setMessage("Endpoint failed "+endpoint.getConsecutiveFailures()+" consecutive checks. Latest status: "+checkResult.getStatus());

            alert.setFailureCountAtTrigger(endpoint.getConsecutiveFailures());
            alert.setOpenedAt(checkResult.getCheckedAt());
            alertRepository.save(alert);
        }
    }

    @Override
    public List<AlertResponse> getAllAlerts() {
        return List.of();
    }

    @Override
    public List<AlertResponse> getEndpointAlerts(Long endpointId) {
        return List.of();
    }
}