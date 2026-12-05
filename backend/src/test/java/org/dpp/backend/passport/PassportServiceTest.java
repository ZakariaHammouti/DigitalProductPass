package org.dpp.backend.passport;

import org.dpp.backend.exceptions.ProductModelNotFoundException;
import org.dpp.backend.exceptions.SerialNumberAlreadyExistsException;
import org.dpp.backend.productmodel.ProductModel;
import org.dpp.backend.productmodel.ProductModelRepository;
import org.dpp.backend.productmodel.ProductModelService;
import org.dpp.backend.template.TemplateService;
import org.dpp.backend.template.ValidationService;
import org.dpp.backend.user.AccountStatus;
import org.dpp.backend.user.AppUser;
import org.dpp.backend.user.Role;
import org.dpp.backend.user.UserRepository;
import org.dpp.backend.user.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class PassportServiceTest {

    private final PassportRepository passportRepository = mock(PassportRepository.class);
    private final ProductModelRepository productModelRepository = mock(ProductModelRepository.class);
    private final UserRepository userRepository = mock(UserRepository.class);

    private final UserService userService = new UserService(userRepository);
    private final ProductModelService productModelService = new ProductModelService(
            productModelRepository, userService, new ValidationService(), new TemplateService());
    private final PassportService passportService = new PassportService(
            passportRepository, productModelService, userService);

    @BeforeEach
    void manufacturerAndModelExist() {
        AppUser maker = AppUser.builder()
                .id("u1")
                .username("maker")
                .company("PowerCell GmbH")
                .role(Role.MANUFACTURER)
                .accountStatus(AccountStatus.ACTIVE)
                .build();
        when(userRepository.findByUsername("maker")).thenReturn(Optional.of(maker));

        ProductModel ownModel = ProductModel.builder()
                .id("m1")
                .manufacturerId("u1")
                .name("PowerCell X1")
                .productType("BATTERY")
                .data(Map.of("chemistry", "LFP", "capacityKWh", "75"))
                .build();
        when(productModelRepository.findByIdAndManufacturerId("m1", "u1")).thenReturn(Optional.of(ownModel));
    }

    @Test
    void createPassport_savesOriginalDraftWithProducedHistory() {
        CreatePassportRequestDto dto = new CreatePassportRequestDto("m1", "PCX1-0001");

        passportService.createPassport(dto, "maker");

        ArgumentCaptor<Passport> captor = ArgumentCaptor.forClass(Passport.class);
        verify(passportRepository).save(captor.capture());
        Passport saved = captor.getValue();

        assertThat(saved.id()).isNotNull();
        assertThat(saved.modelId()).isEqualTo("m1");
        assertThat(saved.manufacturerId()).isEqualTo("u1");
        assertThat(saved.serialNumber()).isEqualTo("PCX1-0001");
        assertThat(saved.status()).isEqualTo(PassportStatus.ORIGINAL);
        assertThat(saved.published()).isFalse();
        assertThat(saved.createdAt()).isNotNull();
        assertThat(saved.updatedAt()).isNotNull();

        assertThat(saved.history()).hasSize(1);
        HistoryEvent event = saved.history().getFirst();
        assertThat(event.type()).isEqualTo(HistoryEventType.PRODUCED);
        assertThat(event.actor()).isEqualTo("PowerCell GmbH");
        assertThat(event.timestamp()).isNotNull();
    }

    @Test
    void createPassport_doesNotCopyModelData() {
        CreatePassportRequestDto dto = new CreatePassportRequestDto("m1", "PCX1-0001");

        passportService.createPassport(dto, "maker");

        ArgumentCaptor<Passport> captor = ArgumentCaptor.forClass(Passport.class);
        verify(passportRepository).save(captor.capture());
        assertThat(captor.getValue().data()).isEmpty();
    }

    @Test
    void createPassport_throws_whenModelBelongsToOtherManufacturer() {
        when(productModelRepository.findByIdAndManufacturerId("m2", "u1")).thenReturn(Optional.empty());
        CreatePassportRequestDto dto = new CreatePassportRequestDto("m2", "PCX1-0001");

        assertThatThrownBy(() -> passportService.createPassport(dto, "maker"))
                .isInstanceOf(ProductModelNotFoundException.class);

        verify(passportRepository, never()).save(any());
    }

    @Test
    void createPassport_throws_whenSerialNumberExistsForModel() {
        when(passportRepository.existsByModelIdAndSerialNumber("m1", "PCX1-0001")).thenReturn(true);
        CreatePassportRequestDto dto = new CreatePassportRequestDto("m1", "PCX1-0001");

        assertThatThrownBy(() -> passportService.createPassport(dto, "maker"))
                .isInstanceOf(SerialNumberAlreadyExistsException.class);

        verify(passportRepository, never()).save(any());
    }
}