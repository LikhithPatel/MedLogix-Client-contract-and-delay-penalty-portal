package com.mindmatrix.medlogix.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/** Append-only record of every calculation and change. */
@Entity
@Table(name = "audit_logs")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String deliveryId;

    @Column(nullable = false)
    private String action;

    @Column(nullable = false, length = 1000)
    private String details;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected AuditLog() { }

    public AuditLog(String deliveryId, String action, String details) {
        this.deliveryId = deliveryId;
        this.action = action;
        this.details = details;
    }

    public Long getId() { return id; }
    public String getDeliveryId() { return deliveryId; }
    public String getAction() { return action; }
    public String getDetails() { return details; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
