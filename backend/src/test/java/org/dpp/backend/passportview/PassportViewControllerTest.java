package org.dpp.backend.passportview;

import org.bson.types.Binary;
import org.dpp.backend.passport.HistoryEvent;
import org.dpp.backend.passport.HistoryEventType;
import org.dpp.backend.passport.Passport;
import org.dpp.backend.passport.PassportRepository;
import org.dpp.backend.productmodel.ModelImage;
import org.dpp.backend.productmodel.ModelImageRepository;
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

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class PassportViewControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private ProductModelRepository productModelRepository;

    @MockitoBean
    private PassportRepository passportRepository;

    @MockitoBean
    private ModelImageRepository modelImageRepository;

    @BeforeEach
    void publishedPassportAndUsersExist() {
        activeUser("recycler", Role.RECYCLER);
        activeUser("authority", Role.AUTHORITY);
        activeUser("maker", Role.MANUFACTURER);

        ProductModel model = ProductModel.builder()
                .id("m1")
                .manufacturerId("u1")
                .name("PowerCell X1")
                .productType("BATTERY")
                .data(Map.of("chemistry", "LFP", "disassemblyInstructions", "Schrauben lösen"))
                .build();
        when(productModelRepository.findById("m1")).thenReturn(Optional.of(model));

        Passport passport = Passport.builder()
                .id("p1")
                .modelId("m1")
                .serialNumber("SN-001")
                .published(true)
                .data(Map.of("manufacturingDate", "2026-01-15", "testReports", "Bericht 42"))
                .history(List.of(new HistoryEvent(HistoryEventType.PUBLISHED, Instant.now(), "maker")))
                .build();
        when(passportRepository.findById("p1")).thenReturn(Optional.of(passport));
    }

    private void activeUser(String username, Role role) {
        AppUser appUser = AppUser.builder()
                .username(username)
                .role(role)
                .accountStatus(AccountStatus.ACTIVE)
                .build();
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(appUser));
    }

    @Test
    void getView_withoutLogin_returnsOnlyPublicFieldsAndNoActor() throws Exception {
        mockMvc.perform(get("/api/view/passports/p1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fields[*].name", hasItem("chemistry")))
                .andExpect(jsonPath("$.fields[*].name", not(hasItem("disassemblyInstructions"))))
                .andExpect(jsonPath("$.fields[*].name", not(hasItem("testReports"))))
                .andExpect(jsonPath("$.history[0].actor").doesNotExist());
    }

    @Test
    void getView_asRecycler_returnsRecyclerFieldsButNoTestReports() throws Exception {
        mockMvc.perform(get("/api/view/passports/p1")
                        .with(user("recycler").roles("RECYCLER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fields[*].name", hasItem("disassemblyInstructions")))
                .andExpect(jsonPath("$.fields[*].name", not(hasItem("testReports"))))
                .andExpect(jsonPath("$.history[0].actor").value("maker"));
    }

    @Test
    void getView_asAuthority_returnsTestReports() throws Exception {
        mockMvc.perform(get("/api/view/passports/p1")
                        .with(user("authority").roles("AUTHORITY")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fields[*].name", hasItem("testReports")));
    }

    @Test
    void getView_asManufacturer_returnsOnlyPublicFields() throws Exception {
        mockMvc.perform(get("/api/view/passports/p1")
                        .with(user("maker").roles("MANUFACTURER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fields[*].name", not(hasItem("disassemblyInstructions"))));
    }

    @Test
    void getView_returns404_whenPassportDoesNotExist() throws Exception {
        when(passportRepository.findById("unknown")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/view/passports/unknown"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Pass nicht gefunden"));
    }

    @Test
    void getView_asSecondLife_returnsRecyclerFieldsButNoTestReports() throws Exception {
        activeUser("refurbisher", Role.SECOND_LIFE);

        mockMvc.perform(get("/api/view/passports/p1")
                        .with(user("refurbisher").roles("SECOND_LIFE")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fields[*].name", hasItem("disassemblyInstructions")))
                .andExpect(jsonPath("$.fields[*].name", not(hasItem("testReports"))));
    }

    @Test
    void getImage_withoutLogin_returnsImage() throws Exception {
        byte[] jpg = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 1};
        when(modelImageRepository.findById("m1"))
                .thenReturn(Optional.of(new ModelImage("m1", new Binary(jpg), "image/jpeg")));

        mockMvc.perform(get("/api/view/passports/p1/image"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_JPEG))
                .andExpect(content().bytes(jpg));
    }

    @Test
    void getImage_returns404_whenModelHasNoImage() throws Exception {
        when(modelImageRepository.findById("m1")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/view/passports/p1/image"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Bild nicht gefunden"));
    }
}
