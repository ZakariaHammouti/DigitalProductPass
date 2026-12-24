package org.dpp.backend.passport;

import org.dpp.backend.productmodel.ProductModel;
import org.dpp.backend.productmodel.ProductModelRepository;
import org.dpp.backend.user.AccountStatus;
import org.dpp.backend.user.AppUser;
import org.dpp.backend.user.Role;
import org.dpp.backend.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class PassportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private ProductModelRepository productModelRepository;

    @MockitoBean
    private PassportRepository passportRepository;

    private static final String VALID_PASSPORT = """
            { "modelId": "m1", "serialNumber": "PCX1-0001" }
            """;

    @BeforeEach
    void usersAndModelExist() {
        AppUser maker = AppUser.builder()
                .id("u1")
                .username("maker")
                .company("PowerCell GmbH")
                .role(Role.MANUFACTURER)
                .accountStatus(AccountStatus.ACTIVE)
                .build();
        AppUser testuser = AppUser.builder()
                .username("testuser")
                .accountStatus(AccountStatus.ACTIVE)
                .build();
        when(userRepository.findByUsername("maker")).thenReturn(Optional.of(maker));
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testuser));

        ProductModel ownModel = ProductModel.builder()
                .id("m1")
                .manufacturerId("u1")
                .name("PowerCell X1")
                .productType("BATTERY")
                .build();
        when(productModelRepository.findByIdAndManufacturerId("m1", "u1")).thenReturn(Optional.of(ownModel));
    }

    @Test
    void createPassport_returns201_whenManufacturerOwnsModel() throws Exception {
        mockMvc.perform(post("/api/passports").with(csrf())
                        .with(user("maker").roles("MANUFACTURER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_PASSPORT))
                .andExpect(status().isCreated());

        verify(passportRepository).save(any(Passport.class));
    }

    @Test
    void createPassport_returns400_whenSerialNumberIsEmpty() throws Exception {
        mockMvc.perform(post("/api/passports").with(csrf())
                        .with(user("maker").roles("MANUFACTURER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "modelId": "m1", "serialNumber": "" }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.serialNumber[0]").value("Seriennummer darf nicht leer sein"));

        verify(passportRepository, never()).save(any());
    }

    @Test
    void createPassport_returns404_whenModelBelongsToOtherManufacturer() throws Exception {
        when(productModelRepository.findByIdAndManufacturerId("m2", "u1")).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/passports").with(csrf())
                        .with(user("maker").roles("MANUFACTURER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "modelId": "m2", "serialNumber": "PCX1-0001" }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Produktmodell nicht gefunden"));

        verify(passportRepository, never()).save(any());
    }

    @Test
    void createPassport_returns409_whenSerialNumberExistsForModel() throws Exception {
        when(passportRepository.existsByModelIdAndSerialNumber("m1", "PCX1-0001")).thenReturn(true);

        mockMvc.perform(post("/api/passports").with(csrf())
                        .with(user("maker").roles("MANUFACTURER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_PASSPORT))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Diese Seriennummer gibt es für dieses Modell bereits"));

        verify(passportRepository, never()).save(any());
    }

    @Test
    void createPassport_returns403_whenRecycler() throws Exception {
        mockMvc.perform(post("/api/passports").with(csrf())
                        .with(user("testuser").roles("RECYCLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_PASSPORT))
                .andExpect(status().isForbidden());
    }

    @Test
    void createPassport_returns401_whenNotLoggedIn() throws Exception {
        mockMvc.perform(post("/api/passports").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_PASSPORT))
                .andExpect(status().isUnauthorized());
    }

    private static final String VALID_UPDATE = """
            { "data": { "manufacturingDate": "2026-12-01", "manufacturingPlace": "Hamburg" } }
            """;

    private Passport ownPassport() {
        return Passport.builder()
                .id("p1")
                .modelId("m1")
                .manufacturerId("u1")
                .serialNumber("PCX1-0001")
                .status(PassportStatus.ORIGINAL)
                .published(false)
                .data(Map.of())
                .build();
    }

    @Test
    void getOwnPassports_returns200WithList() throws Exception {
        when(passportRepository.findAllByManufacturerId("u1")).thenReturn(List.of(ownPassport()));
        when(passportRepository.findByIdAndManufacturerId("p1", "u1")).
                thenReturn(Optional.of(ownPassport()));

        mockMvc.perform(get("/api/passports")
                        .with(user("maker").roles("MANUFACTURER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].serialNumber").value("PCX1-0001"))
                .andExpect(jsonPath("$[0].state").value("INCOMPLETE"));
    }

    @Test
    void getOwnPassport_returns200_whenOwnPassport() throws Exception {
        when(passportRepository.findByIdAndManufacturerId("p1", "u1")).thenReturn(Optional.of(ownPassport()));

        mockMvc.perform(get("/api/passports/p1")
                        .with(user("maker").roles("MANUFACTURER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.serialNumber").value("PCX1-0001"));
    }

    @Test
    void getOwnPassport_returns404_whenPassportBelongsToOtherManufacturer() throws Exception {
        when(passportRepository.findByIdAndManufacturerId("p2", "u1")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/passports/p2")
                        .with(user("maker").roles("MANUFACTURER")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Pass nicht gefunden"));
    }

    @Test
    void updatePassport_returns200_whenOwnPassport() throws Exception {
        when(passportRepository.findByIdAndManufacturerId("p1", "u1")).thenReturn(Optional.of(ownPassport()));

        mockMvc.perform(put("/api/passports/p1").with(csrf())
                        .with(user("maker").roles("MANUFACTURER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_UPDATE))
                .andExpect(status().isOk());

        verify(passportRepository).save(any(Passport.class));
    }

    @Test
    void updatePassport_returns400_whenDateIsInvalid() throws Exception {
        when(passportRepository.findByIdAndManufacturerId("p1", "u1")).thenReturn(Optional.of(ownPassport()));

        mockMvc.perform(put("/api/passports/p1").with(csrf())
                        .with(user("maker").roles("MANUFACTURER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "data": { "manufacturingDate": "kein Datum" } }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.manufacturingDate[0]").value("Muss ein Datum sein (JJJJ-MM-TT)"));

        verify(passportRepository, never()).save(any());
    }

    @Test
    void updatePassport_returns404_whenPassportBelongsToOtherManufacturer() throws Exception {
        when(passportRepository.findByIdAndManufacturerId("p2", "u1")).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/passports/p2").with(csrf())
                        .with(user("maker").roles("MANUFACTURER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_UPDATE))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Pass nicht gefunden"));

        verify(passportRepository, never()).save(any());
    }

    @Test
    void updatePassport_returns403_whenRecycler() throws Exception {
        mockMvc.perform(put("/api/passports/p1").with(csrf())
                        .with(user("testuser").roles("RECYCLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_UPDATE))
                .andExpect(status().isForbidden());

        verify(passportRepository, never()).save(any());
    }

    @Test
    void updatePassport_returns403_whenAuthority() throws Exception {
        mockMvc.perform(put("/api/passports/p1").with(csrf())
                        .with(user("testuser").roles("AUTHORITY"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_UPDATE))
                .andExpect(status().isForbidden());

        verify(passportRepository, never()).save(any());
    }

    @Test
    void updatePassport_returns401_whenNotLoggedIn() throws Exception {
        mockMvc.perform(put("/api/passports/p1").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_UPDATE))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void validatePassport_returns200WithEmptyErrors_whenComplete() throws Exception {
        ProductModel completeModel = ProductModel.builder()
                .id("m1")
                .manufacturerId("u1")
                .name("PowerCell X1")
                .productType("BATTERY")
                .data(Map.of(
                        "chemistry", "LFP",
                        "capacityKWh", "75",
                        "co2FootprintKgPerKWh", "60",
                        "recycledContent", "20",
                        "disassemblyInstructions", "Schrauben lösen",
                        "safetyInstructions", "Nicht öffnen",
                        "detailedComposition", "Lithium, Eisen, Phosphat"))
                .build();
        when(productModelRepository.findByIdAndManufacturerId("m1", "u1")).thenReturn(Optional.of(completeModel));
        when(passportRepository.findByIdAndManufacturerId("p1", "u1")).thenReturn(Optional.of(
                ownPassport().toBuilder()
                        .data(Map.of("manufacturingDate", "2026-12-01", "testReports", "Prüfbericht 17"))
                        .build()));

        mockMvc.perform(get("/api/passports/p1/validation")
                        .with(user("maker").roles("MANUFACTURER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void validatePassport_returns200WithMissingFields_whenIncomplete() throws Exception {
        when(passportRepository.findByIdAndManufacturerId("p1", "u1")).thenReturn(Optional.of(ownPassport()));

        mockMvc.perform(get("/api/passports/p1/validation")
                        .with(user("maker").roles("MANUFACTURER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.chemistry[0]").value("Pflichtfeld fehlt"))
                .andExpect(jsonPath("$.testReports[0]").value("Pflichtfeld fehlt"))
                .andExpect(jsonPath("$.manufacturingPlace").doesNotExist());
    }

    @Test
    void validatePassport_returns404_whenPassportBelongsToOtherManufacturer() throws Exception {
        when(passportRepository.findByIdAndManufacturerId("p2", "u1")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/passports/p2/validation")
                        .with(user("maker").roles("MANUFACTURER")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Pass nicht gefunden"));
    }

    @Test
    void validatePassport_returns403_whenRecycler() throws Exception {
        mockMvc.perform(get("/api/passports/p1/validation")
                        .with(user("testuser").roles("RECYCLER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void validatePassport_returns401_whenNotLoggedIn() throws Exception {
        mockMvc.perform(get("/api/passports/p1/validation"))
                .andExpect(status().isUnauthorized());
    }

    private Passport completePassport() {
        return ownPassport().toBuilder()
                .data(Map.of("manufacturingDate", "2026-12-01", "testReports", "Prüfbericht 17"))
                .history(List.of(new HistoryEvent(HistoryEventType.PRODUCED,
                        Instant.parse("2026-12-01T10:00:00Z"), "PowerCell GmbH")))
                .build();
    }

    private void completeModelExists() {
        ProductModel completeModel = ProductModel.builder()
                .id("m1")
                .manufacturerId("u1")
                .name("PowerCell X1")
                .productType("BATTERY")
                .data(Map.of(
                        "chemistry", "LFP",
                        "capacityKWh", "75",
                        "co2FootprintKgPerKWh", "60",
                        "recycledContent", "20",
                        "disassemblyInstructions", "Schrauben lösen",
                        "safetyInstructions", "Nicht öffnen",
                        "detailedComposition", "Lithium, Eisen, Phosphat"))
                .build();
        when(productModelRepository.findByIdAndManufacturerId("m1", "u1")).thenReturn(Optional.of(completeModel));
    }

    @Test
    void publishPassport_returns200WithPublishedPassport_whenComplete() throws Exception {
        completeModelExists();
        when(passportRepository.findByIdAndManufacturerId("p1", "u1")).thenReturn(Optional.of(completePassport()));

        mockMvc.perform(post("/api/passports/p1/publish").with(csrf())
                        .with(user("maker").roles("MANUFACTURER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.published").value(true))
                .andExpect(jsonPath("$.history[1].type").value("PUBLISHED"))
                .andExpect(jsonPath("$.history[1].actor").value("PowerCell GmbH"));

        verify(passportRepository).save(any(Passport.class));
        verify(productModelRepository).save(any(ProductModel.class));
    }

    @Test
    void publishPassport_returns400WithErrors_whenIncomplete() throws Exception {
        when(passportRepository.findByIdAndManufacturerId("p1", "u1")).thenReturn(Optional.of(ownPassport()));

        mockMvc.perform(post("/api/passports/p1/publish").with(csrf())
                        .with(user("maker").roles("MANUFACTURER")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.chemistry[0]").value("Pflichtfeld fehlt"))
                .andExpect(jsonPath("$.errors.testReports[0]").value("Pflichtfeld fehlt"));

        verify(passportRepository, never()).save(any());
        verify(productModelRepository, never()).save(any());
    }

    @Test
    void publishPassport_returns409_whenAlreadyPublished() throws Exception {
        completeModelExists();
        when(passportRepository.findByIdAndManufacturerId("p1", "u1")).thenReturn(Optional.of(
                completePassport().toBuilder().published(true).build()));

        mockMvc.perform(post("/api/passports/p1/publish").with(csrf())
                        .with(user("maker").roles("MANUFACTURER")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Pass wurde bereits veröffentlicht"));

        verify(passportRepository, never()).save(any());
    }

    @Test
    void publishPassport_returns404_whenPassportBelongsToOtherManufacturer() throws Exception {
        when(passportRepository.findByIdAndManufacturerId("p2", "u1")).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/passports/p2/publish").with(csrf())
                        .with(user("maker").roles("MANUFACTURER")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Pass nicht gefunden"));
    }

    @Test
    void publishPassport_returns403_whenRecycler() throws Exception {
        mockMvc.perform(post("/api/passports/p1/publish").with(csrf())
                        .with(user("testuser").roles("RECYCLER")))
                .andExpect(status().isForbidden());

        verify(passportRepository, never()).save(any());
    }

    @Test
    void publishPassport_returns401_whenNotLoggedIn() throws Exception {
        mockMvc.perform(post("/api/passports/p1/publish").with(csrf()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void updatePassport_returns409_whenPassportIsPublished() throws Exception {
        when(passportRepository.findByIdAndManufacturerId("p1", "u1")).thenReturn(Optional.of(
                ownPassport().toBuilder().published(true).build()));

        mockMvc.perform(put("/api/passports/p1").with(csrf())
                        .with(user("maker").roles("MANUFACTURER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_UPDATE))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Pass wurde bereits veröffentlicht"));

        verify(passportRepository, never()).save(any());
    }

    @Test
    void getQrCode_returns200WithPng_whenPublished() throws Exception {
        when(passportRepository.findByIdAndManufacturerId("p1", "u1")).thenReturn(Optional.of(
                ownPassport().toBuilder().published(true).build()));

        mockMvc.perform(get("/api/passports/p1/qr")
                        .with(user("maker").roles("MANUFACTURER")))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG));
    }

    @Test
    void getQrCode_returns409_whenNotPublished() throws Exception {
        when(passportRepository.findByIdAndManufacturerId("p1", "u1")).thenReturn(Optional.of(ownPassport()));

        mockMvc.perform(get("/api/passports/p1/qr")
                        .with(user("maker").roles("MANUFACTURER")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Pass ist noch nicht veröffentlicht"));
    }

    @Test
    void getQrCode_returns404_whenPassportBelongsToOtherManufacturer() throws Exception {
        when(passportRepository.findByIdAndManufacturerId("p2", "u1")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/passports/p2/qr")
                        .with(user("maker").roles("MANUFACTURER")))
                .andExpect(status().isNotFound());
    }

    @Test
    void getQrCode_returns403_whenRecycler() throws Exception {
        mockMvc.perform(get("/api/passports/p1/qr")
                        .with(user("testuser").roles("RECYCLER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void getQrCode_returns401_whenNotLoggedIn() throws Exception {
        mockMvc.perform(get("/api/passports/p1/qr"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createPassport_returns400_whenSerialNumberIsTooLong() throws Exception {
        mockMvc.perform(post("/api/passports").with(csrf())
                        .with(user("maker").roles("MANUFACTURER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "modelId": "m1", "serialNumber": "%s" }
                                """.formatted("1".repeat(25))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.serialNumber[0]")
                        .value("Seriennummer darf höchstens 24 Zeichen lang sein"));

        verify(passportRepository, never()).save(any());
    }

    @Test
    void deletePassport_returns204_whenOwnUnpublishedPassport() throws Exception {
        Passport passport = ownPassport();
        when(passportRepository.findByIdAndManufacturerId("p1", "u1")).thenReturn(Optional.of(passport));

        mockMvc.perform(delete("/api/passports/p1").with(csrf())
                        .with(user("maker").roles("MANUFACTURER")))
                .andExpect(status().isNoContent());

        verify(passportRepository).delete(passport);
    }

    @Test
    void deletePassport_returns404_whenPassportBelongsToOtherManufacturer() throws Exception {
        when(passportRepository.findByIdAndManufacturerId("p2", "u1")).thenReturn(Optional.empty());

        mockMvc.perform(delete("/api/passports/p2").with(csrf())
                        .with(user("maker").roles("MANUFACTURER")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Pass nicht gefunden"));

        verify(passportRepository, never()).delete(any());
    }

    @Test
    void deletePassport_returns409_whenPassportIsPublished() throws Exception {
        when(passportRepository.findByIdAndManufacturerId("p1", "u1")).thenReturn(Optional.of(
                ownPassport().toBuilder().published(true).build()));

        mockMvc.perform(delete("/api/passports/p1").with(csrf())
                        .with(user("maker").roles("MANUFACTURER")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Pass wurde bereits veröffentlicht"));

        verify(passportRepository, never()).delete(any());
    }

    @Test
    void deletePassport_returns403_whenRecycler() throws Exception {
        mockMvc.perform(delete("/api/passports/p1").with(csrf())
                        .with(user("testuser").roles("RECYCLER")))
                .andExpect(status().isForbidden());

        verify(passportRepository, never()).delete(any());
    }

    @Test
    void importPassports_returns201WithCount() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "paesse.csv", "text/csv",
                "Seriennummer\nPCX1-0001\nPCX1-0002".getBytes());

        mockMvc.perform(multipart("/api/passports/import")
                        .file(file)
                        .param("modelId", "m1")
                        .with(csrf())
                        .with(user("maker").roles("MANUFACTURER")))
                .andExpect(status().isCreated())
                .andExpect(content().string("2"));

        verify(passportRepository).saveAll(any());
    }

    @Test
    void importPassports_returns400WithErrors_whenSerialNumberIsDuplicate() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "paesse.csv", "text/csv",
                "Seriennummer\nPCX1-0001\nPCX1-0001".getBytes());

        mockMvc.perform(multipart("/api/passports/import")
                        .file(file)
                        .param("modelId", "m1")
                        .with(csrf())
                        .with(user("maker").roles("MANUFACTURER")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors['Zeile 3'][0]")
                        .value("Seriennummer kommt in der Datei doppelt vor"));

        verify(passportRepository, never()).saveAll(any());
    }

    @Test
    void importPassports_returns400_whenFileCannotBeRead() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "paesse.csv", "text/csv", new byte[0]) {
            @Override
            public byte[] getBytes() throws IOException {
                throw new IOException();
            }
        };

        mockMvc.perform(multipart("/api/passports/import")
                        .file(file)
                        .param("modelId", "m1")
                        .with(csrf())
                        .with(user("maker").roles("MANUFACTURER")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Datei ist keine lesbare CSV-Datei"));

        verify(passportRepository, never()).saveAll(any());
    }

    @Test
    void importPassports_returns403_whenRecycler() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "paesse.csv", "text/csv",
                "Seriennummer\nPCX1-0001".getBytes());

        mockMvc.perform(multipart("/api/passports/import")
                        .file(file)
                        .param("modelId", "m1")
                        .with(csrf())
                        .with(user("testuser").roles("RECYCLER")))
                .andExpect(status().isForbidden());

        verify(passportRepository, never()).saveAll(any());
    }
}
