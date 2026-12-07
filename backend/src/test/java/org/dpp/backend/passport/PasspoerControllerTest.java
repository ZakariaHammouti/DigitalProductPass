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
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
        mockMvc.perform(post("/api/passports")
                        .with(user("maker").roles("MANUFACTURER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_PASSPORT))
                .andExpect(status().isCreated());

        verify(passportRepository).save(any(Passport.class));
    }

    @Test
    void createPassport_returns400_whenSerialNumberIsEmpty() throws Exception {
        mockMvc.perform(post("/api/passports")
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

        mockMvc.perform(post("/api/passports")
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

        mockMvc.perform(post("/api/passports")
                        .with(user("maker").roles("MANUFACTURER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_PASSPORT))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Diese Seriennummer gibt es für dieses Modell bereits"));

        verify(passportRepository, never()).save(any());
    }

    @Test
    void createPassport_returns403_whenRecycler() throws Exception {
        mockMvc.perform(post("/api/passports")
                        .with(user("testuser").roles("RECYCLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_PASSPORT))
                .andExpect(status().isForbidden());
    }

    @Test
    void createPassport_returns401_whenNotLoggedIn() throws Exception {
        mockMvc.perform(post("/api/passports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_PASSPORT))
                .andExpect(status().isUnauthorized());
    }
}