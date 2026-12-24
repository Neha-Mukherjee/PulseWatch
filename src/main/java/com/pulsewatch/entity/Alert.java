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
    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "endpoint_id",nullable = false)
    private MonitoredEndpoint endpoint;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AlertStatus status = AlertStatus.OPEN;
    @Column(nullable = false)
    private String message;
    @Column(nullable = false)
    private int failureCountAtTrigger;
    @Column(nullable = false)
    private Instant openedAt;
    @Column
    private Instant resolvedAt;
}
