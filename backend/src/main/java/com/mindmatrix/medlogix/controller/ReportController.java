package com.mindmatrix.medlogix.controller;

import com.mindmatrix.medlogix.dto.DashboardSummary;
import com.mindmatrix.medlogix.dto.VendorStatement;
import com.mindmatrix.medlogix.model.AuditLog;
import com.mindmatrix.medlogix.model.RejectedRecord;
import com.mindmatrix.medlogix.service.DeliveryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ReportController {

    private final DeliveryService service;

    public ReportController(DeliveryService service) {
        this.service = service;
    }

    @GetMapping("/reports/summary")
    public DashboardSummary summary() {
        return service.summary();
    }

    @GetMapping("/reports/vendors")
    public List<VendorStatement> vendorStatements() {
        return service.vendorStatements();
    }

    @GetMapping("/audit")
    public List<AuditLog> audit() {
        return service.recentAudit();
    }

    @GetMapping("/rejected")
    public List<RejectedRecord> rejected() {
        return service.recentRejected();
    }
}
