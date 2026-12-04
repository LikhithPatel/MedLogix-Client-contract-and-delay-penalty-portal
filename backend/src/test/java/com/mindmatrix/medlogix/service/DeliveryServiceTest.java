package com.mindmatrix.medlogix.service;

import com.mindmatrix.medlogix.dto.DeliveryInput;
import com.mindmatrix.medlogix.dto.ImportResult;
import com.mindmatrix.medlogix.model.DeliveryStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")   // uses the separate medlogix_test MySQL schema
@Transactional   // each test rolls back, so tests do not affect each other
class DeliveryServiceTest {

    @Autowired
    DeliveryService service;

    private static DeliveryInput row(String id, String scheduled, String actual, String payout) {
        return new DeliveryInput(id, "TestVendor", "TestHospital", scheduled, actual, "30", payout);
    }

    @Test
    void duplicateDeliveryIdIsRejectedNotCrashed() {
        ImportResult r = service.importAll(List.of(
                row("T-1", "2026-11-02T09:00", "2026-11-02T09:10", "1000"),
                row("T-1", "2026-11-02T09:00", "2026-11-02T09:10", "1000")), "TEST");
        assertThat(r.accepted()).isEqualTo(1);
        assertThat(r.rejected()).isEqualTo(1);
        assertThat(service.listDeliveries()).hasSize(1);
    }

    @Test
    void negativePayoutIsRejected() {
        ImportResult r = service.importAll(List.of(
                row("T-2", "2026-11-02T09:00", "2026-11-02T09:10", "-500")), "TEST");
        assertThat(r.rejected()).isEqualTo(1);
        assertThat(r.messages().get(0)).contains("Negative payout");
    }

    @Test
    void missingScheduledTimestampIsRejected() {
        ImportResult r = service.importAll(List.of(row("T-3", null, "2026-11-02T09:10", "1000")), "TEST");
        assertThat(r.rejected()).isEqualTo(1);
    }

    @Test
    void missingActualTimestampIsStoredAsPendingWithNoPenalty() {
        service.importAll(List.of(row("T-4", "2026-11-02T09:00", null, "1000")), "TEST");
        var saved = service.listDeliveries().get(0);
        assertThat(saved.getStatus()).isEqualTo(DeliveryStatus.PENDING);
        assertThat(saved.getPenaltyAmount()).isEqualByComparingTo("0.00");
    }

    @Test
    void lateDeliveryIsPenalisedAndAppearsInVendorStatement() {
        service.importAll(List.of(
                row("T-5", "2026-11-02T09:00", "2026-11-02T11:00", "1000"),
                row("T-6", "2026-11-02T09:00", "2026-11-02T09:05", "1000")), "TEST");
        var statement = service.vendorStatements().get(0);
        assertThat(statement.delayedDeliveries()).isEqualTo(1);
        assertThat(statement.totalPenalty()).isEqualByComparingTo("50.00");
        assertThat(statement.netPayable()).isEqualByComparingTo("1950.00");
    }
}
