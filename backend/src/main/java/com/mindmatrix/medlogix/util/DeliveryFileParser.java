package com.mindmatrix.medlogix.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mindmatrix.medlogix.dto.DeliveryInput;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Turns an uploaded CSV or JSON file into raw DeliveryInput rows.
 * No validation here - that is the service's job, so bad rows are reported, not fatal.
 *
 * CSV columns: deliveryId,vendorName,contractName,scheduledAt,actualAt,slaMinutes,payout
 */
@Component
public class DeliveryFileParser {

    private final ObjectMapper objectMapper;

    public DeliveryFileParser(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public List<DeliveryInput> parse(String filename, InputStream in) throws IOException {
        if (filename != null && filename.toLowerCase().endsWith(".json")) {
            return objectMapper.readValue(in, new TypeReference<List<DeliveryInput>>() { });
        }
        return parseCsv(in);
    }

    private List<DeliveryInput> parseCsv(InputStream in) throws IOException {
        List<DeliveryInput> rows = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            boolean firstLine = true;
            while ((line = reader.readLine()) != null) {
                line = line.replace("\uFEFF", "");           // strip BOM from Excel exports
                if (line.isBlank()) continue;
                if (firstLine) {
                    firstLine = false;
                    if (line.toLowerCase().startsWith("deliveryid")) continue;   // header row
                }
                String[] c = line.split(",", -1);
                rows.add(new DeliveryInput(col(c, 0), col(c, 1), col(c, 2), col(c, 3),
                        col(c, 4), col(c, 5), col(c, 6)));
            }
        }
        return rows;
    }

    private static String col(String[] cells, int i) {
        if (i >= cells.length) return null;
        String v = cells[i].trim();
        return v.isEmpty() ? null : v;
    }
}
