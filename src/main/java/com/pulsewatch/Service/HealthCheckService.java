package com.pulsewatch.Service;

import com.pulsewatch.entity.CheckResult;
import com.pulsewatch.entity.MonitoredEndpoint;

public interface HealthCheckService {

    CheckResult performCheck(MonitoredEndpoint endpoint);
}
