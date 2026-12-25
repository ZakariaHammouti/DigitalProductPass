package org.dpp.backend.template;

import org.dpp.backend.exceptions.ProductTypeNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TemplateServiceTest {

    private final TemplateService templateService = new TemplateService();

    @Test
    void getTemplate_loadsBatteryTemplate() {
        ProductTemplate template = templateService.getTemplate("BATTERY");

        assertThat(template.productType()).isEqualTo("BATTERY");
        assertThat(template.fields()).hasSize(10);

        TemplateField capacity = template.fields().stream()
                .filter(field -> field.name().equals("capacityKWh"))
                .findFirst()
                .orElseThrow();
        assertThat(capacity.type()).isEqualTo(FieldType.NUMBER);
        assertThat(capacity.level()).isEqualTo(FieldLevel.MODEL);
        assertThat(capacity.required()).isTrue();
    }

    @Test
    void getTemplate_throws_whenProductTypeUnknown() {
        assertThatThrownBy(() -> templateService.getTemplate("UNKNOWN"))
                .isInstanceOf(ProductTypeNotFoundException.class)
                .hasMessage("Produkttyp nicht gefunden");
    }

    @Test
    void getTemplate_loadsTemplate_ignoringCase() {
        assertThat(templateService.getTemplate("battery").productType()).isEqualTo("BATTERY");
    }

    @ParameterizedTest
    @ValueSource(strings = {"../battery", "../../application", "battery/../battery", "..\\battery", ""})
    void getTemplate_throws_whenProductTypeIsPathOrEmpty(String productType) {
        assertThatThrownBy(() -> templateService.getTemplate(productType))
                .isInstanceOf(ProductTypeNotFoundException.class);
    }

    @Test
    void getTemplate_throws_whenProductTypeNull() {
        assertThatThrownBy(() -> templateService.getTemplate(null))
                .isInstanceOf(ProductTypeNotFoundException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"TEXTILE", "TIRE", "FURNITURE"})
    void getTemplate_loadsOtherProductTypes(String productType) {
        ProductTemplate template = templateService.getTemplate(productType);

        assertThat(template.productType()).isEqualTo(productType);
        assertThat(template.fields()).hasSize(8);
    }
}
