package com.mindmatrix.medlogix.model;

import com.mindmatrix.medlogix.util.PenaltyCalculator;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "deliveries")
public class Delivery {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String deliveryId;

    @Column(nullable = false)
    private String vendorName;

    @Column(nullable = false)
    private String contractName;

    @Column(nullable = false)
    private LocalDateTime scheduledAt;

    private LocalDateTime actualAt;

    @Column(nullable = false)
    private int slaMinutes;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal payout;

    @Column(name = "is_delayed", nullable = false)   // DELAYED is a reserved word in MySQL
    private boolean delayed;

    @Column(nullable = false)
    private long delayMinutes;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal penaltyAmount;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal netPayable;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeliveryStatus status;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    /** Re-runs the SLA / penalty rules and stores the outcome on this record. */
    public void recalculate() {
        PenaltyCalculator.Result r = PenaltyCalculator.calculate(scheduledAt, actualAt, slaMinutes, payout);
        this.delayed = r.delayed();
        this.delayMinutes = r.delayMinutes();
        this.penaltyAmount = r.penalty();
        this.netPayable = r.netPayable();
        this.status = actualAt == null ? DeliveryStatus.PENDING
                : (r.delayed() ? DeliveryStatus.DELAYED : DeliveryStatus.ON_TIME);
    }

    public Long getId() { return id; }
    public String getDeliveryId() { return deliveryId; }
    public void setDeliveryId(String deliveryId) { this.deliveryId = deliveryId; }
    public String getVendorName() { return vendorName; }
    public void setVendorName(String vendorName) { this.vendorName = vendorName; }
    public String getContractName() { return contractName; }
    public void setContractName(String contractName) { this.contractName = contractName; }
    public LocalDateTime getScheduledAt() { return scheduledAt; }
    public void setScheduledAt(LocalDateTime scheduledAt) { this.scheduledAt = scheduledAt; }
    public LocalDateTime getActualAt() { return actualAt; }
    public void setActualAt(LocalDateTime actualAt) { this.actualAt = actualAt; }
    public int getSlaMinutes() { return slaMinutes; }
    public void setSlaMinutes(int slaMinutes) { this.slaMinutes = slaMinutes; }
    public BigDecimal getPayout() { return payout; }
    public void setPayout(BigDecimal payout) { this.payout = payout; }
    public boolean isDelayed() { return delayed; }
    public long getDelayMinutes() { return delayMinutes; }
    public BigDecimal getPenaltyAmount() { return penaltyAmount; }
    public BigDecimal getNetPayable() { return netPayable; }
    public DeliveryStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
