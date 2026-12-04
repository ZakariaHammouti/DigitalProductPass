package org.dpp.backend.template;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ValidationServiceTest {

    private final ValidationService validationService = new ValidationService();
    private final ProductTemplate template = new TemplateService().getTemplate("BATTERY");

    @Test
    void validationTypes_returnsNoErrors_whenDataIsValid() {
        Map<String, Object> data = Map.of("capacityKWh", "75", "chemistry", "LFP");

        assertThat(validationService.validationTypes(template, FieldLevel.MODEL, data)).isEmpty();
    }

    @Test
    void validationTypes_acceptsDecimalNumber() {
        Map<String, Object> data = Map.of("capacityKWh", "75.5");

        assertThat(validationService.validationTypes(template, FieldLevel.MODEL, data)).isEmpty();
    }

    @Test
    void validationTypes_returnsError_whenNumberFieldContainsText() {
        Map<String, Object> data = Map.of("capacityKWh", "abc");

        Map<String, List<String>> errors = validationService.validationTypes(template, FieldLevel.MODEL, data);

        assertThat(errors.get("capacityKWh")).containsExactly("Muss eine Zahl sein");
    }

    @Test
    void validationTypes_returnsNoErrors_whenValueIsEmpty() {
        Map<String, Object> data = Map.of("capacityKWh", "");

        assertThat(validationService.validationTypes(template, FieldLevel.MODEL, data)).isEmpty();
    }

    @Test
    void validationTypes_returnsNoErrors_whenValueIsNull() {
        Map<String, Object> data = new HashMap<>();
        data.put("capacityKWh", null);

        assertThat(validationService.validationTypes(template, FieldLevel.MODEL, data)).isEmpty();
    }

    @Test
    void validationTypes_returnsError_whenFieldIsUnknown() {
        Map<String, Object> data = Map.of("color", "rot");

        Map<String, List<String>> errors = validationService.validationTypes(template, FieldLevel.MODEL, data);

        assertThat(errors.get("color")).containsExactly("Unbekanntes Feld");
    }

    @Test
    void validationTypes_returnsError_whenItemFieldIsSentForModel() {
        Map<String, Object> data = Map.of("testReports", "Bericht 2026");

        Map<String, List<String>> errors = validationService.validationTypes(template, FieldLevel.MODEL, data);

        assertThat(errors.get("testReports")).containsExactly("Gehört nicht zum Modell");
    }

    @Test
    void validationTypes_returnsError_whenDateIsInvalid() {
        Map<String, Object> data = Map.of("manufacturingDate", "kein Datum");

        Map<String, List<String>> errors = validationService.validationTypes(template, FieldLevel.ITEM, data);

        assertThat(errors.get("manufacturingDate")).containsExactly("Muss ein Datum sein (JJJJ-MM-TT)");
    }

    @Test
    void validationTypes_acceptsValidDate() {
        Map<String, Object> data = Map.of("manufacturingDate", "2026-12-04");

        assertThat(validationService.validationTypes(template, FieldLevel.ITEM, data)).isEmpty();
    }
}