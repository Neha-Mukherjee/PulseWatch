package com.pulsewatch.Service;

import com.pulsewatch.Dto.CheckResultResponse;
import com.pulsewatch.entity.CheckResult;
import com.pulsewatch.entity.MonitoredEndpoint;

public interface HealthCheckService {

    CheckResult performCheck(MonitoredEndpoint endpoint);
    CheckResultResponse checkEndpointById(Long id);
}
