package org.dpp.backend.passport;

import org.dpp.backend.exceptions.InvalidCsvException;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class CsvService {

    public List<Map<String, String>> readRows(byte[] data) {
        String text = new String(data, StandardCharsets.UTF_8).replace("\uFEFF",
                "");

        List<String> lines = text.lines().toList();

        if (lines.size() < 2) {
            throw new InvalidCsvException();
        }

        String[] headers = lines.getFirst().split(";", -1);
        List<Map<String, String>> rows = new ArrayList<>();

        for (int i = 0; i < headers.length; i++) {
            headers[i] = headers[i].trim();
            if (headers[i].replace(" ", "").equalsIgnoreCase("serialNumber")) {
                headers[i] = "Seriennummer";
            }
        }
        
        if (!Arrays.asList(headers).contains("Seriennummer")) {
            throw new InvalidCsvException();
        }

        for (int i = 1; i < lines.size(); i++) {
            String[] values = lines.get(i).split(";", -1);

            if (values.length != headers.length) {
                throw new InvalidCsvException();
            }

            Map<String, String> row = new HashMap<>();

            for (int j = 0; j < headers.length; j++) {
                row.put(headers[j].trim(), values[j].trim());
            }
            rows.add(row);
        }
        return rows;
    }
}
