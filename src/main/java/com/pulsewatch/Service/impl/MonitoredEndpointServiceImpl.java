package com.pulsewatch.Service.impl;

import com.pulsewatch.Dto.CreateEndpointRequest;
import com.pulsewatch.Dto.EndpointResponse;
import com.pulsewatch.Dto.UpdateEndpointRequest;
import com.pulsewatch.Service.MonitoredEndpointService;



import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;

public class MonitoredEndpointServiceImpl implements MonitoredEndpointService {

    private boolean isValidUrl(String url) {
        try {
            URI uri = new URI(url);
            return "http".equals(uri.getScheme())
                    &&"localhost".equals(uri.getHost())
                    &&uri.getPort()==8081
                    &&"/health".equals(uri.getRawPath())
                    &&uri.getRawUserInfo()==null
                    &&uri.getFragment()==null
                    &&uri.getRawQuery()==null;

        } catch (URISyntaxException e){
            return false;
        }
    }

    @Override
    public EndpointResponse createEndpoint(CreateEndpointRequest request) {
        if (!isValidUrl(request.url())) {
            throw new IllegalArgumentException("Invalid or disallowed URL");
        }
        return null;
    }

    @Override
    public List<CreateEndpointRequest> getAllEndpoints() {
        return List.of();
    }

    @Override
    public EndpointResponse getEndpointById(Long id) {
        return null;
    }

    @Override
    public EndpointResponse updateEndpoint(Long id, UpdateEndpointRequest request) {
        return null;
    }

    @Override
    public EndpointResponse pauseEndpoint(Long id) {
        return null;
    }

    @Override
    public EndpointResponse resumeEndpoint(Long id) {
        return null;
    }

    @Override
    public void deleteEndpoint(Long id) {

    }
}
