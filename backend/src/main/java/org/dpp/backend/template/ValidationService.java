package org.dpp.backend.template;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ValidationService {

    public Map<String, List<String>> validationTypes(
            ProductTemplate template,
            FieldLevel level,
            Map<String, Object> data) {

        Map<String, List<String>> errors = new HashMap<>();

        if (data == null) return errors;

        for (Map.Entry<String, Object> entry : data.entrySet()) {
            String fieldName = entry.getKey();
            Object rawValue = entry.getValue();

            Optional<TemplateField> field = template.fields().stream()
                    .filter(f -> f.name().equals(fieldName))
                    .findFirst();

            // 1. Feld gibt es im Template nicht
            if (field.isEmpty()) {
                errors.put(fieldName, List.of("Unbekanntes Feld"));
                continue;
            }

            // 2. Feld gehört zur anderen Ebene (Modell oder Pass)
            if (field.get().level() != level) {
                String message = level == FieldLevel.MODEL ? "Gehört nicht zum Modell" : "Gehört nicht zum Pass";
                errors.put(fieldName, List.of(message));
                continue;
            }

            // 3. Leerer Wert ist erlaubt (Entwurf)
            if (rawValue == null || String.valueOf(rawValue).trim().isEmpty()) {
                continue;
            }

            // 4. Typ prüfen
            String value = String.valueOf(rawValue).trim();
            switch (field.get().type()) {
                case NUMBER -> {
                    if (!isNumber(value)) {
                        errors.put(fieldName, List.of("Muss eine Zahl sein"));
                    } else if (!isInRange(value, field.get())) {
                        errors.put(fieldName, List.of("Muss zwischen " + field.get().min()
                                + " und " + field.get().max() + " liegen"));
                    }
                }
                case DATE -> {
                    if (!isDate(value)) {
                        errors.put(fieldName, List.of("Muss ein Datum sein (JJJJ-MM-TT)"));
                    }
                }
                case TEXT -> {
                    // Text ist immer gültig
                }
            }
        }

        return errors;
    }

    private boolean isNumber(String value) {
        try {
            new BigDecimal(value);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // Grenzen gelten nur, wenn das Template beide angibt
    private boolean isInRange(String value, TemplateField field) {
        if (field.min() == null || field.max() == null) {
            return true;
        }
        BigDecimal number = new BigDecimal(value);
        return number.compareTo(BigDecimal.valueOf(field.min())) >= 0
                && number.compareTo(BigDecimal.valueOf(field.max())) <= 0;
    }

    private boolean isDate(String value) {
        try {
            LocalDate.parse(value);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    //Prüfung vor dem Veröffentlichen
    public Map<String, List<String>> missingRequiredFields(ProductTemplate template,
                                                           FieldLevel level,
                                                           Map<String, Object> data) {
        Map<String, List<String>> errors = new HashMap<>();
        Map<String, Object> dataMap = data == null ? Map.of() : data;

        for (TemplateField field : template.fields()) {

            if (field.level() == level) {
                if (field.required()) {
                    Object value = dataMap.get(field.name());

                    if (value == null || String.valueOf(value).isBlank()) {
                        errors.put(field.name(), List.of("Pflichtfeld fehlt"));
                    }
                }
            }
        }
        return errors;
    }
}
