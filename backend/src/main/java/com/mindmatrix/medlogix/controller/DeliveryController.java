package com.mindmatrix.medlogix.controller;

import com.mindmatrix.medlogix.dto.ActualTimeUpdate;
import com.mindmatrix.medlogix.dto.DeliveryInput;
import com.mindmatrix.medlogix.dto.ImportResult;
import com.mindmatrix.medlogix.model.Delivery;
import com.mindmatrix.medlogix.service.DeliveryService;
import com.mindmatrix.medlogix.util.DeliveryFileParser;
import org.springframework.core.io.ClassPathResource;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@RestController
@RequestMapping("/api/deliveries")
public class DeliveryController {

    private final DeliveryService service;
    private final DeliveryFileParser parser;

    public DeliveryController(DeliveryService service, DeliveryFileParser parser) {
        this.service = service;
        this.parser = parser;
    }

    @GetMapping
    public List<Delivery> list() {
        return service.listDeliveries();
    }

    /** Manual entry of a single delivery. */
    @PostMapping
    public ImportResult add(@RequestBody DeliveryInput input) {
        return service.importAll(List.of(input), "MANUAL");
    }

    /** Upload a CSV or JSON delivery log. */
    @PostMapping("/import")
    public ImportResult importFile(@RequestParam("file") MultipartFile file) throws IOException {
        try (InputStream in = file.getInputStream()) {
            List<DeliveryInput> rows = parser.parse(file.getOriginalFilename(), in);
            return service.importAll(rows, "FILE:" + file.getOriginalFilename());
        }
    }

    /** Loads the bundled demo file (includes deliberately bad rows). Safe to click twice. */
    @PostMapping("/import-sample")
    public ImportResult importSample() throws IOException {
        try (InputStream in = new ClassPathResource("sample-deliveries.csv").getInputStream()) {
            return service.importAll(parser.parse("sample-deliveries.csv", in), "SAMPLE");
        }
    }

    /** Record the real arrival time of a PENDING delivery. */
    @PatchMapping("/{id}/actual")
    public Delivery updateActual(@PathVariable Long id, @RequestBody ActualTimeUpdate body) {
        return service.updateActualTime(id, body.actualAt());
    }
}
