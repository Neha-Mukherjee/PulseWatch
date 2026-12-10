package com.pulsewatch.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;


@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Table(name = "Alerts")
public class Alert {
    public enum AlertStatus{
        OPEN,RESOLVED;
    }
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    private MonitoredEndpoint endpoint;
    @Enumerated(EnumType.STRING)
    private AlertStatus status;
    private String message;
    private int failureCountAtTrigger;
    private Instant openedAt;
    private Instant resolvedAt;
}
