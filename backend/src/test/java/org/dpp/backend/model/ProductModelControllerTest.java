package org.dpp.backend.model;

import org.dpp.backend.repository.ProductModelRepository;
import org.dpp.backend.repository.UserRepository;
import org.dpp.backend.user.AccountStatus;
import org.dpp.backend.user.AppUser;
import org.dpp.backend.user.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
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
class ProductModelControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private ProductModelRepository productModelRepository;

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
        mockMvc.perform(post("/api/models")
                        .with(user("maker").roles("MANUFACTURER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_MODEL))
                .andExpect(status().isCreated());

        verify(productModelRepository).save(any(ProductModel.class));
    }

    @Test
    void createModel_returns400_whenNameIsEmpty() throws Exception {
        mockMvc.perform(post("/api/models")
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
        mockMvc.perform(post("/api/models")
                        .with(user("testuser").roles(role))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_MODEL))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Keine Berechtigung"));

        verify(productModelRepository, never()).save(any());
    }

    @Test
    void createModel_returns401_whenNotLoggedIn() throws Exception {
        mockMvc.perform(post("/api/models")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_MODEL))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Nicht angemeldet"));
    }

    @Test
    void createModel_returns400_whenFieldValueHasWrongType() throws Exception {
        mockMvc.perform(post("/api/models")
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
}