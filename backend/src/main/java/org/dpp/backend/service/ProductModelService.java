package org.dpp.backend.service;

import org.dpp.backend.exceptions.InvalidFieldValuesException;
import org.dpp.backend.exceptions.UserNotFoundException;
import org.dpp.backend.model.CreateProductModelRequestDto;
import org.dpp.backend.model.ProductModel;
import org.dpp.backend.repository.ProductModelRepository;
import org.dpp.backend.repository.UserRepository;
import org.dpp.backend.template.FieldLevel;
import org.dpp.backend.template.ProductTemplate;
import org.dpp.backend.template.TemplateService;
import org.dpp.backend.template.ValidationService;
import org.dpp.backend.user.AppUser;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ProductModelService {

    private final ValidationService validationService;
    private final TemplateService templateService;
    private final ProductModelRepository productModelRepository;
    private final UserRepository userRepository;

    public ProductModelService(ProductModelRepository productModelRepository,
                               UserRepository userRepository,
                               ValidationService validationService,
                               TemplateService templateService) {
        this.productModelRepository = productModelRepository;
        this.userRepository = userRepository;
        this.validationService = validationService;
        this.templateService = templateService;
    }

    public void createProductModel(CreateProductModelRequestDto requestDto, String username) {

        AppUser manufacturer = userRepository.findByUsername(username)
                .orElseThrow(UserNotFoundException::new);

        //Entwurf speichern, wenn keine Daten übermittelt werden,
        // um später die Daten zu validieren und zu speichern
        Map<String, Object> data = requestDto.data() == null ?
                Map.of() : requestDto.data();

        ProductTemplate template =
                templateService.getTemplate(requestDto.productType());
        Map<String, List<String>> errors =
                validationService.validationTypes(template, FieldLevel.MODEL, data);

        if (!errors.isEmpty()) {
            throw new InvalidFieldValuesException("Eingaben sind ungültig", errors);
        }

        Instant now = Instant.now();

        ProductModel productModel = ProductModel.builder()
                .id(UUID.randomUUID().toString())
                .manufacturerId(manufacturer.id())
                .name(requestDto.name())
                .productType(requestDto.productType())
                .data(data)
                .createdAt(now)
                .updatedAt(now)
                .build();

        productModelRepository.save(productModel);
    }
}
