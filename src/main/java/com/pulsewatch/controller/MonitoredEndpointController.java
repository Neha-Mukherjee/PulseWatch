package com.pulsewatch.controller;

import com.pulsewatch.Dto.CheckResultResponse;
import com.pulsewatch.Dto.CreateEndpointRequest;
import com.pulsewatch.Dto.EndpointResponse;
import com.pulsewatch.Dto.UpdateEndpointRequest;
import com.pulsewatch.Service.HealthCheckService;
import com.pulsewatch.Service.MonitoredEndpointService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/endpoints")
@RequiredArgsConstructor
public class MonitoredEndpointController {
    private final MonitoredEndpointService service;
    private final HealthCheckService healthCheckService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    //1. create endpoint
    public EndpointResponse createEndpoint(
            @Valid @RequestBody CreateEndpointRequest request) {

        return service.createEndpoint(request);
    }


    // 2. Get all endpoints
    @GetMapping
    public List<EndpointResponse> getAllEndpoints() {

        return service.getAllEndpoints();
    }

    // 3. Get endpoint by ID
    @GetMapping("/{id}")
    public EndpointResponse getEndpointById(@PathVariable Long id) {

        return service.getEndpointById(id);
    }

    // 4. Update endpoint
    @PatchMapping("/{id}")
    public EndpointResponse updateEndpoint(
            @PathVariable Long id,
            @Valid @RequestBody UpdateEndpointRequest request) {

        return service.updateEndpoint(id, request);
    }

    // 5. Pause endpoint
    @PatchMapping("/{id}/pause")
    public EndpointResponse pauseEndpoint(@PathVariable Long id) {

        return service.pauseEndpoint(id);
    }

    // 6. Resume endpoint
    @PatchMapping("/{id}/resume")
    public EndpointResponse resumeEndpoint(@PathVariable Long id) {

        return service.resumeEndpoint(id);
    }

    // 7. Soft delete endpoint
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEndpoint(@PathVariable Long id) {

        service.deleteEndpoint(id);
    }
    @PostMapping("/{id}/check")
    public CheckResultResponse checkEndpoint(@PathVariable Long id) {
        return healthCheckService.checkEndpointById(id);
    }

}
