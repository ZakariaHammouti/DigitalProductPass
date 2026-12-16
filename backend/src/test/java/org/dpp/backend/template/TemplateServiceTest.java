package org.dpp.backend.template;

import org.dpp.backend.exceptions.ProductTypeNotFoundException;
import org.junit.jupiter.api.Test;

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
}