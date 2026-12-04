package org.dpp.backend.model;

import jakarta.validation.Valid;
import org.dpp.backend.service.ProductModelService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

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
}
