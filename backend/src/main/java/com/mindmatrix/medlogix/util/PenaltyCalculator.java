package com.mindmatrix.medlogix.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Business rule: a delivery is delayed when it arrives after
 * (scheduled time + SLA window). A delayed delivery loses a flat 5% of its payout.
 */
public final class PenaltyCalculator {

    public static final BigDecimal PENALTY_RATE = new BigDecimal("0.05");

    public record Result(boolean delayed, long delayMinutes, BigDecimal penalty, BigDecimal netPayable) { }

    private PenaltyCalculator() { }

    public static Result calculate(LocalDateTime scheduledAt, LocalDateTime actualAt,
                                   int slaMinutes, BigDecimal payout) {
        BigDecimal gross = payout.setScale(2, RoundingMode.HALF_UP);
        BigDecimal noPenalty = BigDecimal.ZERO.setScale(2);

        // No actual time yet -> cannot judge; no penalty until the time is recorded.
        if (actualAt == null) {
            return new Result(false, 0, noPenalty, gross);
        }

        LocalDateTime deadline = scheduledAt.plusMinutes(slaMinutes);
        if (!actualAt.isAfter(deadline)) {          // arriving exactly at the deadline is on time
            return new Result(false, 0, noPenalty, gross);
        }

        long delayMinutes = Duration.between(deadline, actualAt).toMinutes();
        BigDecimal penalty = gross.multiply(PENALTY_RATE).setScale(2, RoundingMode.HALF_UP);
        return new Result(true, delayMinutes, penalty, gross.subtract(penalty));
    }
}
