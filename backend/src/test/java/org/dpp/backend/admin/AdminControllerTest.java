package org.dpp.backend.admin;

import org.dpp.backend.adminlogs.AdminActionRepository;
import org.dpp.backend.user.UserRepository;
import org.dpp.backend.user.AccountStatus;
import org.dpp.backend.user.AppUser;
import org.dpp.backend.user.Role;
import org.dpp.backend.user.VerificationStatus;
import org.dpp.backend.vies.VatCheckStatus;
import org.dpp.backend.vies.ViesClient;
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

import static org.hamcrest.text.MatchesPattern.matchesPattern;
import static org.mockito.ArgumentMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.mockito.Mockito.never;

import org.dpp.backend.adminlogs.AdminAction;
import org.dpp.backend.adminlogs.AdminActionType;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ViesClient viesClient;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private AdminActionRepository adminActionRepository;

    @BeforeEach
    void usersExistAndAreActive() {
        AppUser admin = AppUser.builder()
                .username("admin")
                .role(Role.ADMIN)
                .accountStatus(AccountStatus.ACTIVE)
                .build();
        AppUser testuser = AppUser.builder()
                .username("testuser")
                .accountStatus(AccountStatus.ACTIVE)
                .build();

        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(admin));
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testuser));
    }

    @Test
    void applications_returns401_whenNotLoggedIn() throws Exception {
        mockMvc.perform(get("/api/admin/applications"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Nicht angemeldet"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"MANUFACTURER", "RECYCLER", "AUTHORITY"})
    void applications_returns403_whenNotAdmin(String role) throws Exception {
        mockMvc.perform(get("/api/admin/applications")
                        .with(user("testuser").roles(role)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Keine Berechtigung"));
    }

    @Test
    void applications_passesSecurity_whenAdmin() throws Exception {
        mockMvc.perform(get("/api/admin/applications")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    void applications_returnsPendingList_whenAdmin() throws Exception {
        AppUser pending = AppUser.builder()
                .id("1")
                .username("testrecycler")
                .email("test@recycling.de")
                .password("HASH")
                .company("Test Recycling GmbH")
                .role(Role.RECYCLER)
                .accountStatus(AccountStatus.PENDING)
                .verificationStatus(VerificationStatus.UNVERIFIED)
                .createdAt(Instant.parse("2026-11-30T10:00:00Z"))
                .build();
        when(userRepository.findByAccountStatus(AccountStatus.PENDING)).thenReturn(List.of(pending));

        mockMvc.perform(get("/api/admin/applications")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("1"))
                .andExpect(jsonPath("$[0].username").value("testrecycler"))
                .andExpect(jsonPath("$[0].email").value("test@recycling.de"))
                .andExpect(jsonPath("$[0].company").value("Test Recycling GmbH"))
                .andExpect(jsonPath("$[0].role").value("RECYCLER"))
                .andExpect(jsonPath("$[0].verificationStatus").value("UNVERIFIED"))
                .andExpect(jsonPath("$[0].createdAt").value("2026-11-30T10:00:00Z"))
                .andExpect(jsonPath("$[0].password").doesNotExist());
    }

    @Test
    void reject_returns200AndDeletesUser_whenAdmin() throws Exception {
        AppUser pending = AppUser.builder().id("1").username("testrecycler")
                .accountStatus(AccountStatus.PENDING).build();
        when(userRepository.findById("1")).thenReturn(Optional.of(pending));

        mockMvc.perform(put("/api/admin/applications/1/reject").with(csrf())
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());

        verify(userRepository).delete(pending);
    }

    @Test
    void users_returnsAllUsers_whenAdmin() throws Exception {
        AppUser user = AppUser.builder()
                .id("1").username("aktiv").password("HASH")
                .email("aktiv@test.de").company("Aktiv GmbH")
                .role(Role.MANUFACTURER).accountStatus(AccountStatus.ACTIVE)
                .verificationStatus(VerificationStatus.UNVERIFIED)
                .build();
        when(userRepository.findAll()).thenReturn(List.of(user));

        mockMvc.perform(get("/api/admin/users")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("1"))
                .andExpect(jsonPath("$[0].username").value("aktiv"))
                .andExpect(jsonPath("$[0].email").value("aktiv@test.de"))
                .andExpect(jsonPath("$[0].company").value("Aktiv GmbH"))
                .andExpect(jsonPath("$[0].role").value("MANUFACTURER"))
                .andExpect(jsonPath("$[0].accountStatus").value("ACTIVE"))
                .andExpect(jsonPath("$[0].verificationStatus").value("UNVERIFIED"))
                .andExpect(jsonPath("$[0].password").doesNotExist());
    }

    @Test
    void users_returnsEmptyList_whenNoUsers() throws Exception {
        when(userRepository.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/admin/users")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void lockUser_returns200AndSetsLocked_whenAdmin() throws Exception {
        AppUser active = AppUser.builder().id("1").username("aktiv")
                .accountStatus(AccountStatus.ACTIVE).build();
        when(userRepository.findById("1")).thenReturn(Optional.of(active));

        mockMvc.perform(put("/api/admin/users/1/lock").with(csrf())
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());

        verify(userRepository).save(argThat(u -> u.accountStatus() == AccountStatus.LOCKED));
    }

    @Test
    void unlockUser_returns200AndSetsActive_whenAdmin() throws Exception {
        AppUser locked = AppUser.builder().id("1").username("gesperrt")
                .accountStatus(AccountStatus.LOCKED).build();
        when(userRepository.findById("1")).thenReturn(Optional.of(locked));

        mockMvc.perform(put("/api/admin/users/1/unlock").with(csrf())
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());

        verify(userRepository).save(argThat(u -> u.accountStatus() == AccountStatus.ACTIVE));
    }

    @Test
    void lockUser_returns409_whenNotActive() throws Exception {
        AppUser pending = AppUser.builder().id("1").accountStatus(AccountStatus.PENDING).build();
        when(userRepository.findById("1")).thenReturn(Optional.of(pending));

        mockMvc.perform(put("/api/admin/users/1/lock").with(csrf())
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Statuswechsel nicht möglich"));
    }

    @Test
    void lockUser_returns409_whenUserIsAdmin() throws Exception {
        AppUser admin = AppUser.builder().id("1").username("admin")
                .role(Role.ADMIN).accountStatus(AccountStatus.ACTIVE).build();
        when(userRepository.findById("1")).thenReturn(Optional.of(admin));

        mockMvc.perform(put("/api/admin/users/1/lock").with(csrf())
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Ein Admin kann nicht gesperrt werden"));
    }

    @Test
    void createAuthority_returns201AndSavesAuthority_whenAdmin() throws Exception {
        mockMvc.perform(post("/api/admin/authorities").with(csrf())
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "kba", "email": "kba@behoerde.de",
                                 "password": "Start123!", "company": "Kraftfahrt-Bundesamt"}
                                """))
                .andExpect(status().isCreated());

        verify(userRepository).save(argThat(saved ->
                saved.username().equals("kba")
                        && saved.role() == Role.AUTHORITY
                        && saved.accountStatus() == AccountStatus.ACTIVE));
    }

    @Test
    void createAuthority_returns400_whenPasswordTooWeak() throws Exception {
        mockMvc.perform(post("/api/admin/authorities").with(csrf())
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "kba", "email": "kba@behoerde.de",
                                 "password": "schwach", "company": "Kraftfahrt-Bundesamt"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.password").exists());

        verify(userRepository, never()).save(any());
    }

    @Test
    void createAuthority_returns409_whenUsernameTaken() throws Exception {
        when(userRepository.existsByUsername("kba")).thenReturn(true);

        mockMvc.perform(post("/api/admin/authorities").with(csrf())
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "kba", "email": "kba@behoerde.de",
                                 "password": "Start123!", "company": "Kraftfahrt-Bundesamt"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Dieser Benutzername ist bereits vergeben"));

        verify(userRepository, never()).save(any());
    }

    @Test
    void createAuthority_returns403_whenNotAdmin() throws Exception {
        mockMvc.perform(post("/api/admin/authorities").with(csrf())
                        .with(user("testuser").roles("MANUFACTURER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "kba", "email": "kba@behoerde.de",
                                 "password": "Start123!", "company": "Kraftfahrt-Bundesamt"}
                                """))
                .andExpect(status().isForbidden());

        verify(userRepository, never()).save(any());
    }

    @Test
    void createActivationCode_returns200AndCode_whenAdmin() throws Exception {
        AppUser pending = AppUser.builder().id("1").username("testrecycler")
                .accountStatus(AccountStatus.PENDING).build();
        when(userRepository.findById("1")).thenReturn(Optional.of(pending));

        mockMvc.perform(post("/api/admin/applications/1/activation-code").with(csrf())
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activationCode").value(matchesPattern("[A-Z2-9]{8}")));

        // gespeichert wird der Hash, nicht der Klartext
        verify(userRepository).save(argThat(u -> u.activationCode() != null
                && !u.activationCode().matches("[A-Z2-9]{8}")));
    }

    @Test
    void createActivationCode_returns403_whenNotAdmin() throws Exception {
        mockMvc.perform(post("/api/admin/applications/1/activation-code").with(csrf())
                        .with(user("testuser").roles("MANUFACTURER")))
                .andExpect(status().isForbidden());

        verify(userRepository, never()).save(any());
    }

    @Test
    void createActivationCode_returns404_whenIdUnknown() throws Exception {
        when(userRepository.findById("x")).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/admin/applications/x/activation-code").with(csrf())
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isNotFound());
    }

    @Test
    void vatCheck_returns200AndStatus_whenAdmin() throws Exception {
        AppUser pending = AppUser.builder().id("1").vatId("DE123456789")
                .accountStatus(AccountStatus.PENDING).build();
        when(userRepository.findById("1")).thenReturn(Optional.of(pending));
        when(viesClient.check("DE123456789")).thenReturn(VatCheckStatus.VALID);

        mockMvc.perform(get("/api/admin/applications/1/vat-check")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("VALID"));
    }

    @Test
    void vatCheck_returns403_whenNotAdmin() throws Exception {
        mockMvc.perform(get("/api/admin/applications/1/vat-check")
                        .with(user("testuser").roles("MANUFACTURER")))
                .andExpect(status().isForbidden());

        verify(viesClient, never()).check(any());
    }

    @Test
    void vatCheck_returns404_whenIdUnknown() throws Exception {
        when(userRepository.findById("x")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/admin/applications/x/vat-check")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isNotFound());
    }

    @Test
    void actions_returns200AndList_whenAdmin() throws Exception {
        when(adminActionRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(
                new AdminAction("1", AdminActionType.LOCK_USER,
                        Instant.parse("2026-12-22T10:00:00Z"), "5", "firma", "Test GmbH")));

        mockMvc.perform(get("/api/admin/actions").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].type").value("LOCK_USER"))
                .andExpect(jsonPath("$[0].createdAt").value("2026-12-22T10:00:00Z"))
                .andExpect(jsonPath("$[0].targetUsername").value("firma"))
                .andExpect(jsonPath("$[0].targetCompany").value("Test GmbH"));
    }

    @Test
    void actions_returns403_whenNotAdmin() throws Exception {
        mockMvc.perform(get("/api/admin/actions").with(user("testuser").roles("MANUFACTURER")))
                .andExpect(status().isForbidden());

        verify(adminActionRepository, never()).findAllByOrderByCreatedAtDesc();
    }

    @Test
    void actions_returns401_whenNotLoggedIn() throws Exception {
        mockMvc.perform(get("/api/admin/actions"))
                .andExpect(status().isUnauthorized());
    }
}