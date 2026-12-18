package org.dpp.backend.passport;

import org.dpp.backend.user.AccountStatus;
import org.dpp.backend.user.AppUser;
import org.dpp.backend.user.Role;
import org.dpp.backend.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class RecyclerPassportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private PassportRepository passportRepository;

    @BeforeEach
    void usersExist() {
        activeUser("recycler", Role.RECYCLER, "ReCycle AG");
        activeUser("maker", Role.MANUFACTURER, "PowerCell GmbH");
        activeUser("authority", Role.AUTHORITY, "Umweltbundesamt");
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

    private Passport publishedPassport(PassportStatus status) {
        return Passport.builder()
                .id("p1")
                .modelId("m1")
                .manufacturerId("u1")
                .serialNumber("SN-001")
                .status(status)
                .published(true)
                .data(Map.of())
                .history(List.of(new HistoryEvent(HistoryEventType.PRODUCED, Instant.now(), "PowerCell GmbH")))
                .build();
    }

    @Test
    void reportWaste_returns200_andSetsWaste_whenRecycler() throws Exception {
        when(passportRepository.findById("p1")).thenReturn(Optional.of(publishedPassport(PassportStatus.ORIGINAL)));

        mockMvc.perform(post("/api/recycler/passports/p1/waste").with(csrf())
                        .with(user("recycler").roles("RECYCLER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("WASTE"))
                .andExpect(jsonPath("$.history[1].type").value("REPORTED_AS_WASTE"))
                .andExpect(jsonPath("$.history[1].actor").value("ReCycle AG"));

        verify(passportRepository).save(any(Passport.class));
    }

    @Test
    void reportWaste_returns409_whenAlreadyWaste() throws Exception {
        when(passportRepository.findById("p1")).thenReturn(Optional.of(publishedPassport(PassportStatus.WASTE)));

        mockMvc.perform(post("/api/recycler/passports/p1/waste").with(csrf())
                        .with(user("recycler").roles("RECYCLER")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Statuswechsel nicht möglich"));

        verify(passportRepository, never()).save(any());
    }

    @Test
    void reportWaste_returns404_whenPassportDoesNotExist() throws Exception {
        when(passportRepository.findById("unknown")).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/recycler/passports/unknown/waste").with(csrf())
                        .with(user("recycler").roles("RECYCLER")))
                .andExpect(status().isNotFound());
    }

    @Test
    void reportWaste_returns403_whenManufacturer() throws Exception {
        mockMvc.perform(post("/api/recycler/passports/p1/waste").with(csrf())
                        .with(user("maker").roles("MANUFACTURER")))
                .andExpect(status().isForbidden());

        verify(passportRepository, never()).save(any());
    }

    @Test
    void reportWaste_returns403_whenAuthority() throws Exception {
        mockMvc.perform(post("/api/recycler/passports/p1/waste").with(csrf())
                        .with(user("authority").roles("AUTHORITY")))
                .andExpect(status().isForbidden());

        verify(passportRepository, never()).save(any());
    }

    @Test
    void reportWaste_returns401_whenNotLoggedIn() throws Exception {
        mockMvc.perform(post("/api/recycler/passports/p1/waste").with(csrf()))
                .andExpect(status().isUnauthorized());
    }
}