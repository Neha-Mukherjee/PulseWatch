package com.pulsewatch.Service;

import com.pulsewatch.Dto.AlertResponse;
import com.pulsewatch.entity.CheckResult;
import com.pulsewatch.entity.MonitoredEndpoint;

import java.util.List;

public interface AlertService {
    void processCheckResult(MonitoredEndpoint endpoint, CheckResult checkResult);
    List<AlertResponse> getAllAlerts();
    List<AlertResponse> getEndpointAlerts(Long endpointId);
}
