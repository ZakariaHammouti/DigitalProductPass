package org.dpp.backend.productmodel;

import org.dpp.backend.exceptions.InvalidFieldValuesException;
import org.dpp.backend.exceptions.ProductModelNotFoundException;
import org.dpp.backend.exceptions.UserNotFoundException;
import org.dpp.backend.user.UserRepository;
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

    public List<ProductModel> getOwnProductModels(String userName) {
        AppUser manufacturer = userRepository.findByUsername(userName)
                .orElseThrow(UserNotFoundException::new);

        return productModelRepository.findAllByManufacturerId(manufacturer.id());
    }

    public ProductModel getOwnProductModel(String id, String username) {
        AppUser manufacturer = userRepository.findByUsername(username)
                .orElseThrow(UserNotFoundException::new);

        return productModelRepository.findByIdAndManufacturerId(id, manufacturer.id())
                .orElseThrow(ProductModelNotFoundException::new);
    }

    public void updateProductModel(String id, UpdateProductModelRequestDto requestDto, String username) {
        AppUser manufacturer = userRepository.findByUsername(username)
                .orElseThrow(UserNotFoundException::new);

        ProductModel existingProductModel = productModelRepository.findByIdAndManufacturerId(id, manufacturer.id())
                .orElseThrow(ProductModelNotFoundException::new);

        Map<String, Object> data = requestDto.data() == null ?
                existingProductModel.data() : requestDto.data();

        ProductTemplate template =
                templateService.getTemplate(existingProductModel.productType());
        Map<String, List<String>> errors =
                validationService.validationTypes(template, FieldLevel.MODEL, data);

        if (!errors.isEmpty()) {
            throw new InvalidFieldValuesException("Eingaben sind ungültig", errors);
        }

        ProductModel updatedProductModel = existingProductModel.toBuilder()
                .name(requestDto.name())
                .data(data)
                .updatedAt(Instant.now())
                .build();

        productModelRepository.save(updatedProductModel);
    }
}
