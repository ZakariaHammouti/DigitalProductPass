package org.dpp.backend.template;

import java.util.List;

public record ProductTemplate(
        String productType,
        List<TemplateField> fields
) {
}
