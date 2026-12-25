package org.dpp.backend.passport;

import com.google.zxing.BinaryBitmap;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.qrcode.QRCodeReader;
import org.dpp.backend.aisuggestions.DatasheetUploadRepository;
import org.dpp.backend.exceptions.*;
import org.dpp.backend.productmodel.ModelImageRepository;
import org.dpp.backend.productmodel.ProductModel;
import org.dpp.backend.productmodel.ProductModelRepository;
import org.dpp.backend.productmodel.ProductModelService;
import org.dpp.backend.template.TemplateService;
import org.dpp.backend.template.ValidationService;
import org.dpp.backend.user.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class PassportServiceTest {

    private final PassportRepository passportRepository = mock(PassportRepository.class);
    private final ProductModelRepository productModelRepository = mock(ProductModelRepository.class);
    private final DatasheetUploadRepository datasheetUploadRepository = mock(DatasheetUploadRepository.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final ModelImageRepository modelImageRepository = mock(ModelImageRepository.class);

    private final UserService userService = new UserService(userRepository);
    private final ProductModelService productModelService = new ProductModelService(
            productModelRepository, userService, new ValidationService(), new TemplateService(),
            datasheetUploadRepository, passportRepository, modelImageRepository);
    private final PassportService passportService = new PassportService(
            passportRepository, productModelService, userService,
            new TemplateService(), new ValidationService(), "http://localhost:5173",
            new CsvService());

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
        when(productModelRepository.findById("m1")).thenReturn(Optional.of(ownModel));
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

    private static final Instant CREATED = Instant.parse("2026-12-01T10:00:00Z");

    private Passport existingPassport() {
        return Passport.builder()
                .id("p1")
                .modelId("m1")
                .manufacturerId("u1")
                .serialNumber("PCX1-0001")
                .status(PassportStatus.ORIGINAL)
                .published(false)
                .data(Map.of("manufacturingPlace", "Berlin"))
                .history(List.of(new HistoryEvent(HistoryEventType.PRODUCED, CREATED, "PowerCell GmbH")))
                .createdAt(CREATED)
                .updatedAt(CREATED)
                .build();
    }

    @Test
    void updatePassport_savesDataAndUpdatedAt() {
        Passport existing = existingPassport();
        when(passportRepository.findByIdAndManufacturerId("p1", "u1")).thenReturn(Optional.of(existing));
        UpdatePassportRequestDto dto = new UpdatePassportRequestDto(
                Map.of("manufacturingDate", "2026-12-01", "manufacturingPlace", "Hamburg"));

        passportService.updatePassport("p1", dto, "maker");

        ArgumentCaptor<Passport> captor = ArgumentCaptor.forClass(Passport.class);
        verify(passportRepository).save(captor.capture());
        Passport saved = captor.getValue();

        assertThat(saved.data()).isEqualTo(dto.data());
        assertThat(saved.updatedAt()).isAfter(CREATED);
        assertThat(saved.id()).isEqualTo("p1");
        assertThat(saved.serialNumber()).isEqualTo("PCX1-0001");
        assertThat(saved.createdAt()).isEqualTo(CREATED);
        assertThat(saved.history()).isEqualTo(existing.history());
    }

    @Test
    void updatePassport_doesNotSave_whenDataIsNull() {
        Passport existing = existingPassport();
        when(passportRepository.findByIdAndManufacturerId("p1", "u1")).thenReturn(Optional.of(existing));

        passportService.updatePassport("p1", new UpdatePassportRequestDto(null), "maker");

        verify(passportRepository, never()).save(any());
    }

    @Test
    void updatePassport_throws_whenPassportBelongsToOtherManufacturer() {
        when(passportRepository.findByIdAndManufacturerId("p2", "u1")).thenReturn(Optional.empty());
        UpdatePassportRequestDto dto = new UpdatePassportRequestDto(Map.of("manufacturingPlace", "Hamburg"));

        assertThatThrownBy(() -> passportService.updatePassport("p2", dto, "maker"))
                .isInstanceOf(PassportNotFoundException.class);

        verify(passportRepository, never()).save(any());
    }

    @Test
    void updatePassport_throws_whenFieldIsModelField() {
        when(passportRepository.findByIdAndManufacturerId("p1", "u1")).thenReturn(Optional.of(existingPassport()));
        UpdatePassportRequestDto dto = new UpdatePassportRequestDto(Map.of("chemistry", "NMC"));

        assertThatThrownBy(() -> passportService.updatePassport("p1", dto, "maker"))
                .isInstanceOf(InvalidFieldValuesException.class)
                .satisfies(e -> assertThat(((InvalidFieldValuesException) e).getErrors())
                        .containsEntry("chemistry", List.of("Gehört nicht zum Pass")));

        verify(passportRepository, never()).save(any());
    }

    @Test
    void getOwnProductPassports_returnsOnlyOwn() {
        Passport own = existingPassport();
        when(passportRepository.findAllByManufacturerId("u1")).thenReturn(List.of(own));
        when(passportRepository.findByIdAndManufacturerId("p1", "u1")).thenReturn(Optional.of(own));

        List<PassportOverviewDto> result = passportService.getOwnProductPassports("maker");

        assertThat(result).extracting(PassportOverviewDto::id).containsExactly("p1");
        verify(passportRepository).findAllByManufacturerId("u1");
    }

    @Test
    void getOwnProductPassport_throws_whenPassportBelongsToOtherManufacturer() {
        when(passportRepository.findByIdAndManufacturerId("p2", "u1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> passportService.getOwnProductPassport("p2", "maker"))
                .isInstanceOf(PassportNotFoundException.class);
    }

    private ProductModel completeModel(Map<String, Object> data) {
        return ProductModel.builder()
                .id("m1")
                .manufacturerId("u1")
                .name("PowerCell X1")
                .productType("BATTERY")
                .data(data)
                .build();
    }

    private Map<String, Object> completeModelData() {
        return Map.of(
                "chemistry", "LFP",
                "capacityKWh", "75",
                "co2FootprintKgPerKWh", "60",
                "recycledContent", "20",
                "disassemblyInstructions", "Schrauben lösen",
                "safetyInstructions", "Nicht öffnen",
                "detailedComposition", "Lithium, Eisen, Phosphat");
    }

    private Passport passportWithData(Map<String, Object> data) {
        return existingPassport().toBuilder().data(data).build();
    }

    @Test
    void validatePassport_returnsNoErrors_whenModelAndPassportAreComplete() {
        when(productModelRepository.findByIdAndManufacturerId("m1", "u1"))
                .thenReturn(Optional.of(completeModel(completeModelData())));
        when(passportRepository.findByIdAndManufacturerId("p1", "u1")).thenReturn(Optional.of(
                passportWithData(Map.of("manufacturingDate", "2026-12-01", "testReports", "Prüfbericht 17"))));

        Map<String, List<String>> errors = passportService.validatePassport("p1", "maker");

        assertThat(errors).isEmpty();
        verify(passportRepository, never()).save(any());
    }

    @Test
    void validatePassport_returnsMissingModelAndPassportFields() {
        when(passportRepository.findByIdAndManufacturerId("p1", "u1")).thenReturn(Optional.of(
                passportWithData(Map.of("manufacturingPlace", "Berlin"))));

        Map<String, List<String>> errors = passportService.validatePassport("p1", "maker");

        assertThat(errors).containsOnlyKeys(
                "co2FootprintKgPerKWh", "recycledContent", "disassemblyInstructions",
                "safetyInstructions", "detailedComposition",
                "manufacturingDate", "testReports");
        assertThat(errors.get("safetyInstructions")).containsExactly("Pflichtfeld fehlt");
        assertThat(errors.get("testReports")).containsExactly("Pflichtfeld fehlt");
    }

    @Test
    void validatePassport_returnsTypeError_whenFilledValueHasWrongType() {
        Map<String, Object> modelData = new HashMap<>(completeModelData());
        modelData.put("capacityKWh", "abc");
        when(productModelRepository.findByIdAndManufacturerId("m1", "u1"))
                .thenReturn(Optional.of(completeModel(modelData)));
        when(passportRepository.findByIdAndManufacturerId("p1", "u1")).thenReturn(Optional.of(
                passportWithData(Map.of("manufacturingDate", "2026-12-01", "testReports", "Prüfbericht 17"))));

        Map<String, List<String>> errors = passportService.validatePassport("p1", "maker");

        assertThat(errors).containsOnlyKeys("capacityKWh");
        assertThat(errors.get("capacityKWh")).containsExactly("Muss eine Zahl sein");
    }

    @Test
    void validatePassport_throws_whenPassportBelongsToOtherManufacturer() {
        when(passportRepository.findByIdAndManufacturerId("p2", "u1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> passportService.validatePassport("p2", "maker"))
                .isInstanceOf(PassportNotFoundException.class);
    }

    @Test
    void validatePassport_returnsAllRequiredFields_whenModelAndPassportDataAreNull() {
        when(productModelRepository.findByIdAndManufacturerId("m1", "u1"))
                .thenReturn(Optional.of(completeModel(null)));
        when(passportRepository.findByIdAndManufacturerId("p1", "u1"))
                .thenReturn(Optional.of(passportWithData(null)));

        Map<String, List<String>> errors = passportService.validatePassport("p1", "maker");

        assertThat(errors).containsOnlyKeys(
                "chemistry", "capacityKWh", "co2FootprintKgPerKWh", "recycledContent",
                "disassemblyInstructions", "safetyInstructions", "detailedComposition",
                "manufacturingDate", "testReports");
    }

    @Test
    void createPassport_works_whenModelIsLocked() {
        ProductModel lockedModel = completeModel(completeModelData()).toBuilder().locked(true).build();
        when(productModelRepository.findByIdAndManufacturerId("m1", "u1")).thenReturn(Optional.of(lockedModel));
        CreatePassportRequestDto dto = new CreatePassportRequestDto("m1", "PCX1-0002");

        passportService.createPassport(dto, "maker");

        ArgumentCaptor<Passport> captor = ArgumentCaptor.forClass(Passport.class);
        verify(passportRepository).save(captor.capture());
        assertThat(captor.getValue().modelId()).isEqualTo("m1");
        assertThat(captor.getValue().published()).isFalse();
    }

    @Test
    void updatePassport_throws_whenPassportIsPublished() {
        Passport published = existingPassport().toBuilder().published(true).build();
        when(passportRepository.findByIdAndManufacturerId("p1", "u1")).thenReturn(Optional.of(published));
        UpdatePassportRequestDto dto = new UpdatePassportRequestDto(Map.of("manufacturingPlace", "Hamburg"));

        assertThatThrownBy(() -> passportService.updatePassport("p1", dto, "maker"))
                .isInstanceOf(PassportAlreadyPublishedException.class);

        verify(passportRepository, never()).save(any());
    }

    private Passport completePassport() {
        return passportWithData(Map.of("manufacturingDate", "2026-12-01", "testReports", "Prüfbericht 17"));
    }

    @Test
    void publishPassport_setsPublished_addsHistoryEvent_andLocksModel() {
        when(productModelRepository.findByIdAndManufacturerId("m1", "u1"))
                .thenReturn(Optional.of(completeModel(completeModelData())));
        when(passportRepository.findByIdAndManufacturerId("p1", "u1")).thenReturn(Optional.of(completePassport()));

        Passport result = passportService.publishPassport("p1", "maker");

        ArgumentCaptor<Passport> captor = ArgumentCaptor.forClass(Passport.class);
        verify(passportRepository).save(captor.capture());
        Passport saved = captor.getValue();

        assertThat(saved.published()).isTrue();
        assertThat(saved.updatedAt()).isAfter(CREATED);
        assertThat(saved.createdAt()).isEqualTo(CREATED);
        assertThat(saved.data()).isEqualTo(completePassport().data());
        assertThat(saved.history()).hasSize(2);
        assertThat(saved.history().get(0).type()).isEqualTo(HistoryEventType.PRODUCED);
        HistoryEvent publishedEvent = saved.history().get(1);
        assertThat(publishedEvent.type()).isEqualTo(HistoryEventType.PUBLISHED);
        assertThat(publishedEvent.actor()).isEqualTo("PowerCell GmbH");
        assertThat(publishedEvent.timestamp()).isNotNull();
        assertThat(result.published()).isTrue();

        ArgumentCaptor<ProductModel> modelCaptor = ArgumentCaptor.forClass(ProductModel.class);
        verify(productModelRepository).save(modelCaptor.capture());
        assertThat(modelCaptor.getValue().id()).isEqualTo("m1");
        assertThat(modelCaptor.getValue().locked()).isTrue();
    }

    @Test
    void publishPassport_throws_whenPassportIsIncomplete() {
        when(passportRepository.findByIdAndManufacturerId("p1", "u1")).thenReturn(Optional.of(existingPassport()));

        assertThatThrownBy(() -> passportService.publishPassport("p1", "maker"))
                .isInstanceOf(InvalidFieldValuesException.class)
                .satisfies(e -> assertThat(((InvalidFieldValuesException) e).getErrors())
                        .containsKeys("testReports", "safetyInstructions"));

        verify(passportRepository, never()).save(any());
        verify(productModelRepository, never()).save(any());
    }

    @Test
    void publishPassport_throws_whenPassportIsAlreadyPublished() {
        when(productModelRepository.findByIdAndManufacturerId("m1", "u1"))
                .thenReturn(Optional.of(completeModel(completeModelData())));
        Passport published = completePassport().toBuilder().published(true).build();
        when(passportRepository.findByIdAndManufacturerId("p1", "u1")).thenReturn(Optional.of(published));

        assertThatThrownBy(() -> passportService.publishPassport("p1", "maker"))
                .isInstanceOf(PassportAlreadyPublishedException.class);

        verify(passportRepository, never()).save(any());
        verify(productModelRepository, never()).save(any());
    }

    @Test
    void publishPassport_throws_whenPassportBelongsToOtherManufacturer() {
        when(passportRepository.findByIdAndManufacturerId("p2", "u1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> passportService.publishPassport("p2", "maker"))
                .isInstanceOf(PassportNotFoundException.class);

        verify(passportRepository, never()).save(any());
        verify(productModelRepository, never()).save(any());
    }

    @Test
    void getOwnProductPassports_returnsPublished_whenPassportIsPublished() {
        Passport published = completePassport().toBuilder().published(true).build();
        when(passportRepository.findAllByManufacturerId("u1")).thenReturn(List.of(published));

        List<PassportOverviewDto> result = passportService.getOwnProductPassports("maker");

        assertThat(result).extracting(PassportOverviewDto::state)
                .containsExactly(PassportState.PUBLISHED);
    }

    @Test
    void getOwnProductPassports_returnsDraft_whenModelAndPassportAreComplete() {
        when(productModelRepository.findByIdAndManufacturerId("m1", "u1"))
                .thenReturn(Optional.of(completeModel(completeModelData())));
        Passport complete = completePassport();
        when(passportRepository.findAllByManufacturerId("u1")).thenReturn(List.of(complete));
        when(passportRepository.findByIdAndManufacturerId("p1", "u1")).thenReturn(Optional.of(complete));

        List<PassportOverviewDto> result = passportService.getOwnProductPassports("maker");

        assertThat(result).extracting(PassportOverviewDto::state)
                .containsExactly(PassportState.DRAFT);
    }

    @Test
    void getOwnProductPassports_returnsIncomplete_whenRequiredFieldsAreMissing() {
        Passport incomplete = existingPassport();
        when(passportRepository.findAllByManufacturerId("u1")).thenReturn(List.of(incomplete));
        when(passportRepository.findByIdAndManufacturerId("p1", "u1")).thenReturn(Optional.of(incomplete));

        List<PassportOverviewDto> result = passportService.getOwnProductPassports("maker");

        assertThat(result).extracting(PassportOverviewDto::state)
                .containsExactly(PassportState.INCOMPLETE);
    }

    @Test
    void getQrCode_returnsPng_whenPassportIsPublished() {
        Passport published = existingPassport().toBuilder().published(true).build();
        when(passportRepository.findByIdAndManufacturerId("p1", "u1")).thenReturn(Optional.of(published));

        byte[] png = passportService.getQrCode("p1", "maker");

        // Jede PNG-Datei beginnt mit diesen 4 Bytes: 0x89 'P' 'N' 'G'
        assertThat(png).startsWith((byte) 0x89, (byte) 'P', (byte) 'N', (byte) 'G');
    }

    @Test
    void getQrCode_containsPublicUrlOfPassport() throws Exception {
        Passport published = existingPassport().toBuilder().published(true).build();
        when(passportRepository.findByIdAndManufacturerId("p1", "u1")).thenReturn(Optional.of(published));

        byte[] png = passportService.getQrCode("p1", "maker");

        BufferedImage image = ImageIO.read(new ByteArrayInputStream(png));
        BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(new BufferedImageLuminanceSource(image)));
        String content = new QRCodeReader().decode(bitmap).getText();

        assertThat(content).isEqualTo("http://localhost:5173/p/p1");
    }

    @Test
    void getQrCode_throws_whenPassportIsNotPublished() {
        when(passportRepository.findByIdAndManufacturerId("p1", "u1")).thenReturn(Optional.of(existingPassport()));

        assertThatThrownBy(() -> passportService.getQrCode("p1", "maker"))
                .isInstanceOf(PassportNotPublishedException.class);
    }

    @Test
    void getQrCode_throws_whenPassportBelongsToOtherManufacturer() {
        when(passportRepository.findByIdAndManufacturerId("p2", "u1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> passportService.getQrCode("p2", "maker"))
                .isInstanceOf(PassportNotFoundException.class);
    }

    private void recyclerExists() {
        AppUser recycler = AppUser.builder()
                .id("r1")
                .username("recycler")
                .company("ReCycle AG")
                .role(Role.RECYCLER)
                .accountStatus(AccountStatus.ACTIVE)
                .build();
        when(userRepository.findByUsername("recycler")).thenReturn(Optional.of(recycler));
    }

    @Test
    void reportWaste_setsWaste_andAddsHistoryEventWithRecyclerCompany() {
        recyclerExists();
        Passport published = existingPassport().toBuilder().published(true).build();
        when(passportRepository.findById("p1")).thenReturn(Optional.of(published));

        Passport result = passportService.reportWaste("p1", "recycler");

        ArgumentCaptor<Passport> captor = ArgumentCaptor.forClass(Passport.class);
        verify(passportRepository).save(captor.capture());
        Passport saved = captor.getValue();

        assertThat(saved.status()).isEqualTo(PassportStatus.WASTE);
        assertThat(saved.published()).isTrue();
        assertThat(saved.data()).isEqualTo(published.data());
        assertThat(saved.createdAt()).isEqualTo(CREATED);
        assertThat(saved.updatedAt()).isAfter(CREATED);
        assertThat(saved.history()).hasSize(2);
        assertThat(saved.history().get(0).type()).isEqualTo(HistoryEventType.PRODUCED);
        HistoryEvent wasteEvent = saved.history().get(1);
        assertThat(wasteEvent.type()).isEqualTo(HistoryEventType.REPORTED_AS_WASTE);
        assertThat(wasteEvent.actor()).isEqualTo("ReCycle AG");
        assertThat(wasteEvent.timestamp()).isNotNull();
        assertThat(result.status()).isEqualTo(PassportStatus.WASTE);
    }

    @Test
    void reportWaste_throws_whenPassportIsAlreadyWaste() {
        recyclerExists();
        Passport waste = existingPassport().toBuilder()
                .published(true)
                .status(PassportStatus.WASTE)
                .build();
        when(passportRepository.findById("p1")).thenReturn(Optional.of(waste));

        assertThatThrownBy(() -> passportService.reportWaste("p1", "recycler"))
                .isInstanceOf(StatusChangeNotAllowedException.class);

        verify(passportRepository, never()).save(any());
    }

    @Test
    void reportWaste_throws_whenPassportIsNotPublished() {
        recyclerExists();
        when(passportRepository.findById("p1")).thenReturn(Optional.of(existingPassport()));

        assertThatThrownBy(() -> passportService.reportWaste("p1", "recycler"))
                .isInstanceOf(PassportNotFoundException.class);

        verify(passportRepository, never()).save(any());
    }

    @Test
    void reportWaste_throws_whenPassportDoesNotExist() {
        recyclerExists();
        when(passportRepository.findById("unknown")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> passportService.reportWaste("unknown", "recycler"))
                .isInstanceOf(PassportNotFoundException.class);

        verify(passportRepository, never()).save(any());
    }

    @Test
    void getQrCode_isStillReadable_whenModelNameIsTooLong() throws Exception {
        ProductModel model = ProductModel.builder()
                .id("m1")
                .manufacturerId("u1")
                .name("Lithium Ionen Akku PowerCell X200 Industrial mit sehr langem Namen")
                .build();
        when(productModelRepository.findById("m1")).thenReturn(Optional.of(model));
        Passport published = existingPassport().toBuilder().published(true).build();
        when(passportRepository.findByIdAndManufacturerId("p1", "u1")).thenReturn(Optional.of(published));

        byte[] png = passportService.getQrCode("p1", "maker");

        BufferedImage image = ImageIO.read(new ByteArrayInputStream(png));
        BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(new BufferedImageLuminanceSource(image)));
        assertThat(new QRCodeReader().decode(bitmap).getText()).isEqualTo("http://localhost:5173/p/p1");
    }

    private byte[] csv(String... lines) {
        return String.join("\n", lines).getBytes(StandardCharsets.UTF_8);
    }

    @Test
    void importPassports_savesAllPassports() {
        byte[] file = csv("Seriennummer;Herstellungsdatum;Herstellungsort",
                "PCX1-0001;2026-12-01;Berlin",
                "PCX1-0002;;");

        int count = passportService.importPassports(file, "m1", "maker");

        assertThat(count).isEqualTo(2);

        ArgumentCaptor<List<Passport>> captor = ArgumentCaptor.captor();
        verify(passportRepository).saveAll(captor.capture());
        List<Passport> saved = captor.getValue();

        assertThat(saved).hasSize(2);
        assertThat(saved.getFirst().serialNumber()).isEqualTo("PCX1-0001");
        assertThat(saved.getFirst().modelId()).isEqualTo("m1");
        assertThat(saved.getFirst().published()).isFalse();
        assertThat(saved.getFirst().data())
                .containsEntry("manufacturingDate", "2026-12-01")
                .containsEntry("manufacturingPlace", "Berlin");
        assertThat(saved.get(1).data()).isEmpty();
    }

    @Test
    void importPassports_throwsAllErrors_andSavesNothing() {
        when(passportRepository.existsByModelIdAndSerialNumber("m1", "PCX1-0009")).thenReturn(true);
        byte[] file = csv("Seriennummer;Herstellungsdatum",
                "PCX1-0001;2026-12-01",
                "PCX1-0001;2026-12-01",
                "PCX1-0002;gestern",
                ";2026-12-01",
                "PCX1-0009;2026-12-01");

        assertThatThrownBy(() -> passportService.importPassports(file, "m1", "maker"))
                .isInstanceOfSatisfying(InvalidFieldValuesException.class, e ->
                        assertThat(e.getErrors()).isEqualTo(Map.of(
                                "Zeile 3", List.of("Seriennummer kommt in der Datei doppelt vor"),
                                "Zeile 4", List.of("Muss ein Datum sein (JJJJ-MM-TT)"),
                                "Zeile 5", List.of("Seriennummer darf nicht leer sein"),
                                "Zeile 6", List.of("Seriennummer existiert bereits"))));

        verify(passportRepository, never()).saveAll(any());
    }

    @Test
    void importPassports_throws_whenSerialNumberIsTooLong() {
        byte[] file = csv("Seriennummer", "X".repeat(25));

        assertThatThrownBy(() -> passportService.importPassports(file, "m1", "maker"))
                .isInstanceOfSatisfying(InvalidFieldValuesException.class, e ->
                        assertThat(e.getErrors()).isEqualTo(Map.of(
                                "Zeile 2", List.of("Seriennummer darf höchstens 24 Zeichen lang sein"))));

        verify(passportRepository, never()).saveAll(any());
    }

    @Test
    void importPassports_keepsSerialNumberError_whenDateIsAlsoWrong() {
        byte[] file = csv("Seriennummer;Herstellungsdatum", ";gestern");

        assertThatThrownBy(() -> passportService.importPassports(file, "m1", "maker"))
                .isInstanceOfSatisfying(InvalidFieldValuesException.class, e ->
                        assertThat(e.getErrors()).isEqualTo(Map.of(
                                "Zeile 2", List.of("Seriennummer darf nicht leer sein"))));

        verify(passportRepository, never()).saveAll(any());
    }

    @Test
    void importPassports_throws_whenColumnIsUnknown() {
        byte[] file = csv("Seriennummer;Herstelungsdatum", "PCX1-0001;2026-12-01");

        assertThatThrownBy(() -> passportService.importPassports(file, "m1", "maker"))
                .isInstanceOfSatisfying(InvalidFieldValuesException.class, e ->
                        assertThat(e.getErrors()).isEqualTo(Map.of(
                                "Zeile 1", List.of("Unbekannte Spalte: Herstelungsdatum"))));

        verify(passportRepository, never()).saveAll(any());
    }

    @Test
    void importPassports_throws_whenModelBelongsToOtherManufacturer() {
        byte[] file = csv("Seriennummer", "PCX1-0001");

        assertThatThrownBy(() -> passportService.importPassports(file, "m2", "maker"))
                .isInstanceOf(ProductModelNotFoundException.class);

        verify(passportRepository, never()).saveAll(any());
    }

    @Test
    void importPassports_acceptsEnglishAndGermanColumns() {
        byte[] file = csv("Serial number;Manufacturing date;Herstellungsort",
                "PCX1-0001;2026-12-01;Berlin");

        passportService.importPassports(file, "m1", "maker");

        ArgumentCaptor<List<Passport>> captor = ArgumentCaptor.captor();
        verify(passportRepository).saveAll(captor.capture());
        Passport saved = captor.getValue().getFirst();

        assertThat(saved.serialNumber()).isEqualTo("PCX1-0001");
        assertThat(saved.data())
                .containsEntry("manufacturingDate", "2026-12-01")
                .containsEntry("manufacturingPlace", "Berlin");
    }

    private void refurbisherAndPublishedPassportExist() {
        AppUser refurbisher = AppUser.builder()
                .id("s1")
                .username("refurbisher")
                .company("ReBattery GmbH")
                .role(Role.SECOND_LIFE)
                .accountStatus(AccountStatus.ACTIVE)
                .build();
        when(userRepository.findByUsername("refurbisher")).thenReturn(Optional.of(refurbisher));

        ProductModel model = ProductModel.builder().id("m1").productType("BATTERY").build();
        when(productModelRepository.findById("m1")).thenReturn(Optional.of(model));

        Passport published = existingPassport().toBuilder().published(true).build();
        when(passportRepository.findById("p1")).thenReturn(Optional.of(published));
    }

    private CreateFollowUpPassportRequestDto followUpDto(Map<String, Object> data) {
        return new CreateFollowUpPassportRequestDto("Hausspeicher", "RB-0001", data);
    }

    private final Map<String, Object> followUpData = Map.of(
            "manufacturingDate", "2026-12-25",
            "manufacturingPlace", "Köln",
            "testReports", "Isolation bestanden");

    @Test
    void createFollowUpPassport_savesPublishedRefurbishedPassport() {
        refurbisherAndPublishedPassportExist();

        passportService.createFollowUpPassport(followUpDto(followUpData), "p1", "refurbisher");

        ArgumentCaptor<Passport> captor = ArgumentCaptor.forClass(Passport.class);
        verify(passportRepository).save(captor.capture());
        Passport saved = captor.getValue();

        assertThat(saved.id()).isNotEqualTo("p1");
        assertThat(saved.modelId()).isEqualTo("m1");
        assertThat(saved.manufacturerId()).isEqualTo("s1");
        assertThat(saved.serialNumber()).isEqualTo("RB-0001");
        assertThat(saved.status()).isEqualTo(PassportStatus.REFURBISHED);
        assertThat(saved.published()).isTrue();
        assertThat(saved.data()).isEqualTo(followUpData);
        assertThat(saved.predecessorId()).isEqualTo("p1");
        assertThat(saved.newUsage()).isEqualTo("Hausspeicher");
        assertThat(saved.history()).hasSize(1);
        assertThat(saved.history().getFirst().type()).isEqualTo(HistoryEventType.REFURBISHED);
        assertThat(saved.history().getFirst().actor()).isEqualTo("ReBattery GmbH");
    }

    @Test
    void createFollowUpPassport_throws_whenSuccessorExists() {
        refurbisherAndPublishedPassportExist();
        when(passportRepository.findByPredecessorId("p1")).thenReturn(Optional.of(existingPassport()));

        assertThatThrownBy(() -> passportService.createFollowUpPassport(followUpDto(followUpData), "p1", "refurbisher"))
                .isInstanceOf(StatusChangeNotAllowedException.class);

        verify(passportRepository, never()).save(any());
    }

    @Test
    void createFollowUpPassport_throws_whenOldPassportIsWaste() {
        refurbisherAndPublishedPassportExist();
        Passport waste = existingPassport().toBuilder().published(true).status(PassportStatus.WASTE).build();
        when(passportRepository.findById("p1")).thenReturn(Optional.of(waste));

        assertThatThrownBy(() -> passportService.createFollowUpPassport(followUpDto(followUpData), "p1", "refurbisher"))
                .isInstanceOf(StatusChangeNotAllowedException.class);

        verify(passportRepository, never()).save(any());
    }

    @Test
    void createFollowUpPassport_throws_whenOldPassportIsNotPublished() {
        refurbisherAndPublishedPassportExist();
        when(passportRepository.findById("p1")).thenReturn(Optional.of(existingPassport()));

        assertThatThrownBy(() -> passportService.createFollowUpPassport(followUpDto(followUpData), "p1", "refurbisher"))
                .isInstanceOf(PassportNotFoundException.class);

        verify(passportRepository, never()).save(any());
    }

    @Test
    void createFollowUpPassport_throws_whenSerialNumberExists() {
        refurbisherAndPublishedPassportExist();
        when(passportRepository.existsByModelIdAndSerialNumber("m1", "RB-0001")).thenReturn(true);

        assertThatThrownBy(() -> passportService.createFollowUpPassport(followUpDto(followUpData), "p1", "refurbisher"))
                .isInstanceOf(SerialNumberAlreadyExistsException.class);

        verify(passportRepository, never()).save(any());
    }

    @Test
    void createFollowUpPassport_throws_whenDataIsWrongOrMissing() {
        refurbisherAndPublishedPassportExist();

        assertThatThrownBy(() -> passportService.createFollowUpPassport(
                followUpDto(Map.of("manufacturingDate", "gestern")), "p1", "refurbisher"))
                .isInstanceOfSatisfying(InvalidFieldValuesException.class, e ->
                        assertThat(e.getErrors()).containsOnlyKeys("manufacturingDate", "testReports"));

        verify(passportRepository, never()).save(any());
    }

    @Test
    void reportWaste_throws_whenSuccessorExists() {
        recyclerExists();
        Passport published = existingPassport().toBuilder().published(true).build();
        when(passportRepository.findById("p1")).thenReturn(Optional.of(published));
        when(passportRepository.findByPredecessorId("p1")).thenReturn(Optional.of(existingPassport()));

        assertThatThrownBy(() -> passportService.reportWaste("p1", "recycler"))
                .isInstanceOf(StatusChangeNotAllowedException.class);

        verify(passportRepository, never()).save(any());
    }
}
