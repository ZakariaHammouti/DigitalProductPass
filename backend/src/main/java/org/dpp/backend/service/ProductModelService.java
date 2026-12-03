package org.dpp.backend.service;

import org.dpp.backend.exceptions.UserNotFoundException;
import org.dpp.backend.model.CreateProductModelRequestDto;
import org.dpp.backend.model.ProductModel;
import org.dpp.backend.repository.ProductModelRepository;
import org.dpp.backend.repository.UserRepository;
import org.dpp.backend.user.AppUser;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class ProductModelService {

    private final ProductModelRepository productModelRepository;
    private final UserRepository userRepository;

    public ProductModelService(ProductModelRepository productModelRepository,
                               UserRepository userRepository) {
        this.productModelRepository = productModelRepository;
        this.userRepository = userRepository;
    }

    public void createProductModel(CreateProductModelRequestDto requestDto, String username) {

        AppUser manufacturer = userRepository.findByUsername(username)
                .orElseThrow(UserNotFoundException::new);

        Instant now = Instant.now();

        ProductModel productModel = ProductModel.builder()
                .id(UUID.randomUUID().toString())
                .manufacturerId(manufacturer.id())
                .name(requestDto.name())
                .productType(requestDto.productType())
                .data(requestDto.data())
                .createdAt(now)
                .updatedAt(now)
                .build();

        productModelRepository.save(productModel);
    }
}
