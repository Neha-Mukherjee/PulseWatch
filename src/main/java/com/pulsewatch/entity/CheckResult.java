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
    @ManyToOne
    private MonitoredEndpoint endpoint;
    private Integer httpStatus;
    private Long latencyMs;
    @Enumerated(EnumType.STRING)
    private CheckStatus status;
    private Instant checkedAt;
    private String errorMessage;
}
