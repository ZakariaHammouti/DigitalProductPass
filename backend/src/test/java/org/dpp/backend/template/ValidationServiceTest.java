package org.dpp.backend.template;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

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

    @Test
    void missingRequiredFields_returnsNoErrors_whenAllRequiredModelFieldsAreFilled() {
        Map<String, Object> data = Map.of(
                "chemistry", "LFP",
                "capacityKWh", "75",
                "co2FootprintKgPerKWh", "60",
                "recycledContent", "20",
                "disassemblyInstructions", "Schrauben lösen",
                "safetyInstructions", "Nicht öffnen",
                "detailedComposition", "Lithium, Eisen, Phosphat");

        Map<String, List<String>> errors =
                validationService.missingRequiredFields(template, FieldLevel.MODEL, data);

        assertThat(errors).isEmpty();
    }

    @Test
    void missingRequiredFields_returnsNoErrors_whenAllRequiredItemFieldsAreFilled() {
        Map<String, Object> data = Map.of(
                "manufacturingDate", "2026-12-01",
                "manufacturingPlace", "Berlin",
                "testReports", "Prüfbericht 2026-17");

        Map<String, List<String>> errors =
                validationService.missingRequiredFields(template, FieldLevel.ITEM, data);

        assertThat(errors).isEmpty();
    }

    @Test
    void missingRequiredFields_returnsErrors_whenRequiredItemFieldsAreMissing() {
        Map<String, Object> data = Map.of("manufacturingPlace", "Berlin");

        Map<String, List<String>> errors =
                validationService.missingRequiredFields(template, FieldLevel.ITEM, data);

        assertThat(errors).containsOnlyKeys("manufacturingDate", "testReports");
        assertThat(errors.get("manufacturingDate")).containsExactly("Pflichtfeld fehlt");
        assertThat(errors.get("testReports")).containsExactly("Pflichtfeld fehlt");
    }

    @Test
    void missingRequiredFields_returnsError_whenValueIsNull() {
        Map<String, Object> data = new HashMap<>();
        data.put("manufacturingDate", "2026-12-01");
        data.put("testReports", null);

        Map<String, List<String>> errors =
                validationService.missingRequiredFields(template, FieldLevel.ITEM, data);

        assertThat(errors).containsOnlyKeys("testReports");
        assertThat(errors.get("testReports")).containsExactly("Pflichtfeld fehlt");
    }

    @Test
    void missingRequiredFields_returnsError_whenValueIsEmpty() {
        Map<String, Object> data = Map.of(
                "manufacturingDate", "2026-12-01",
                "testReports", "");

        Map<String, List<String>> errors =
                validationService.missingRequiredFields(template, FieldLevel.ITEM, data);

        assertThat(errors).containsOnlyKeys("testReports");
    }

    @Test
    void missingRequiredFields_returnsError_whenValueIsOnlySpaces() {
        Map<String, Object> data = Map.of(
                "manufacturingDate", "2026-12-01",
                "testReports", "   ");

        Map<String, List<String>> errors =
                validationService.missingRequiredFields(template, FieldLevel.ITEM, data);

        assertThat(errors).containsOnlyKeys("testReports");
    }

    @Test
    void missingRequiredFields_returnsNoError_whenOptionalFieldIsEmpty() {
        Map<String, Object> data = Map.of(
                "manufacturingDate", "2026-12-01",
                "testReports", "Prüfbericht 2026-17",
                "manufacturingPlace", "");

        Map<String, List<String>> errors =
                validationService.missingRequiredFields(template, FieldLevel.ITEM, data);

        assertThat(errors).isEmpty();
    }

    @Test
    void missingRequiredFields_ignoresFieldsOfOtherLevel() {
        Map<String, Object> data = Map.of(
                "manufacturingDate", "2026-12-01",
                "testReports", "Prüfbericht 2026-17");

        Map<String, List<String>> errors =
                validationService.missingRequiredFields(template, FieldLevel.ITEM, data);

        assertThat(errors).doesNotContainKeys("chemistry", "capacityKWh", "safetyInstructions");
        assertThat(errors).isEmpty();
    }

    @Test
    void missingRequiredFields_returnsAllRequiredFieldsOfLevel_whenDataIsNull() {
        Map<String, List<String>> errors =
                validationService.missingRequiredFields(template, FieldLevel.ITEM, null);

        assertThat(errors).containsOnlyKeys("manufacturingDate", "testReports");
    }

    @Test
    void validationTypes_returnsNoErrors_whenDataIsNull() {
        Map<String, List<String>> errors =
                validationService.validationTypes(template, FieldLevel.MODEL, null);

        assertThat(errors).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "20.5", "100"})
    void validationTypes_acceptsRecycledContentWithinRange(String value) {
        Map<String, Object> data = Map.of("recycledContent", value);

        assertThat(validationService.validationTypes(template, FieldLevel.MODEL, data)).isEmpty();
    }

    @ParameterizedTest
    @CsvSource({"BATTERY,100.1", "BATTERY,-1", "TEXTILE,101", "FURNITURE,101"})
    void validationTypes_returnsError_whenRecycledContentIsOutOfRange(String productType, String value) {
        ProductTemplate productTemplate = new TemplateService().getTemplate(productType);

        Map<String, List<String>> errors = validationService.validationTypes(
                productTemplate, FieldLevel.MODEL, Map.of("recycledContent", value));

        assertThat(errors.get("recycledContent")).containsExactly("Muss zwischen 0 und 100 liegen");
    }

    @Test
    void validationTypes_acceptsLargeNumber_whenFieldHasNoRange() {
        Map<String, Object> data = Map.of("capacityKWh", "500");

        assertThat(validationService.validationTypes(template, FieldLevel.MODEL, data)).isEmpty();
    }
}
