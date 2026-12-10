package com.pulsewatch.entity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name="Monitored_Endpoints")

public class MonitoredEndpoint {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String url;
    private int checkIntervalSeconds=30;
    private int timeoutMs=5000;
    private int slowThresholdMs=2000;
    private int failureThreshold=3;
    private int consecutiveFailures;
    private boolean active=true;
    private Instant lastCheckedAt;
    private Instant createdAt;
    private Instant updatedAt;
    private boolean deleted;

}

