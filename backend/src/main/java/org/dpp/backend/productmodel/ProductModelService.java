package org.dpp.backend.productmodel;

import org.dpp.backend.exceptions.InvalidFieldValuesException;
import org.dpp.backend.exceptions.ModelLockedException;
import org.dpp.backend.exceptions.ModelNameAlreadyExistsException;
import org.dpp.backend.exceptions.ProductModelNotFoundException;
import org.dpp.backend.template.FieldLevel;
import org.dpp.backend.template.ProductTemplate;
import org.dpp.backend.template.TemplateService;
import org.dpp.backend.template.ValidationService;
import org.dpp.backend.user.AppUser;
import org.dpp.backend.user.UserService;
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
    private final UserService userService;

    public ProductModelService(ProductModelRepository productModelRepository,
                               UserService userService,
                               ValidationService validationService,
                               TemplateService templateService) {
        this.productModelRepository = productModelRepository;
        this.userService = userService;
        this.validationService = validationService;
        this.templateService = templateService;
    }

    public void createProductModel(CreateProductModelRequestDto requestDto, String username) {

        AppUser manufacturer = userService.getUserByUsername(username);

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

        if (productModelRepository.existsByManufacturerIdAndName(manufacturer.id(),
                requestDto.name())) {
            throw new ModelNameAlreadyExistsException();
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
                .locked(false)
                .build();

        productModelRepository.save(productModel);
    }

    public List<ProductModel> getOwnProductModels(String username) {
        AppUser manufacturer = userService.getUserByUsername(username);

        return productModelRepository.findAllByManufacturerId(manufacturer.id());
    }

    public ProductModel getOwnProductModel(String id, String username) {
        return getOwnProductModel(id, userService.getUserByUsername(username));
    }

    public ProductModel getOwnProductModel(String id, AppUser manufacturer) {
        return productModelRepository.findByIdAndManufacturerId(id, manufacturer.id())
                .orElseThrow(ProductModelNotFoundException::new);
    }

    public void updateProductModel(String id, UpdateProductModelRequestDto requestDto,
                                   String username) {
        AppUser manufacturer = userService.getUserByUsername(username);

        ProductModel existingProductModel = getOwnProductModel(id, username);

        if (existingProductModel.locked()) {
            throw new ModelLockedException();
        }

        if (!requestDto.name().equals(existingProductModel.name())
                && productModelRepository.existsByManufacturerIdAndName(manufacturer.id(), requestDto.name())) {
            throw new ModelNameAlreadyExistsException();
        }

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

    public void lockModel(String modelId, AppUser manufacturer) {
        ProductModel existingProductModel = getOwnProductModel(modelId, manufacturer);

        ProductModel updatedProductModel = existingProductModel.toBuilder()
                .locked(true)
                .updatedAt(Instant.now())
                .build();

        productModelRepository.save(updatedProductModel);

    }


}
