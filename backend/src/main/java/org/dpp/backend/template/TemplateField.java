package org.dpp.backend.template;

import java.util.List;

public record TemplateField(
        String name,
        FieldType type,
        boolean required,
        FieldLevel level,
        String label,
        List<Visibility> visibility
) {
}
