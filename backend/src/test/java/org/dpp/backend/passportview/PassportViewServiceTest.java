package org.dpp.backend.passportview;

import org.dpp.backend.exceptions.ImageNotFoundException;
import org.dpp.backend.exceptions.PassportNotFoundException;
import org.dpp.backend.passport.HistoryEvent;
import org.dpp.backend.passport.HistoryEventType;
import org.dpp.backend.passport.Passport;
import org.dpp.backend.passport.PassportRepository;
import org.dpp.backend.productmodel.ModelImageRepository;
import org.dpp.backend.productmodel.ProductModel;
import org.dpp.backend.productmodel.ProductModelRepository;
import org.dpp.backend.template.TemplateService;
import org.dpp.backend.template.Visibility;
import org.dpp.backend.user.AppUser;
import org.dpp.backend.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PassportViewServiceTest {

    private final PassportRepository passportRepository = mock(PassportRepository.class);
    private final ProductModelRepository productModelRepository = mock(ProductModelRepository.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final ModelImageRepository modelImageRepository = mock(ModelImageRepository.class);
    private final PassportViewService passportViewService = new PassportViewService(
            productModelRepository, passportRepository, new TemplateService(), userRepository,
            modelImageRepository);

    private Passport publishedPassport;

    @BeforeEach
    void publishedPassportExists() {
        ProductModel model = ProductModel.builder()
                .id("m1")
                .manufacturerId("u1")
                .name("PowerCell X1")
                .productType("BATTERY")
                .data(Map.of(
                        "chemistry", "LFP",
                        "disassemblyInstructions", "Schrauben lösen"))
                .build();
        when(productModelRepository.findById("m1")).thenReturn(Optional.of(model));

        publishedPassport = Passport.builder()
                .id("p1")
                .modelId("m1")
                .manufacturerId("u1")
                .serialNumber("SN-001")
                .published(true)
                .data(Map.of(
                        "manufacturingDate", "2026-01-15",
                        "testReports", "Bericht 42"))
                .history(List.of(new HistoryEvent(HistoryEventType.PUBLISHED, Instant.now(), "maker")))
                .build();
        when(passportRepository.findById("p1")).thenReturn(Optional.of(publishedPassport));
    }

    @Test
    void getPassportView_public_showsOnlyPublicFields() {
        PassportViewDto view = passportViewService.getPassportView("p1", Visibility.PUBLIC);

        assertThat(view.fields()).extracting(ViewField::name)
                .contains("chemistry", "manufacturingDate")
                .doesNotContain("disassemblyInstructions", "testReports");
    }

    @Test
    void getPassportView_public_hidesActor() {
        PassportViewDto view = passportViewService.getPassportView("p1", Visibility.PUBLIC);

        assertThat(view.history()).extracting(HistoryEvent::actor).containsOnlyNulls();
    }

    @Test
    void getPassportView_recycler_showsRecyclerFieldsButNoTestReports() {
        PassportViewDto view = passportViewService.getPassportView("p1", Visibility.RECYCLER);

        assertThat(view.fields()).extracting(ViewField::name)
                .contains("chemistry", "disassemblyInstructions")
                .doesNotContain("testReports");
        assertThat(view.history()).extracting(HistoryEvent::actor).containsExactly("maker");
    }

    @Test
    void getPassportView_authority_showsTestReports() {
        PassportViewDto view = passportViewService.getPassportView("p1", Visibility.AUTHORITY);

        assertThat(view.fields()).extracting(ViewField::name).contains("testReports");
    }

    @Test
    void getPassportView_returnsValueAndLabelFromTemplate() {
        PassportViewDto view = passportViewService.getPassportView("p1", Visibility.PUBLIC);

        ViewField chemistry = view.fields().stream()
                .filter(field -> field.name().equals("chemistry"))
                .findFirst().orElseThrow();
        assertThat(chemistry.value()).isEqualTo("LFP");
        assertThat(chemistry.label()).isNotBlank();
    }

    @Test
    void getPassportView_throwsNotFound_whenNotPublished() {
        when(passportRepository.findById("p1"))
                .thenReturn(Optional.of(publishedPassport.toBuilder().published(false).build()));

        assertThatThrownBy(() -> passportViewService.getPassportView("p1", Visibility.AUTHORITY))
                .isInstanceOf(PassportNotFoundException.class);
    }

    @Test
    void getPassportView_throwsNotFound_whenPassportDoesNotExist() {
        when(passportRepository.findById("unknown")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> passportViewService.getPassportView("unknown", Visibility.PUBLIC))
                .isInstanceOf(PassportNotFoundException.class);
    }

    @Test
    void getPassportView_showsManufacturerCompany() {
        when(userRepository.findById("u1"))
                .thenReturn(Optional.of(AppUser.builder().id("u1").company("Varta AG").build()));

        PassportViewDto view = passportViewService.getPassportView("p1", Visibility.PUBLIC);

        assertThat(view.manufacturerCompany()).isEqualTo("Varta AG");
    }

    @Test
    void getPassportView_manufacturerCompanyIsNull_whenManufacturerDeleted() {
        when(userRepository.findById("u1")).thenReturn(Optional.empty());

        PassportViewDto view = passportViewService.getPassportView("p1", Visibility.PUBLIC);

        assertThat(view.manufacturerCompany()).isNull();
    }

    @Test
    void getPassportView_showsPredecessorUsageAndSuccessor() {
        when(passportRepository.findById("p1")).thenReturn(Optional.of(
                publishedPassport.toBuilder().predecessorId("p0").newUsage("Hausspeicher").build()));
        when(passportRepository.findByPredecessorId("p1"))
                .thenReturn(Optional.of(Passport.builder().id("p2").build()));

        PassportViewDto view = passportViewService.getPassportView("p1", Visibility.PUBLIC);

        assertThat(view.predecessorId()).isEqualTo("p0");
        assertThat(view.newUsage()).isEqualTo("Hausspeicher");
        assertThat(view.successorId()).isEqualTo("p2");
    }

    @Test
    void getPassportView_hasNoSuccessor_whenNoneExists() {
        PassportViewDto view = passportViewService.getPassportView("p1", Visibility.PUBLIC);

        assertThat(view.successorId()).isNull();
    }

    @Test
    void getPassportView_showsProductType() {
        PassportViewDto view = passportViewService.getPassportView("p1", Visibility.PUBLIC);

        assertThat(view.productType()).isEqualTo("BATTERY");
    }

    @Test
    void getPassportView_hasImage_whenModelHasImage() {
        when(modelImageRepository.existsById("m1")).thenReturn(true);

        assertThat(passportViewService.getPassportView("p1", Visibility.PUBLIC).hasImage()).isTrue();
    }

    @Test
    void getPassportView_hasNoImage_whenModelHasNone() {
        assertThat(passportViewService.getPassportView("p1", Visibility.PUBLIC).hasImage()).isFalse();
    }

    @Test
    void getImage_throwsNotFound_whenNotPublished() {
        when(passportRepository.findById("p1"))
                .thenReturn(Optional.of(publishedPassport.toBuilder().published(false).build()));

        assertThatThrownBy(() -> passportViewService.getImage("p1"))
                .isInstanceOf(PassportNotFoundException.class);
    }

    @Test
    void getImage_throwsNotFound_whenModelHasNoImage() {
        when(modelImageRepository.findById("m1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> passportViewService.getImage("p1"))
                .isInstanceOf(ImageNotFoundException.class);
    }
}
