package org.dpp.backend.productmodel;

import org.bson.types.Binary;
import org.dpp.backend.aisuggestions.DatasheetUploadRepository;
import org.dpp.backend.passport.PassportRepository;
import org.dpp.backend.user.AccountStatus;
import org.dpp.backend.user.AppUser;
import org.dpp.backend.user.Role;
import org.dpp.backend.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ProductModelControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private ProductModelRepository productModelRepository;

    @MockitoBean
    private PassportRepository passportRepository;

    @MockitoBean
    private DatasheetUploadRepository datasheetUploadRepository;

    @MockitoBean
    private ModelImageRepository modelImageRepository;

    private static final String VALID_MODEL = """
            {
              "name": "PowerCell X1",
              "productType": "BATTERY",
              "data": { "capacityKWh": "75" }
            }
            """;

    @BeforeEach
    void usersExistAndAreActive() {
        AppUser maker = AppUser.builder()
                .id("u1")
                .username("maker")
                .role(Role.MANUFACTURER)
                .accountStatus(AccountStatus.ACTIVE)
                .build();
        AppUser testuser = AppUser.builder()
                .username("testuser")
                .accountStatus(AccountStatus.ACTIVE)
                .build();

        when(userRepository.findByUsername("maker")).thenReturn(Optional.of(maker));
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testuser));
    }

    @Test
    void createModel_returns201_whenManufacturer() throws Exception {
        mockMvc.perform(post("/api/models").with(csrf())
                        .with(user("maker").roles("MANUFACTURER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_MODEL))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty());

        verify(productModelRepository).save(any(ProductModel.class));
    }

    @Test
    void createModel_returns400_whenNameIsEmpty() throws Exception {
        mockMvc.perform(post("/api/models").with(csrf())
                        .with(user("maker").roles("MANUFACTURER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "productType": "BATTERY",
                                  "data": {}
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists());

        verify(productModelRepository, never()).save(any());
    }

    @ParameterizedTest
    @ValueSource(strings = {"RECYCLER", "AUTHORITY", "ADMIN"})
    void createModel_returns403_whenNotManufacturer(String role) throws Exception {
        mockMvc.perform(post("/api/models").with(csrf())
                        .with(user("testuser").roles(role))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_MODEL))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Keine Berechtigung"));

        verify(productModelRepository, never()).save(any());
    }

    @Test
    void createModel_returns401_whenNotLoggedIn() throws Exception {
        mockMvc.perform(post("/api/models").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_MODEL))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Nicht angemeldet"));
    }

    @Test
    void createModel_returns400_whenFieldValueHasWrongType() throws Exception {
        mockMvc.perform(post("/api/models").with(csrf())
                        .with(user("maker").roles("MANUFACTURER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "PowerCell X1",
                                  "productType": "BATTERY",
                                  "data": { "capacityKWh": "abc" }
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Eingaben sind ungültig"))
                .andExpect(jsonPath("$.errors.capacityKWh[0]").value("Muss eine Zahl sein"));

        verify(productModelRepository, never()).save(any());
    }

    @Test
    void getOwnModels_returnsOnlyModelsOfManufacturer() throws Exception {
        ProductModel ownModel = ProductModel.builder()
                .id("m1")
                .manufacturerId("u1")
                .name("PowerCell X1")
                .productType("BATTERY")
                .build();
        when(productModelRepository.findAllByManufacturerId("u1")).thenReturn(List.of(ownModel));

        mockMvc.perform(get("/api/models")
                        .with(user("maker").roles("MANUFACTURER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("PowerCell X1"));

        verify(productModelRepository).findAllByManufacturerId("u1");
    }

    @Test
    void getOwnModels_returns403_whenRecycler() throws Exception {
        mockMvc.perform(get("/api/models")
                        .with(user("testuser").roles("RECYCLER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void getOwnModels_returns401_whenNotLoggedIn() throws Exception {
        mockMvc.perform(get("/api/models"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getOwnModel_returns200_whenModelBelongsToManufacturer() throws Exception {
        ProductModel ownModel = ProductModel.builder()
                .id("m1")
                .manufacturerId("u1")
                .name("PowerCell X1")
                .productType("BATTERY")
                .build();
        when(productModelRepository.findByIdAndManufacturerId("m1", "u1")).thenReturn(Optional.of(ownModel));

        mockMvc.perform(get("/api/models/m1")
                        .with(user("maker").roles("MANUFACTURER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("PowerCell X1"));
    }

    @Test
    void getOwnModel_returns404_whenModelBelongsToOtherManufacturer() throws Exception {
        when(productModelRepository.findByIdAndManufacturerId("m2", "u1")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/models/m2")
                        .with(user("maker").roles("MANUFACTURER")))
                .andExpect(status().isNotFound());
    }

    private static final String VALID_UPDATE = """
            {
              "name": "PowerCell X2",
              "data": { "capacityKWh": "80" }
            }
            """;

    private ProductModel ownModel() {
        return ProductModel.builder()
                .id("m1")
                .manufacturerId("u1")
                .name("PowerCell X1")
                .productType("BATTERY")
                .build();
    }

    @Test
    void updateModel_returns200_whenModelBelongsToManufacturer() throws Exception {
        when(productModelRepository.findByIdAndManufacturerId("m1", "u1")).thenReturn(Optional.of(ownModel()));

        mockMvc.perform(put("/api/models/m1").with(csrf())
                        .with(user("maker").roles("MANUFACTURER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_UPDATE))
                .andExpect(status().isOk());

        verify(productModelRepository).save(any(ProductModel.class));
    }

    @Test
    void updateModel_returns404_whenModelBelongsToOtherManufacturer() throws Exception {
        when(productModelRepository.findByIdAndManufacturerId("m2", "u1")).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/models/m2").with(csrf())
                        .with(user("maker").roles("MANUFACTURER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_UPDATE))
                .andExpect(status().isNotFound());

        verify(productModelRepository, never()).save(any());
    }

    @Test
    void updateModel_returns400_whenNameIsEmpty() throws Exception {
        mockMvc.perform(put("/api/models/m1").with(csrf())
                        .with(user("maker").roles("MANUFACTURER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "", "data": {} }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists());
    }

    @Test
    void updateModel_returns403_whenRecycler() throws Exception {
        mockMvc.perform(put("/api/models/m1").with(csrf())
                        .with(user("testuser").roles("RECYCLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_UPDATE))
                .andExpect(status().isForbidden());
    }

    @Test
    void updateModel_returns409_whenModelIsLocked() throws Exception {
        when(productModelRepository.findByIdAndManufacturerId("m1", "u1")).thenReturn(Optional.of(
                ownModel().toBuilder().locked(true).build()));

        mockMvc.perform(put("/api/models/m1").with(csrf())
                        .with(user("maker").roles("MANUFACTURER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_UPDATE))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(
                        "Modellbearbeitung nach Veröffentlichung der Pässe nicht möglich. Bitte erstelle ein neues Modell."));

        verify(productModelRepository, never()).save(any());
    }

    @Test
    void getOwnModel_returnsLockedFlag() throws Exception {
        when(productModelRepository.findByIdAndManufacturerId("m1", "u1")).thenReturn(Optional.of(
                ownModel().toBuilder().locked(true).build()));

        mockMvc.perform(get("/api/models/m1")
                        .with(user("maker").roles("MANUFACTURER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.locked").value(true));
    }

    @Test
    void createModel_returns409_whenNameExistsForManufacturer() throws Exception {
        when(productModelRepository.existsByManufacturerIdAndName("u1", "PowerCell X1")).thenReturn(true);

        mockMvc.perform(post("/api/models").with(csrf())
                        .with(user("maker").roles("MANUFACTURER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_MODEL))
                .andExpect(status().isConflict());

        verify(productModelRepository, never()).save(any());
    }

    @Test
    void deleteModel_returns204_andDeletesDatasheet_whenModelHasNoPassports() throws Exception {
        ProductModel model = ownModel();
        when(productModelRepository.findByIdAndManufacturerId("m1", "u1")).thenReturn(Optional.of(model));
        when(passportRepository.existsByModelId("m1")).thenReturn(false);

        mockMvc.perform(delete("/api/models/m1").with(csrf())
                        .with(user("maker").roles("MANUFACTURER")))
                .andExpect(status().isNoContent());

        verify(datasheetUploadRepository).deleteByModelId("m1");
        verify(productModelRepository).delete(model);
        verify(modelImageRepository).deleteById("m1");
    }

    @Test
    void deleteModel_returns409_whenModelHasPassports() throws Exception {
        when(productModelRepository.findByIdAndManufacturerId("m1", "u1")).thenReturn(Optional.of(ownModel()));
        when(passportRepository.existsByModelId("m1")).thenReturn(true);

        mockMvc.perform(delete("/api/models/m1").with(csrf())
                        .with(user("maker").roles("MANUFACTURER")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail")
                        .value("Modell kann nicht gelöscht werden, weil es Pässe dazu gibt"));

        verify(datasheetUploadRepository, never()).deleteByModelId(any());
        verify(productModelRepository, never()).delete(any());
    }

    @Test
    void deleteModel_returns404_whenModelBelongsToOtherManufacturer() throws Exception {
        when(productModelRepository.findByIdAndManufacturerId("m2", "u1")).thenReturn(Optional.empty());

        mockMvc.perform(delete("/api/models/m2").with(csrf())
                        .with(user("maker").roles("MANUFACTURER")))
                .andExpect(status().isNotFound());

        verify(datasheetUploadRepository, never()).deleteByModelId(any());
        verify(productModelRepository, never()).delete(any());
    }

    @Test
    void deleteModel_returns403_whenRecycler() throws Exception {
        mockMvc.perform(delete("/api/models/m1").with(csrf())
                        .with(user("testuser").roles("RECYCLER")))
                .andExpect(status().isForbidden());

        verify(productModelRepository, never()).delete(any());
    }

    @Test
    void getOwnModels_returnsHasPassports() throws Exception {
        when(productModelRepository.findAllByManufacturerId("u1")).thenReturn(List.of(
                ownModel(),
                ownModel().toBuilder().id("m2").build()));
        when(passportRepository.existsByModelId("m1")).thenReturn(true);
        when(passportRepository.existsByModelId("m2")).thenReturn(false);

        mockMvc.perform(get("/api/models")
                        .with(user("maker").roles("MANUFACTURER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].hasPassports").value(true))
                .andExpect(jsonPath("$[1].hasPassports").value(false));
    }

    @Test
    void saveImage_returns204_andSavesImage() throws Exception {
        when(productModelRepository.findByIdAndManufacturerId("m1", "u1")).thenReturn(Optional.of(ownModel()));
        byte[] png = {(byte) 0x89, 0x50, 0x4E, 0x47, 1};

        mockMvc.perform(multipart("/api/models/m1/image")
                        .file(new MockMultipartFile("file", "foto.png", "image/png", png))
                        .with(csrf())
                        .with(user("maker").roles("MANUFACTURER")))
                .andExpect(status().isNoContent());

        verify(modelImageRepository).save(new ModelImage("m1", new Binary(png), "image/png"));
    }

    @Test
    void saveImage_returns400_whenFileIsNoImage() throws Exception {
        when(productModelRepository.findByIdAndManufacturerId("m1", "u1")).thenReturn(Optional.of(ownModel()));

        mockMvc.perform(multipart("/api/models/m1/image")
                        .file(new MockMultipartFile("file", "foto.png", "image/png", "kein Bild".getBytes()))
                        .with(csrf())
                        .with(user("maker").roles("MANUFACTURER")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Nur JPG oder PNG bis 2 MB erlaubt"));
    }

    @Test
    void getOwnImage_returnsImageWithContentType() throws Exception {
        byte[] png = {(byte) 0x89, 0x50, 0x4E, 0x47, 1};
        when(productModelRepository.findByIdAndManufacturerId("m1", "u1")).thenReturn(Optional.of(ownModel()));
        when(modelImageRepository.findById("m1"))
                .thenReturn(Optional.of(new ModelImage("m1", new Binary(png), "image/png")));

        mockMvc.perform(get("/api/models/m1/image")
                        .with(user("maker").roles("MANUFACTURER")))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG))
                .andExpect(content().bytes(png));
    }
}
