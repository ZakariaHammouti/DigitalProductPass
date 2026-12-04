package org.dpp.backend.service;

import org.dpp.backend.exceptions.InvalidFieldValuesException;
import org.dpp.backend.model.CreateProductModelRequestDto;
import org.dpp.backend.model.ProductModel;
import org.dpp.backend.repository.ProductModelRepository;
import org.dpp.backend.repository.UserRepository;
import org.dpp.backend.template.TemplateService;
import org.dpp.backend.template.ValidationService;
import org.dpp.backend.user.AccountStatus;
import org.dpp.backend.user.AppUser;
import org.dpp.backend.user.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

public class ProductModelServiceTest {

    private final ProductModelRepository productModelRepository = mock(ProductModelRepository.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final ProductModelService productModelService = new ProductModelService(
            productModelRepository, userRepository, new ValidationService(), new TemplateService());

    @BeforeEach
    void manufacturerExists() {
        AppUser maker = AppUser.builder()
                .id("u1")
                .username("maker")
                .role(Role.MANUFACTURER)
                .accountStatus(AccountStatus.ACTIVE)
                .build();
        when(userRepository.findByUsername("maker")).thenReturn(Optional.of(maker));
    }

    @Test
    void createModel_savesModelWithManufacturerId() {
        CreateProductModelRequestDto dto = new CreateProductModelRequestDto(
                "PowerCell X1", "BATTERY", Map.of("capacityKWh", "75"));

        productModelService.createProductModel(dto, "maker");

        ArgumentCaptor<ProductModel> captor = ArgumentCaptor.forClass(ProductModel.class);
        verify(productModelRepository).save(captor.capture());
        ProductModel saved = captor.getValue();

        assertThat(saved.manufacturerId()).isEqualTo("u1");
        assertThat(saved.name()).isEqualTo("PowerCell X1");
        assertThat(saved.productType()).isEqualTo("BATTERY");
        assertThat(saved.data()).isEqualTo(Map.of("capacityKWh", "75"));
        assertThat(saved.id()).isNotNull();
        assertThat(saved.createdAt()).isNotNull();
    }

    @Test
    void createModel_savesModel_whenDataIsEmpty() {
        CreateProductModelRequestDto dto = new CreateProductModelRequestDto(
                "PowerCell X1", "BATTERY", Map.of());

        productModelService.createProductModel(dto, "maker");

        verify(productModelRepository).save(any(ProductModel.class));
    }

    @Test
    void createModel_savesModel_whenDataIsNull() {
        CreateProductModelRequestDto dto = new CreateProductModelRequestDto(
                "PowerCell X1", "BATTERY", null);

        productModelService.createProductModel(dto, "maker");

        ArgumentCaptor<ProductModel> captor = ArgumentCaptor.forClass(ProductModel.class);
        verify(productModelRepository).save(captor.capture());
        assertThat(captor.getValue().data()).isEmpty();
    }

    @Test
    void createModel_throws_whenFieldValueHasWrongType() {
        CreateProductModelRequestDto dto = new CreateProductModelRequestDto(
                "PowerCell X1", "BATTERY", Map.of("capacityKWh", "abc"));

        assertThatThrownBy(() -> productModelService.createProductModel(dto, "maker"))
                .isInstanceOf(InvalidFieldValuesException.class);

        verify(productModelRepository, never()).save(any());
    }
}