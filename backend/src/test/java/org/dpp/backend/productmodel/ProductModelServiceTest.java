package org.dpp.backend.productmodel;

import org.bson.types.Binary;
import org.dpp.backend.aisuggestions.DatasheetUpload;
import org.dpp.backend.aisuggestions.DatasheetUploadRepository;
import org.dpp.backend.exceptions.*;
import org.dpp.backend.passport.PassportRepository;
import org.dpp.backend.template.TemplateService;
import org.dpp.backend.template.ValidationService;
import org.dpp.backend.user.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.util.Arrays;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

public class ProductModelServiceTest {

    private final ProductModelRepository productModelRepository = mock(ProductModelRepository.class);
    private final DatasheetUploadRepository datasheetUploadRepository = mock(DatasheetUploadRepository.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final ModelImageRepository modelImageRepository = mock(ModelImageRepository.class);
    private final ProductModelService productModelService = new ProductModelService(
            productModelRepository,
            new UserService(userRepository),
            new ValidationService(),
            new TemplateService(),
            datasheetUploadRepository,
            mock(PassportRepository.class),
            modelImageRepository);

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
                "PowerCell X1", "BATTERY", Map.of("capacityKWh", "75"), null);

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
                "PowerCell X1", "BATTERY", Map.of(), null);

        productModelService.createProductModel(dto, "maker");

        verify(productModelRepository).save(any(ProductModel.class));
    }

    @Test
    void createModel_savesModel_whenDataIsNull() {
        CreateProductModelRequestDto dto = new CreateProductModelRequestDto(
                "PowerCell X1", "BATTERY", null, null);

        productModelService.createProductModel(dto, "maker");

        ArgumentCaptor<ProductModel> captor = ArgumentCaptor.forClass(ProductModel.class);
        verify(productModelRepository).save(captor.capture());
        assertThat(captor.getValue().data()).isEmpty();
    }

    @Test
    void createModel_throws_whenFieldValueHasWrongType() {
        CreateProductModelRequestDto dto = new CreateProductModelRequestDto(
                "PowerCell X1", "BATTERY", Map.of("capacityKWh", "abc"), null);

        assertThatThrownBy(() -> productModelService.createProductModel(dto, "maker"))
                .isInstanceOf(InvalidFieldValuesException.class);

        verify(productModelRepository, never()).save(any());
    }

    @Test
    void getOwnModel_returnsModel_whenItBelongsToManufacturer() {
        ProductModel ownModel = ProductModel.builder().id("m1").manufacturerId("u1").name("PowerCell X1").build();
        when(productModelRepository.findByIdAndManufacturerId("m1", "u1")).thenReturn(Optional.of(ownModel));

        ProductModel result = productModelService.getOwnProductModel("m1", "maker");

        assertThat(result).isEqualTo(ownModel);
    }

    @Test
    void getOwnModel_throws_whenModelNotFoundOrForeign() {
        when(productModelRepository.findByIdAndManufacturerId("m2", "u1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productModelService.getOwnProductModel("m2", "maker"))
                .isInstanceOf(ProductModelNotFoundException.class);
    }

    private ProductModel existingModel() {
        return ProductModel.builder()
                .id("m1")
                .manufacturerId("u1")
                .name("PowerCell X1")
                .productType("BATTERY")
                .data(Map.of("capacityKWh", "75"))
                .createdAt(Instant.parse("2026-12-01T10:00:00Z"))
                .updatedAt(Instant.parse("2026-12-01T10:00:00Z"))
                .build();
    }

    @Test
    void updateModel_changesNameAndData_andKeepsOwnerAndCreatedAt() {
        when(productModelRepository.findByIdAndManufacturerId("m1", "u1")).thenReturn(Optional.of(existingModel()));
        UpdateProductModelRequestDto dto = new UpdateProductModelRequestDto(
                "PowerCell X2", Map.of("capacityKWh", "80"));

        productModelService.updateProductModel("m1", dto, "maker");

        ArgumentCaptor<ProductModel> captor = ArgumentCaptor.forClass(ProductModel.class);
        verify(productModelRepository).save(captor.capture());
        ProductModel saved = captor.getValue();

        assertThat(saved.id()).isEqualTo("m1");
        assertThat(saved.name()).isEqualTo("PowerCell X2");
        assertThat(saved.data()).isEqualTo(Map.of("capacityKWh", "80"));
        assertThat(saved.manufacturerId()).isEqualTo("u1");
        assertThat(saved.productType()).isEqualTo("BATTERY");
        assertThat(saved.createdAt()).isEqualTo(Instant.parse("2026-12-01T10:00:00Z"));
        assertThat(saved.updatedAt()).isAfter(saved.createdAt());
    }

    @Test
    void updateModel_throws_whenModelNotFoundOrForeign() {
        when(productModelRepository.findByIdAndManufacturerId("m2", "u1")).thenReturn(Optional.empty());
        UpdateProductModelRequestDto dto = new UpdateProductModelRequestDto("PowerCell X2", Map.of());

        assertThatThrownBy(() -> productModelService.updateProductModel("m2", dto, "maker"))
                .isInstanceOf(ProductModelNotFoundException.class);

        verify(productModelRepository, never()).save(any());
    }

    @Test
    void updateModel_throws_whenFieldValueHasWrongType() {
        when(productModelRepository.findByIdAndManufacturerId("m1", "u1")).thenReturn(Optional.of(existingModel()));
        UpdateProductModelRequestDto dto = new UpdateProductModelRequestDto(
                "PowerCell X2", Map.of("capacityKWh", "abc"));

        assertThatThrownBy(() -> productModelService.updateProductModel("m1", dto, "maker"))
                .isInstanceOf(InvalidFieldValuesException.class);

        verify(productModelRepository, never()).save(any());
    }

    @Test
    void createModel_savesModelUnlocked() {
        CreateProductModelRequestDto dto = new CreateProductModelRequestDto(
                "PowerCell X1", "BATTERY", Map.of("capacityKWh", "75"), null);

        productModelService.createProductModel(dto, "maker");

        ArgumentCaptor<ProductModel> captor = ArgumentCaptor.forClass(ProductModel.class);
        verify(productModelRepository).save(captor.capture());
        assertThat(captor.getValue().locked()).isFalse();
    }

    @Test
    void updateModel_throws_whenModelIsLocked() {
        ProductModel lockedModel = existingModel().toBuilder().locked(true).build();
        when(productModelRepository.findByIdAndManufacturerId("m1", "u1")).thenReturn(Optional.of(lockedModel));
        UpdateProductModelRequestDto dto = new UpdateProductModelRequestDto(
                "PowerCell X2", Map.of("capacityKWh", "80"));

        assertThatThrownBy(() -> productModelService.updateProductModel("m1", dto, "maker"))
                .isInstanceOf(ModelLockedException.class);

        verify(productModelRepository, never()).save(any());
    }

    @Test
    void lockModel_savesModelAsLocked_andKeepsData() {
        when(productModelRepository.findByIdAndManufacturerId("m1", "u1")).thenReturn(Optional.of(existingModel()));
        AppUser maker = AppUser.builder().id("u1").username("maker").build();

        productModelService.lockModel("m1", maker);

        ArgumentCaptor<ProductModel> captor = ArgumentCaptor.forClass(ProductModel.class);
        verify(productModelRepository).save(captor.capture());
        ProductModel saved = captor.getValue();

        assertThat(saved.locked()).isTrue();
        assertThat(saved.id()).isEqualTo("m1");
        assertThat(saved.data()).isEqualTo(Map.of("capacityKWh", "75"));
    }

    @Test
    void lockModel_throws_whenModelNotFoundOrForeign() {
        when(productModelRepository.findByIdAndManufacturerId("m2", "u1")).thenReturn(Optional.empty());
        AppUser maker = AppUser.builder().id("u1").username("maker").build();

        assertThatThrownBy(() -> productModelService.lockModel("m2", maker))
                .isInstanceOf(ProductModelNotFoundException.class);

        verify(productModelRepository, never()).save(any());
    }

    @Test
    void createModel_throws_whenNameExistsForManufacturer() {
        when(productModelRepository.existsByManufacturerIdAndName("u1", "PowerCell X1")).thenReturn(true);
        CreateProductModelRequestDto dto = new CreateProductModelRequestDto(
                "PowerCell X1", "BATTERY", Map.of(), null);

        assertThatThrownBy(() -> productModelService.createProductModel(dto, "maker"))
                .isInstanceOf(ModelNameAlreadyExistsException.class);

        verify(productModelRepository, never()).save(any());
    }

    @Test
    void createModel_savesModel_whenNameOnlyExistsForOtherManufacturer() {
        when(productModelRepository.existsByManufacturerIdAndName("u1", "PowerCell X1")).thenReturn(false);
        CreateProductModelRequestDto dto = new CreateProductModelRequestDto(
                "PowerCell X1", "BATTERY", Map.of(), null);

        productModelService.createProductModel(dto, "maker");

        verify(productModelRepository).existsByManufacturerIdAndName("u1", "PowerCell X1");
        verify(productModelRepository).save(any(ProductModel.class));
    }

    @Test
    void updateModel_throws_whenNewNameExistsForManufacturer() {
        when(productModelRepository.findByIdAndManufacturerId("m1", "u1")).thenReturn(Optional.of(existingModel()));
        when(productModelRepository.existsByManufacturerIdAndName("u1", "PowerCell X2")).thenReturn(true);
        UpdateProductModelRequestDto dto = new UpdateProductModelRequestDto(
                "PowerCell X2", Map.of("capacityKWh", "75"));

        assertThatThrownBy(() -> productModelService.updateProductModel("m1", dto, "maker"))
                .isInstanceOf(ModelNameAlreadyExistsException.class);

        verify(productModelRepository, never()).save(any());
    }

    @Test
    void updateModel_savesModel_whenNameIsUnchanged() {
        when(productModelRepository.findByIdAndManufacturerId("m1", "u1")).thenReturn(Optional.of(existingModel()));
        UpdateProductModelRequestDto dto = new UpdateProductModelRequestDto(
                "PowerCell X1", Map.of("capacityKWh", "80"));

        productModelService.updateProductModel("m1", dto, "maker");

        verify(productModelRepository, never()).existsByManufacturerIdAndName(any(), any());
        verify(productModelRepository).save(any(ProductModel.class));
    }

    @Test
    void createModel_linksUploadToModel_whenUploadIdIsValid() {
        DatasheetUpload upload = DatasheetUpload.builder()
                .id("up1")
                .manufacturerId("u1")
                .fileName("datenblatt.pdf")
                .build();
        when(datasheetUploadRepository.findByIdAndManufacturerIdAndModelIdIsNull("up1", "u1"))
                .thenReturn(Optional.of(upload));
        CreateProductModelRequestDto dto = new CreateProductModelRequestDto(
                "PowerCell X1", "BATTERY", Map.of("capacityKWh", "75"), "up1");

        productModelService.createProductModel(dto, "maker");

        ArgumentCaptor<ProductModel> modelCaptor = ArgumentCaptor.forClass(ProductModel.class);
        verify(productModelRepository).save(modelCaptor.capture());
        ArgumentCaptor<DatasheetUpload> uploadCaptor = ArgumentCaptor.forClass(DatasheetUpload.class);
        verify(datasheetUploadRepository).save(uploadCaptor.capture());

        DatasheetUpload linked = uploadCaptor.getValue();
        assertThat(linked.modelId()).isEqualTo(modelCaptor.getValue().id());
        assertThat(linked.id()).isEqualTo("up1");
        assertThat(linked.fileName()).isEqualTo("datenblatt.pdf");
    }

    @Test
    void createModel_doesNotTouchUploads_whenUploadIdIsNull() {
        CreateProductModelRequestDto dto = new CreateProductModelRequestDto(
                "PowerCell X1", "BATTERY", Map.of("capacityKWh", "75"), null);

        productModelService.createProductModel(dto, "maker");

        verify(productModelRepository).save(any(ProductModel.class));
        verifyNoInteractions(datasheetUploadRepository);
    }

    @Test
    void createModel_throws_whenUploadIsForeignOrUnknown() {
        when(datasheetUploadRepository.findByIdAndManufacturerIdAndModelIdIsNull("foreign", "u1"))
                .thenReturn(Optional.empty());
        CreateProductModelRequestDto dto = new CreateProductModelRequestDto(
                "PowerCell X1", "BATTERY", Map.of("capacityKWh", "75"), "foreign");

        assertThatThrownBy(() -> productModelService.createProductModel(dto, "maker"))
                .isInstanceOf(DatasheetUploadNotFoundException.class);

        verify(productModelRepository, never()).save(any());
        verify(datasheetUploadRepository, never()).save(any());
    }

    @Test
    void createModel_throws_whenUploadIsAlreadyLinked() {
        // schon verknüpfte Uploads findet die Abfrage ...AndModelIdIsNull nicht
        when(datasheetUploadRepository.findByIdAndManufacturerIdAndModelIdIsNull("linked", "u1"))
                .thenReturn(Optional.empty());
        CreateProductModelRequestDto dto = new CreateProductModelRequestDto(
                "PowerCell X2", "BATTERY", Map.of("capacityKWh", "75"), "linked");

        assertThatThrownBy(() -> productModelService.createProductModel(dto, "maker"))
                .isInstanceOf(DatasheetUploadNotFoundException.class);

        verify(productModelRepository, never()).save(any());
        verify(datasheetUploadRepository, never()).save(any());
    }

    private static final byte[] JPG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 1};
    private static final byte[] PNG = {(byte) 0x89, 0x50, 0x4E, 0x47, 1};

    private void modelExists(boolean locked) {
        when(productModelRepository.findByIdAndManufacturerId("m1", "u1"))
                .thenReturn(Optional.of(existingModel().toBuilder().locked(locked).build()));
    }

    @Test
    void saveImage_savesJpg() {
        modelExists(false);

        productModelService.saveImage("m1", JPG, "maker");

        verify(modelImageRepository).save(new ModelImage("m1", new Binary(JPG), "image/jpeg"));
    }

    @Test
    void saveImage_savesPng() {
        modelExists(false);

        productModelService.saveImage("m1", PNG, "maker");

        verify(modelImageRepository).save(new ModelImage("m1", new Binary(PNG), "image/png"));
    }

    @Test
    void saveImage_throws_whenFileIsNoImage() {
        modelExists(false);

        assertThatThrownBy(() -> productModelService.saveImage("m1", "kein Bild".getBytes(), "maker"))
                .isInstanceOf(InvalidImageException.class);

        verify(modelImageRepository, never()).save(any());
    }

    @Test
    void saveImage_throws_whenFileIsEmpty() {
        modelExists(false);

        assertThatThrownBy(() -> productModelService.saveImage("m1", new byte[0], "maker"))
                .isInstanceOf(InvalidImageException.class);
    }

    @Test
    void saveImage_throws_whenFileIsTooLarge() {
        modelExists(false);
        byte[] tooLarge = Arrays.copyOf(JPG, 2 * 1024 * 1024 + 1);

        assertThatThrownBy(() -> productModelService.saveImage("m1", tooLarge, "maker"))
                .isInstanceOf(InvalidImageException.class);

        verify(modelImageRepository, never()).save(any());
    }

    @Test
    void saveImage_throws_whenModelIsForeign() {
        when(productModelRepository.findByIdAndManufacturerId("m1", "u1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productModelService.saveImage("m1", JPG, "maker"))
                .isInstanceOf(ProductModelNotFoundException.class);

        verify(modelImageRepository, never()).save(any());
    }

    @Test
    void saveImage_savesImage_whenModelIsLockedWithoutImage() {
        modelExists(true);
        when(modelImageRepository.existsById("m1")).thenReturn(false);

        productModelService.saveImage("m1", JPG, "maker");

        verify(modelImageRepository).save(any(ModelImage.class));
    }

    @Test
    void saveImage_throws_whenModelIsLockedWithImage() {
        modelExists(true);
        when(modelImageRepository.existsById("m1")).thenReturn(true);

        assertThatThrownBy(() -> productModelService.saveImage("m1", JPG, "maker"))
                .isInstanceOf(ModelLockedException.class);

        verify(modelImageRepository, never()).save(any());
    }

    @Test
    void getOwnImage_throws_whenModelIsForeign() {
        when(productModelRepository.findByIdAndManufacturerId("m1", "u1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productModelService.getOwnImage("m1", "maker"))
                .isInstanceOf(ProductModelNotFoundException.class);

        verify(modelImageRepository, never()).findById(any());
    }

    @Test
    void getOwnImage_throws_whenModelHasNoImage() {
        modelExists(false);
        when(modelImageRepository.findById("m1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productModelService.getOwnImage("m1", "maker"))
                .isInstanceOf(ImageNotFoundException.class);
    }
}
