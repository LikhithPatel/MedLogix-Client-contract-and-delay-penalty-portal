package com.mindmatrix.medlogix.dto;

import java.math.BigDecimal;

public record VendorStatement(
        String vendorName,
        long totalDeliveries,
        long delayedDeliveries,
        long pendingDeliveries,
        BigDecimal grossPayout,
        BigDecimal totalPenalty,
        BigDecimal netPayable) { }
