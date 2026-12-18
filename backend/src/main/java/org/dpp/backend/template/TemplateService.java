package org.dpp.backend.template;

import org.dpp.backend.exceptions.ProductTypeNotFoundException;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.io.InputStream;

@Service
public class TemplateService {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public ProductTemplate getTemplate(String productType) {

        if (productType == null || !productType.matches("[a-zA-Z]+")) {
            throw new ProductTypeNotFoundException();
        }
        
        InputStream templateStream = getClass().getResourceAsStream(
                "/product-templates/" + productType.toLowerCase() + ".json");

        if (templateStream == null) {
            throw new ProductTypeNotFoundException();
        }

        try {
            return objectMapper.readValue(templateStream, ProductTemplate.class);
        } catch (Exception e) {
            throw new RuntimeException("Template für Produkttyp "
                    + productType + " konnte nicht geladen werden", e);
        }
    }
}
