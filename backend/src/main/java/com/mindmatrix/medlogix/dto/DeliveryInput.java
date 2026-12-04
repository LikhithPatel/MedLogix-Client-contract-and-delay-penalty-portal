package com.mindmatrix.medlogix.dto;

/** Raw, un-validated delivery row (from CSV, JSON or the manual form). All text on purpose. */
public record DeliveryInput(
        String deliveryId,
        String vendorName,
        String contractName,
        String scheduledAt,
        String actualAt,
        String slaMinutes,
        String payout) { }
