package org.dpp.backend.productmodel;

import jakarta.validation.Valid;
import org.dpp.backend.aisuggestions.AiExtractionService;
import org.dpp.backend.aisuggestions.DatasheetSuggestionsDto;
import org.dpp.backend.exceptions.InvalidImageException;
import org.dpp.backend.exceptions.InvalidPdfException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/models")
public class ProductModelController {

    private final ProductModelService productModelService;
    private final AiExtractionService aiExtractionService;

    public ProductModelController(ProductModelService productModelService,
                                  AiExtractionService aiExtractionService) {
        this.productModelService = productModelService;
        this.aiExtractionService = aiExtractionService;
    }

    @PostMapping()
    @ResponseStatus(HttpStatus.CREATED)
    public ProductModel createProductModel(@Valid
                                           @RequestBody
                                           CreateProductModelRequestDto dto,
                                           Authentication authentication
    ) {
        return productModelService.createProductModel(dto, authentication.getName());
    }

    @GetMapping()
    public List<ProductModelOverviewDto> getOwnProductModels(Authentication authentication) {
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

    @DeleteMapping("/{modelId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProductModel(@PathVariable
                                   String modelId,
                                   Authentication authentication) {
        productModelService.deleteProductModel(modelId, authentication.getName());
    }

    @PostMapping(value = "/datasheet",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public DatasheetSuggestionsDto extract(@RequestParam("file") MultipartFile file,
                                           @RequestParam String modelName,
                                           @RequestParam String productType,
                                           Authentication authentication
    ) {
        try {
            return aiExtractionService.extract(
                    file.getBytes(),
                    file.getOriginalFilename(),
                    modelName,
                    productType,
                    authentication.getName());
        } catch (IOException e) {
            throw new InvalidPdfException();
        }
    }

    @PostMapping(value = "/{modelId}/image",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void saveImage(@PathVariable String modelId,
                          @RequestParam("file") MultipartFile file,
                          Authentication authentication) {
        try {
            productModelService.saveImage(modelId, file.getBytes(), authentication.getName());
        } catch (IOException e) {
            throw new InvalidImageException();
        }
    }

    @GetMapping("/{modelId}/image")
    public ResponseEntity<byte[]> getOwnImage(@PathVariable String modelId,
                                              Authentication authentication) {
        ModelImage image = productModelService.getOwnImage(modelId, authentication.getName());

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(image.contentType()))
                .body(image.content().getData());
    }
}
