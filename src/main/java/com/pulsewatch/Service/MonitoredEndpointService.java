package com.pulsewatch.Service;

import com.pulsewatch.Dto.CreateEndpointRequest;
import com.pulsewatch.Dto.EndpointResponse;
import com.pulsewatch.Dto.UpdateEndpointRequest;

import java.util.List;

public interface MonitoredEndpointService {
    EndpointResponse createEndpoint(CreateEndpointRequest request)
    List<CreateEndpointRequest> getAllEndpoints();
    EndpointResponse getEndpointById(Long id);

    EndpointResponse updateEndpoint(Long id, UpdateEndpointRequest request);

    EndpointResponse pauseEndpoint(Long id);

    EndpointResponse resumeEndpoint(Long id);

    void deleteEndpoint(Long id);
}
