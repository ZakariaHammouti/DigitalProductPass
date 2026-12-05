package org.dpp.backend.productmodel;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/models")
public class ProductModelController {

    private final ProductModelService productModelService;

    public ProductModelController(ProductModelService productModelService) {
        this.productModelService = productModelService;
    }

    @PostMapping()
    @ResponseStatus(HttpStatus.CREATED)
    public void createProductModel(@Valid
                                   @RequestBody
                                   CreateProductModelRequestDto dto,
                                   Authentication authentication
    ) {

        productModelService.createProductModel(dto, authentication.getName());
    }

    @GetMapping()
    public List<ProductModel> getOwnProductModels(Authentication authentication) {
        return productModelService.getOwnProductModels(authentication.getName());
    }

    @GetMapping("/{modelId}")
    public ProductModel getOwnProductModel(@PathVariable String modelId, Authentication authentication) {
        return productModelService.getOwnProductModel(modelId, authentication.getName());
    }

    @PutMapping("/{modelId}")
    public void updateProductModel(@PathVariable String modelId,
                                   @Valid
                                   @RequestBody
                                   UpdateProductModelRequestDto dto,
                                   Authentication authentication) {
        productModelService.updateProductModel(modelId, dto, authentication.getName());
    }
}


