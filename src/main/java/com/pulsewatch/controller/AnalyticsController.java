package com.pulsewatch.controller;

import com.pulsewatch.Dto.EndpointAnalyticsResponse;
import com.pulsewatch.Service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {
    private final AnalyticsService analyticsService;
    @GetMapping
    public ResponseEntity<List<EndpointAnalyticsResponse>>
    getAllAnalytics(){
        return ResponseEntity.ok(analyticsService.getAllEndpointAnalytics());

    }

    @GetMapping("/{endpointId}")
    public ResponseEntity<EndpointAnalyticsResponse> getEndpointAnalytics(
            @PathVariable Long endpointId) {

        return ResponseEntity.ok(
                analyticsService.getEndpointAnalytics(endpointId)
        );
    }

}
