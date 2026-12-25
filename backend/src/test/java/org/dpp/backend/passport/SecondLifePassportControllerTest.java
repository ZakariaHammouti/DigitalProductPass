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
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SecondLifePassportControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private PassportRepository passportRepository;

    @MockitoBean
    private ProductModelRepository productModelRepository;

    private static final String BODY = """
            {
              "newUsage": "Hausspeicher",
              "serialNumber": "RB-0001",
              "data": {"manufacturingDate": "2026-12-25", "testReports": "bestanden"}
            }
            """;

    @BeforeEach
    void usersAndPassportExist() {
        activeUser("refurbisher", Role.SECOND_LIFE, "ReBattery GmbH");
        activeUser("recycler", Role.RECYCLER, "ReCycle AG");

        Passport oldPassport = Passport.builder()
                .id("p1").modelId("m1").status(PassportStatus.ORIGINAL).published(true).build();
        when(passportRepository.findById("p1")).thenReturn(Optional.of(oldPassport));
        when(passportRepository.save(any(Passport.class))).thenAnswer(call -> call.getArgument(0));

        ProductModel model = ProductModel.builder().id("m1").productType("BATTERY").build();
        when(productModelRepository.findById("m1")).thenReturn(Optional.of(model));
    }

    private void activeUser(String username, Role role, String company) {
        AppUser appUser = AppUser.builder()
                .username(username)
                .role(role)
                .company(company)
                .accountStatus(AccountStatus.ACTIVE)
                .build();
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(appUser));
    }

    @Test
    void createFollowUp_returns200_whenSecondLife() throws Exception {
        mockMvc.perform(post("/api/second-life/passports/p1/follow-up").with(csrf())
                        .with(user("refurbisher").roles("SECOND_LIFE"))
                        .contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REFURBISHED"))
                .andExpect(jsonPath("$.predecessorId").value("p1"));
    }

    @Test
    void createFollowUp_returns400_whenInputIsEmpty() throws Exception {
        mockMvc.perform(post("/api/second-life/passports/p1/follow-up").with(csrf())
                        .with(user("refurbisher").roles("SECOND_LIFE"))
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());

        verify(passportRepository, never()).save(any());
    }

    @Test
    void createFollowUp_returns403_whenRecycler() throws Exception {
        mockMvc.perform(post("/api/second-life/passports/p1/follow-up").with(csrf())
                        .with(user("recycler").roles("RECYCLER"))
                        .contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isForbidden());

        verify(passportRepository, never()).save(any());
    }

    @Test
    void createFollowUp_returns401_whenNotLoggedIn() throws Exception {
        mockMvc.perform(post("/api/second-life/passports/p1/follow-up").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getQrCode_returns200WithPng_whenSecondLife() throws Exception {
        Passport followUp = Passport.builder()
                .id("p2").modelId("m1").serialNumber("RB-0001").published(true).build();
        when(passportRepository.findByIdAndManufacturerId(any(), any())).thenReturn(Optional.of(followUp));
        when(productModelRepository.findById("m1")).thenReturn(Optional.of(
                ProductModel.builder().id("m1").name("HomeCell 10").build()));

        mockMvc.perform(get("/api/second-life/passports/p2/qr")
                        .with(user("refurbisher").roles("SECOND_LIFE")))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG));
    }
}
