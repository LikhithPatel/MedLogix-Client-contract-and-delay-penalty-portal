package com.mindmatrix.medlogix.dto;

import java.math.BigDecimal;

public record DashboardSummary(
        long totalDeliveries,
        long delayedDeliveries,
        long pendingDeliveries,
        double delayRatePercent,
        BigDecimal grossPayout,
        BigDecimal totalPenalty,
        BigDecimal netPayable,
        long rejectedRecords) { }
