package com.mindmatrix.medlogix.util;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class PenaltyCalculatorTest {

    private static final LocalDateTime SCHEDULED = LocalDateTime.of(2026, 11, 2, 9, 0);

    @Test
    void onTimeDeliveryHasNoPenalty() {
        var r = PenaltyCalculator.calculate(SCHEDULED, SCHEDULED.plusMinutes(20), 30, new BigDecimal("1000"));
        assertThat(r.delayed()).isFalse();
        assertThat(r.penalty()).isEqualByComparingTo("0.00");
        assertThat(r.netPayable()).isEqualByComparingTo("1000.00");
    }

    @Test
    void arrivingExactlyAtDeadlineIsOnTime() {
        var r = PenaltyCalculator.calculate(SCHEDULED, SCHEDULED.plusMinutes(30), 30, new BigDecimal("1000"));
        assertThat(r.delayed()).isFalse();
    }

    @Test
    void lateDeliveryLoses5Percent() {
        var r = PenaltyCalculator.calculate(SCHEDULED, SCHEDULED.plusMinutes(75), 30, new BigDecimal("1000"));
        assertThat(r.delayed()).isTrue();
        assertThat(r.delayMinutes()).isEqualTo(45);
        assertThat(r.penalty()).isEqualByComparingTo("50.00");
        assertThat(r.netPayable()).isEqualByComparingTo("950.00");
    }

    @Test
    void penaltyIsRoundedToTwoDecimals() {
        var r = PenaltyCalculator.calculate(SCHEDULED, SCHEDULED.plusHours(5), 0, new BigDecimal("333.33"));
        assertThat(r.penalty()).isEqualByComparingTo("16.67");
        assertThat(r.netPayable()).isEqualByComparingTo("316.66");
    }

    @Test
    void missingActualTimeMeansNoPenaltyYet() {
        var r = PenaltyCalculator.calculate(SCHEDULED, null, 30, new BigDecimal("500"));
        assertThat(r.delayed()).isFalse();
        assertThat(r.netPayable()).isEqualByComparingTo("500.00");
    }
}
