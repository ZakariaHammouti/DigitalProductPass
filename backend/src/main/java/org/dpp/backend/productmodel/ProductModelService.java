package org.dpp.backend.productmodel;

import org.dpp.backend.aisuggestions.DatasheetUpload;
import org.dpp.backend.aisuggestions.DatasheetUploadRepository;
import org.dpp.backend.exceptions.*;
import org.dpp.backend.passport.PassportRepository;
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
    private final DatasheetUploadRepository datasheetUploadRepository;
    private final PassportRepository passportRepository;

    public ProductModelService(ProductModelRepository productModelRepository,
                               UserService userService,
                               ValidationService validationService,
                               TemplateService templateService,
                               DatasheetUploadRepository datasheetUploadRepository, PassportRepository passportRepository) {
        this.productModelRepository = productModelRepository;
        this.userService = userService;
        this.validationService = validationService;
        this.templateService = templateService;
        this.datasheetUploadRepository = datasheetUploadRepository;
        this.passportRepository = passportRepository;
    }

    public ProductModel createProductModel(CreateProductModelRequestDto requestDto, String username) {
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

        DatasheetUpload upload = null;

        if (requestDto.uploadId() != null) {
            upload = datasheetUploadRepository
                    .findByIdAndManufacturerIdAndModelIdIsNull(requestDto.uploadId(), manufacturer.id())
                    .orElseThrow(DatasheetUploadNotFoundException::new);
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

        if (upload != null) {
            datasheetUploadRepository.save(upload.toBuilder().modelId(productModel.id()).build());
        }
        return productModel;
    }

    public List<ProductModelOverviewDto> getOwnProductModels(String username) {
        AppUser manufacturer = userService.getUserByUsername(username);

        List<ProductModel> models = productModelRepository.
                findAllByManufacturerId(manufacturer.id());

        return models.stream()
                .map(model -> new ProductModelOverviewDto(
                        model.id(),
                        model.name(),
                        model.productType(),
                        model.updatedAt(),
                        model.locked(),
                        passportRepository.existsByModelId(model.id())))
                .toList();
    }

    public ProductModel getOwnProductModel(String id, String username) {
        return getOwnProductModel(id, userService.getUserByUsername(username));
    }

    public ProductModel getProductModel(String id) {
        return productModelRepository.findById(id)
                .orElseThrow(ProductModelNotFoundException::new);
    }

    public ProductModel getOwnProductModel(String id, AppUser manufacturer) {
        return productModelRepository.findByIdAndManufacturerId(id, manufacturer.id())
                .orElseThrow(ProductModelNotFoundException::new);
    }

    public void updateProductModel(String id, UpdateProductModelRequestDto requestDto,
                                   String username) {
        AppUser manufacturer = userService.getUserByUsername(username);

        ProductModel existingProductModel = getOwnProductModel(id, manufacturer);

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

    public void deleteProductModel(String modelId, String username) {
        AppUser manufacturer = userService.getUserByUsername(username);

        ProductModel existingProductModel = getOwnProductModel(modelId, manufacturer);

        if (passportRepository.existsByModelId(modelId)) {
            throw new ModelHasPassportsException();
        }

        datasheetUploadRepository.deleteByModelId(modelId);
        productModelRepository.delete(existingProductModel);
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
