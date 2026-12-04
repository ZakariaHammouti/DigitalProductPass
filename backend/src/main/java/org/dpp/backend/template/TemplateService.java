package org.dpp.backend.template;

import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
public class TemplateService {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public ProductTemplate getTemplate(String productType) {
        try {
            return objectMapper.readValue(
                    getClass().getResourceAsStream("/product-templates/" + productType.toLowerCase() + ".json"),
                    ProductTemplate.class
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed to load template for product type: " + productType, e);
        }
    }
}
