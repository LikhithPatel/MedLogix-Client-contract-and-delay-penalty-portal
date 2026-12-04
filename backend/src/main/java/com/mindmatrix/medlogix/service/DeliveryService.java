package com.mindmatrix.medlogix.service;

import com.mindmatrix.medlogix.dto.*;
import com.mindmatrix.medlogix.exception.InvalidDeliveryException;
import com.mindmatrix.medlogix.model.AuditLog;
import com.mindmatrix.medlogix.model.Delivery;
import com.mindmatrix.medlogix.model.DeliveryStatus;
import com.mindmatrix.medlogix.model.RejectedRecord;
import com.mindmatrix.medlogix.repository.AuditLogRepository;
import com.mindmatrix.medlogix.repository.DeliveryRepository;
import com.mindmatrix.medlogix.repository.RejectedRecordRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class DeliveryService {

    private final DeliveryRepository deliveries;
    private final AuditLogRepository audits;
    private final RejectedRecordRepository rejects;

    public DeliveryService(DeliveryRepository deliveries, AuditLogRepository audits,
                           RejectedRecordRepository rejects) {
        this.deliveries = deliveries;
        this.audits = audits;
        this.rejects = rejects;
    }

    // ------------------------------------------------------------------ ingestion

    /** Validates and stores each row. A bad row is recorded as rejected - it never stops the batch. */
    public ImportResult importAll(List<DeliveryInput> inputs, String source) {
        int accepted = 0;
        List<String> messages = new ArrayList<>();

        for (DeliveryInput in : inputs) {
            try {
                save(in);
                accepted++;
            } catch (InvalidDeliveryException | DataIntegrityViolationException e) {
                String reason = e instanceof InvalidDeliveryException ? e.getMessage() : "Duplicate delivery ID";
                rejects.save(new RejectedRecord(source, in.toString(), reason));
                messages.add(describe(in) + ": " + reason);
            }
        }

        int rejected = inputs.size() - accepted;
        audits.save(new AuditLog(null, "IMPORT", source + " -> " + inputs.size() + " rows, "
                + accepted + " accepted, " + rejected + " rejected"));
        return new ImportResult(inputs.size(), accepted, rejected, messages);
    }

    private void save(DeliveryInput in) {
        String deliveryId = clean(in.deliveryId());
        if (deliveryId == null) throw new InvalidDeliveryException("Missing delivery ID");

        String vendor = clean(in.vendorName());
        if (vendor == null) throw new InvalidDeliveryException("Missing vendor name");

        String contract = clean(in.contractName());
        if (contract == null) contract = "General";

        LocalDateTime scheduled = parseTime(in.scheduledAt());
        if (scheduled == null) throw new InvalidDeliveryException("Missing or invalid scheduled timestamp");

        LocalDateTime actual = null;                 // missing actual time is allowed -> PENDING
        if (clean(in.actualAt()) != null) {
            actual = parseTime(in.actualAt());
            if (actual == null) throw new InvalidDeliveryException("Invalid actual delivery timestamp");
        }

        int sla = parseSla(in.slaMinutes());
        BigDecimal payout = parsePayout(in.payout());

        if (deliveries.existsByDeliveryId(deliveryId)) {
            throw new InvalidDeliveryException("Duplicate delivery ID");
        }

        Delivery d = new Delivery();
        d.setDeliveryId(deliveryId);
        d.setVendorName(vendor);
        d.setContractName(contract);
        d.setScheduledAt(scheduled);
        d.setActualAt(actual);
        d.setSlaMinutes(sla);
        d.setPayout(payout);
        d.recalculate();
        deliveries.save(d);

        audits.save(new AuditLog(deliveryId, "CALCULATED", calculationNote(d)));
    }

    /** Fills in the actual delivery time for a PENDING record and recalculates the penalty. */
    @Transactional
    public Delivery updateActualTime(Long id, String actualAt) {
        Delivery d = deliveries.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Delivery not found"));
        LocalDateTime actual = parseTime(actualAt);
        if (actual == null) throw new InvalidDeliveryException("Missing or invalid actual delivery timestamp");

        d.setActualAt(actual);
        d.recalculate();
        deliveries.save(d);
        audits.save(new AuditLog(d.getDeliveryId(), "ACTUAL_TIME_UPDATED", calculationNote(d)));
        return d;
    }

    // ------------------------------------------------------------------ reporting

    public List<Delivery> listDeliveries() {
        return deliveries.findAllByOrderByScheduledAtDesc();
    }

    public List<VendorStatement> vendorStatements() {
        Map<String, List<Delivery>> byVendor = deliveries.findAll().stream()
                .collect(Collectors.groupingBy(Delivery::getVendorName, TreeMap::new, Collectors.toList()));

        List<VendorStatement> statements = new ArrayList<>();
        byVendor.forEach((vendor, list) -> statements.add(new VendorStatement(
                vendor,
                list.size(),
                list.stream().filter(Delivery::isDelayed).count(),
                list.stream().filter(x -> x.getStatus() == DeliveryStatus.PENDING).count(),
                sum(list, Delivery::getPayout),
                sum(list, Delivery::getPenaltyAmount),
                sum(list, Delivery::getNetPayable))));
        return statements;
    }

    public DashboardSummary summary() {
        List<Delivery> all = deliveries.findAll();
        long total = all.size();
        long delayed = all.stream().filter(Delivery::isDelayed).count();
        long pending = all.stream().filter(x -> x.getStatus() == DeliveryStatus.PENDING).count();
        double rate = total == 0 ? 0 : Math.round(delayed * 1000.0 / total) / 10.0;
        return new DashboardSummary(total, delayed, pending, rate,
                sum(all, Delivery::getPayout), sum(all, Delivery::getPenaltyAmount),
                sum(all, Delivery::getNetPayable), rejects.count());
    }

    public List<AuditLog> recentAudit() {
        return audits.findTop200ByOrderByIdDesc();
    }

    public List<RejectedRecord> recentRejected() {
        return rejects.findTop200ByOrderByIdDesc();
    }

    // ------------------------------------------------------------------ helpers

    private static BigDecimal sum(List<Delivery> list, Function<Delivery, BigDecimal> field) {
        return list.stream().map(field).reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
    }

    private static String clean(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }

    private static LocalDateTime parseTime(String s) {
        String v = clean(s);
        if (v == null) return null;
        try {
            return LocalDateTime.parse(v.replace(' ', 'T'));   // 2026-11-02T09:00 or 2026-11-02 09:00
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private static int parseSla(String s) {
        String v = clean(s);
        if (v == null) return 0;                               // no grace window
        try {
            int minutes = Integer.parseInt(v);
            if (minutes < 0) throw new InvalidDeliveryException("SLA minutes cannot be negative");
            return minutes;
        } catch (NumberFormatException e) {
            throw new InvalidDeliveryException("Invalid SLA minutes");
        }
    }

    private static BigDecimal parsePayout(String s) {
        String v = clean(s);
        if (v == null) throw new InvalidDeliveryException("Missing payout amount");
        BigDecimal amount;
        try {
            amount = new BigDecimal(v);
        } catch (NumberFormatException e) {
            throw new InvalidDeliveryException("Invalid payout amount");
        }
        if (amount.signum() < 0) throw new InvalidDeliveryException("Negative payout value");
        return amount.setScale(2, RoundingMode.HALF_UP);
    }

    private static String describe(DeliveryInput in) {
        return clean(in.deliveryId()) == null ? "(no delivery ID)" : in.deliveryId().trim();
    }

    private static String calculationNote(Delivery d) {
        return "status=" + d.getStatus() + ", payout=" + d.getPayout() + ", penalty=" + d.getPenaltyAmount()
                + ", net=" + d.getNetPayable() + ", delayMinutes=" + d.getDelayMinutes();
    }
}
