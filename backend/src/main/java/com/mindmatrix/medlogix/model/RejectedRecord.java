package com.mindmatrix.medlogix.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/** A row that failed validation. Kept so nothing is silently lost. */
@Entity
@Table(name = "rejected_records")
public class RejectedRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String source;

    @Column(nullable = false, length = 2000)
    private String rawData;

    @Column(nullable = false)
    private String reason;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected RejectedRecord() { }

    public RejectedRecord(String source, String rawData, String reason) {
        this.source = source;
        this.rawData = rawData.length() > 2000 ? rawData.substring(0, 2000) : rawData;
        this.reason = reason;
    }

    public Long getId() { return id; }
    public String getSource() { return source; }
    public String getRawData() { return rawData; }
    public String getReason() { return reason; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
