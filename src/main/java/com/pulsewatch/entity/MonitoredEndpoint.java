package com.pulsewatch.entity;
import jakarta.persistence.*;
import lombok.*;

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
    @Column(nullable = false)
    private String name;
    @Column(nullable = false)
    private String url;
    @Column( nullable = false)
    private int checkIntervalSeconds=30;
    @Column(nullable = false)
    private int timeoutMs=5000;
    @Column(nullable = false)
    private int slowThresholdMs=2000;
    @Column( nullable = false)
    private int failureThreshold=3;
    @Column(nullable = false)
    private int consecutiveFailures;
    @Column(nullable = false)
    private boolean active=true;
    @Column
    private Instant lastCheckedAt;
    @Setter(AccessLevel.NONE)
    @Column(nullable = false,updatable = false)
    private Instant createdAt;
    @Column(nullable = false)
    private Instant updatedAt;
    @Column(nullable = false)
    private boolean deleted=false;

    @PrePersist
    public void autoTimestamps(){
         Instant currTime = Instant.now();
        createdAt=currTime;
        updatedAt=currTime;
    }

    @PreUpdate
    public void updateTimestamp(){
        Instant updateTime = Instant.now();
        updatedAt=updateTime;
    }
}

