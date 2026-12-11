package com.pulsewatch.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name ="Check_Result")
public class CheckResult {
    public enum CheckStatus {
        HEALTHY,SLOW,TIMEOUT,HTTP_ERROR,NETWORK_ERROR;
    }
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "endpoint_id",nullable = false)
    private MonitoredEndpoint endpoint;
    @Column
    private Integer httpStatus;
    @Column(nullable = false)
    private Long latencyMs;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CheckStatus status;
    @Column(nullable = false)
    private Instant checkedAt;
    @Column
    private String errorMessage;
}
