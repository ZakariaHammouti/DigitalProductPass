package org.dpp.backend.auth;

import org.dpp.backend.mail.MailClient;
import org.dpp.backend.user.UserRepository;
import org.dpp.backend.user.AccountStatus;
import org.dpp.backend.user.AppUser;
import org.dpp.backend.user.Role;
import org.dpp.backend.user.VerificationStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

import static org.mockito.ArgumentMatchers.any;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import static org.hamcrest.Matchers.notNullValue;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import static org.mockito.Mockito.clearInvocations;

import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private MailClient mailClient;

    @MockitoBean
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        clearInvocations(userRepository);
    }

    @Test
    void login_returns400_whenUsernameIsTooLong() throws Exception {
        String tooLong = "a".repeat(51);

        mockMvc.perform(post("/api/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "%s", "password": "geheim123"}
                                """.formatted(tooLong)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.username[0]").value("Benutzername darf höchstens 50 Zeichen haben"));

        verify(userRepository, never()).findByUsername(any());
    }

    @Test
    void login_returns400_whenPasswordIsTooLong() throws Exception {
        String tooLong = "a".repeat(73);

        mockMvc.perform(post("/api/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "admin", "password": "%s"}
                                """.formatted(tooLong)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.password[0]").value("Passwort ist zu lang"));

        verify(userRepository, never()).findByUsername(any());
    }

    @Test
    void protectedEndpoint_returns401_whenNotLoggedIn() throws Exception {
        //Test, dass ein geschützter Endpunkt 401 zurückgibt,
        // wenn der Benutzer nicht angemeldet ist
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Nicht angemeldet"));
    }

    @Test
    void login_returnsUserAndCreatesSession_whenCredentialsAreCorrect() throws Exception {
        // given
        AppUser admin = AppUser.builder()
                .id("1")
                .username("admin")
                .password(passwordEncoder.encode("geheim123"))
                .role(Role.ADMIN)
                .accountStatus(AccountStatus.ACTIVE)
                .build();
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(admin));

        // when + then
        mockMvc.perform(post("/api/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "admin", "password": "geheim123"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("admin"))
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andExpect(request().sessionAttribute("SPRING_SECURITY_CONTEXT", notNullValue()));
    }

    @Test
    void login_returns401WithMessage_whenPasswordIsWrong() throws Exception {
        // given
        AppUser admin = AppUser.builder()
                .id("1")
                .username("admin")
                .password(passwordEncoder.encode("geheim123"))
                .role(Role.ADMIN)
                .accountStatus(AccountStatus.ACTIVE)
                .build();
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(admin));

        // when + then
        mockMvc.perform(post("/api/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "admin", "password": "falsch"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Benutzername oder Passwort falsch"))
                .andExpect(request().sessionAttributeDoesNotExist("SPRING_SECURITY_CONTEXT"));
    }

    @Test
    void login_returns401WithSameMessage_whenUserDoesNotExist() throws Exception {
        // given
        when(userRepository.findByUsername("unbekannt")).thenReturn(Optional.empty());

        // when + then
        mockMvc.perform(post("/api/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "unbekannt", "password": "egal123"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Benutzername oder Passwort falsch"))
                .andExpect(request().sessionAttributeDoesNotExist("SPRING_SECURITY_CONTEXT"));
    }

    @Test
    void login_returns400WithFieldErrors_whenFieldsAreBlank() throws Exception {
        // when + then
        mockMvc.perform(post("/api/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "", "password": ""}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Eingaben sind ungültig"))
                .andExpect(jsonPath("$.errors.username[0]").value("Benutzername darf nicht leer sein"))
                .andExpect(jsonPath("$.errors.password[0]").value("Passwort darf nicht leer sein"));

        verify(userRepository, never()).findByUsername(any());
    }

    @Test
    void login_returns500WithGeneralMessage_whenDatabaseFails() throws Exception {
        // given
        when(userRepository.findByUsername("admin"))
                .thenThrow(new RuntimeException("Datenbank nicht erreichbar"));

        // when + then
        mockMvc.perform(post("/api/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "admin", "password": "geheim123"}
                                """))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value("Es ist ein Fehler aufgetreten. Bitte versuche es später erneut."))
                .andExpect(jsonPath("$.exception").doesNotExist())
                .andExpect(jsonPath("$.message").doesNotExist());
    }

    @Test
    void logout_returns200AndInvalidatesSession() throws Exception {
        // given: angemeldeter Admin
        AppUser admin = AppUser.builder()
                .id("1")
                .username("admin")
                .password(passwordEncoder.encode("geheim123"))
                .role(Role.ADMIN)
                .accountStatus(AccountStatus.ACTIVE)
                .build();
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(admin));

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "admin", "password": "geheim123"}
                                """))
                .andExpect(status().isOk())
                .andReturn();
        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession();

        // when: abmelden mit derselben Session
        mockMvc.perform(post("/api/auth/logout").with(csrf()).session(session))
                // then
                .andExpect(status().isOk());

        assertThat(session.isInvalid()).isTrue();
    }

    @Test
    void session_becomesInvalid_whenUserIsLockedAfterLogin() throws Exception {
        // given: bob ist aktiv und meldet sich an
        AppUser bob = AppUser.builder()
                .id("2").username("bob")
                .password(passwordEncoder.encode("geheim123"))
                .role(Role.MANUFACTURER)
                .accountStatus(AccountStatus.ACTIVE)
                .build();
        when(userRepository.findByUsername("bob")).thenReturn(Optional.of(bob));

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "bob", "password": "geheim123"}
                                """))
                .andExpect(status().isOk())
                .andReturn();
        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession();

        // when: Admin sperrt bob (DB liefert jetzt LOCKED)
        AppUser lockedBob = bob.toBuilder().accountStatus(AccountStatus.LOCKED).build();
        when(userRepository.findByUsername("bob")).thenReturn(Optional.of(lockedBob));

        // then: nächste Anfrage mit derselben Session → 401
        mockMvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isUnauthorized());
    }

    private MockHttpSession loginAsAdmin() throws Exception {
        AppUser admin = AppUser.builder()
                .id("1")
                .username("admin")
                .password(passwordEncoder.encode("geheim123"))
                .role(Role.ADMIN)
                .accountStatus(AccountStatus.ACTIVE)
                .build();
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(admin));

        MvcResult result = mockMvc.perform(post("/api/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "admin", "password": "geheim123"}
                                """))
                .andExpect(status().isOk())
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession();
    }

    @Test
    void me_returnsCurrentUser_whenLoggedIn() throws Exception {
        MockHttpSession session = loginAsAdmin();

        mockMvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("admin"))
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andExpect(jsonPath("$.accountStatus").value("ACTIVE"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void login_returnsFullProfileWithoutPassword() throws Exception {
        AppUser user = AppUser.builder()
                .id("3").username("hersteller")
                .password(passwordEncoder.encode("geheim123"))
                .email("hersteller@test.de").company("Test GmbH")
                .role(Role.MANUFACTURER)
                .accountStatus(AccountStatus.ACTIVE)
                .verificationStatus(VerificationStatus.UNVERIFIED)
                .build();
        when(userRepository.findByUsername("hersteller")).thenReturn(Optional.of(user));

        login("geheim123")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("hersteller"))
                .andExpect(jsonPath("$.email").value("hersteller@test.de"))
                .andExpect(jsonPath("$.company").value("Test GmbH"))
                .andExpect(jsonPath("$.role").value("MANUFACTURER"))
                .andExpect(jsonPath("$.accountStatus").value("ACTIVE"))
                .andExpect(jsonPath("$.verificationStatus").value("UNVERIFIED"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void me_returns401_afterLogout() throws Exception {
        MockHttpSession session = loginAsAdmin();

        mockMvc.perform(post("/api/auth/logout").with(csrf()).session(session))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isUnauthorized());
    }

    private void givenUser(AccountStatus status) {
        AppUser user = AppUser.builder()
                .id("2").username("hersteller")
                .password(passwordEncoder.encode("geheim123"))
                .role(Role.MANUFACTURER).accountStatus(status)
                .build();
        when(userRepository.findByUsername("hersteller")).thenReturn(Optional.of(user));
    }

    private ResultActions login(String password) throws Exception {
        return mockMvc.perform(post("/api/auth/login").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"username": "hersteller", "password": "%s"}
                        """.formatted(password)));
    }

    @Test
    void login_returnsPendingMessage_whenAccountPendingAndPasswordCorrect() throws Exception {
        givenUser(AccountStatus.PENDING);
        login("geheim123")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Dein Konto wartet noch auf Freigabe"));
    }

    @Test
    void login_returnsGeneralMessage_whenAccountPendingAndPasswordWrong() throws Exception {
        givenUser(AccountStatus.PENDING);
        login("falsch")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Benutzername oder Passwort falsch"));
    }

    @ParameterizedTest
    @EnumSource(value = AccountStatus.class, names = {"REJECTED", "LOCKED"})
    void login_returnsLockedMessage_whenAccountRejectedOrLocked(AccountStatus status) throws Exception {
        givenUser(status);
        login("geheim123")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Dein Konto ist gesperrt oder wurde abgelehnt"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "abc",          // fast alles fehlt
            "geheim1!",     // kein Großbuchstabe
            "GEHEIM1!",     // kein Kleinbuchstabe
            "Geheimes!",    // keine Ziffer
            "Geheim12",     // kein Sonderzeichen
            "Ge1!",         // zu kurz
            ""              // leer
    })

        //############ Unit Tests Post /api/auth/register
    void register_returns400_whenPasswordIsWeak(String weakPassword) throws Exception {
        mockMvc.perform(post("/api/auth/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "testrecycler",
                                  "email": "test@recycling.de",
                                  "password": "%s",
                                  "company": "Test Recycling GmbH",
                                  "role": "RECYCLER",
                                  "vatId": "DE123456789",
                                  "commercialRegisterNumber": "HRB 12345",
                                  "registerCourt": "Amtsgericht Stuttgart",
                                  "earNumber": "DE 12345678"
                                }
                                """.formatted(weakPassword)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.password").exists());

        verify(userRepository, never()).save(any());
    }

    @Test
    void register_returns201_andSavesPendingUserWithHashedPassword() throws Exception {
        mockMvc.perform(post("/api/auth/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "testrecycler",
                                  "email": "test@recycling.de",
                                  "password": "Geheim1!",
                                  "company": "Test Recycling GmbH",
                                  "role": "RECYCLER",
                                  "vatId": "DE123456789",
                                  "commercialRegisterNumber": "HRB 12345",
                                  "registerCourt": "Amtsgericht Stuttgart",
                                  "earNumber": "DE 12345678"
                                }
                                """))
                .andExpect(status().isCreated());

        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(userRepository).save(captor.capture());
        AppUser saved = captor.getValue();

        assertThat(saved.username()).isEqualTo("testrecycler");
        assertThat(saved.accountStatus()).isEqualTo(AccountStatus.PENDING);
        assertThat(saved.role()).isEqualTo(Role.RECYCLER);
        assertThat(saved.password()).isNotEqualTo("Geheim1!");                       // kein Klartext
        assertThat(passwordEncoder.matches("Geheim1!", saved.password())).isTrue(); // aber der richtige Hash
    }

    @Test
    void register_returns400_whenPasswordIsLongerThan72Bytes() throws Exception {
        String tooLong = "Geheim1!".repeat(9) + "x";   // 73 Bytes, erfüllt sonst alle Regeln

        mockMvc.perform(post("/api/auth/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson(tooLong)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.password[0]").value("Passwort ist zu lang"));

        verify(userRepository, never()).save(any());
    }

    @Test
    void register_returns201_whenPasswordIsExactly72Bytes() throws Exception {
        String exactly72 = "Geheim1!".repeat(9);   // 72 Bytes, genau an der Grenze

        mockMvc.perform(post("/api/auth/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson(exactly72)))
                .andExpect(status().isCreated());
    }

    private String registerJson(String password) {
        return """
                {
                  "username": "testrecycler",
                  "email": "test@recycling.de",
                  "password": "%s",
                  "company": "Test Recycling GmbH",
                  "role": "RECYCLER",
                  "vatId": "DE123456789",
                  "commercialRegisterNumber": "HRB 12345",
                  "registerCourt": "Amtsgericht Stuttgart",
                  "earNumber": "DE 12345678"
                }
                """.formatted(password);
    }

    @ParameterizedTest
    @CsvSource({
            // username,     email,              password,   company,              leeres Feld
            "'',             test@recycling.de,  Geheim1!,   Test Recycling GmbH,  username",
            "testrecycler,   '',                 Geheim1!,   Test Recycling GmbH,  email",
            "testrecycler,   test@recycling.de,  '',         Test Recycling GmbH,  password",
            "testrecycler,   test@recycling.de,  Geheim1!,   '',                   company"
    })
    void register_returns400_whenFieldIsBlank(String username, String email, String password,
                                              String company, String blankField) throws Exception {
        mockMvc.perform(post("/api/auth/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "%s",
                                  "email": "%s",
                                  "password": "%s",
                                  "company": "%s",
                                  "role": "RECYCLER",
                                  "vatId": "DE123456789",
                                  "commercialRegisterNumber": "HRB 12345",
                                  "registerCourt": "Amtsgericht Stuttgart",
                                  "earNumber": "DE 12345678"
                                }
                                """.formatted(username, email, password, company)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors." + blankField).exists());

        verify(userRepository, never()).save(any());
    }

    @Test
    void register_returns400_whenRoleIsMissing() throws Exception {
        mockMvc.perform(post("/api/auth/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "testrecycler",
                                  "email": "test@recycling.de",
                                  "password": "Geheim1!",
                                  "company": "Test Recycling GmbH",
                                  "vatId": "DE123456789",
                                  "commercialRegisterNumber": "HRB 12345",
                                  "registerCourt": "Amtsgericht Stuttgart",
                                  "earNumber": "DE 12345678"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.role[0]").value("Rolle darf nicht leer sein"));

        verify(userRepository, never()).save(any());
    }

    @ParameterizedTest
    @EnumSource(value = Role.class, names = {"ADMIN", "AUTHORITY"})
    void register_returns400_whenRoleIsNotAllowed(Role role) throws Exception {
        mockMvc.perform(post("/api/auth/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "testuser",
                                  "email": "test@test.de",
                                  "password": "Geheim1!",
                                  "company": "Test GmbH",
                                  "role": "%s",
                                  "vatId": "DE123456789",
                                  "commercialRegisterNumber": "HRB 12345",
                                  "registerCourt": "Amtsgericht Stuttgart",
                                  "earNumber": "DE 12345678"
                                }
                                """.formatted(role)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Registrierung nur als Hersteller oder Recycler möglich"));

        verify(userRepository, never()).save(any());
    }

    @ParameterizedTest
    @EnumSource(value = Role.class, names = {"MANUFACTURER", "RECYCLER"})
    void register_returns201_whenRoleIsAllowed(Role role) throws Exception {
        mockMvc.perform(post("/api/auth/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "testuser",
                                  "email": "test@test.de",
                                  "password": "Geheim1!",
                                  "company": "Test GmbH",
                                  "role": "%s",
                                  "vatId": "DE123456789",
                                  "commercialRegisterNumber": "HRB 12345",
                                  "registerCourt": "Amtsgericht Stuttgart",
                                  "earNumber": "DE 12345678"
                                }
                                """.formatted(role)))
                .andExpect(status().isCreated());
    }

    @Test
    void register_returns409_whenUsernameIsTaken() throws Exception {
        when(userRepository.existsByUsername("testrecycler")).thenReturn(true);

        mockMvc.perform(post("/api/auth/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson("Geheim1!")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Dieser Benutzername ist bereits vergeben"));

        verify(userRepository, never()).save(any());
    }

    @Test
    void register_returns409_whenEmailIsTaken() throws Exception {
        when(userRepository.existsByEmail("test@recycling.de")).thenReturn(true);

        mockMvc.perform(post("/api/auth/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson("Geheim1!")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Diese E-Mail ist bereits vergeben"));

        verify(userRepository, never()).save(any());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "abc",              // kein @
            "abc@",             // nichts nach dem @
            "@test.de",         // nichts vor dem @
            "abc test@test.de"  // Leerzeichen
    })
    void register_returns400_whenEmailIsInvalid(String invalidEmail) throws Exception {
        mockMvc.perform(post("/api/auth/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "testrecycler",
                                  "email": "%s",
                                  "password": "Geheim1!",
                                  "company": "Test Recycling GmbH",
                                  "role": "RECYCLER",
                                  "vatId": "DE123456789",
                                  "commercialRegisterNumber": "HRB 12345",
                                  "registerCourt": "Amtsgericht Stuttgart",
                                  "earNumber": "DE 12345678"
                                }
                                """.formatted(invalidEmail)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists());

        verify(userRepository, never()).save(any());
    }

    @Test
    void register_returns409_whenDatabaseReportsDuplicate() throws Exception {
        when(userRepository.save(any())).thenThrow(new DuplicateKeyException("dup key"));

        mockMvc.perform(post("/api/auth/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "testrecycler",
                                  "email": "test@recycling.de",
                                  "password": "Geheim1!",
                                  "company": "Test Recycling GmbH",
                                  "role": "RECYCLER",
                                  "vatId": "DE123456789",
                                  "commercialRegisterNumber": "HRB 12345",
                                  "registerCourt": "Amtsgericht Stuttgart",
                                  "earNumber": "DE 12345678"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Eintrag existiert bereits"));
    }

    @Test
    void login_savesLastLoginAt_whenCredentialsAreCorrect() throws Exception {
        AppUser admin = AppUser.builder()
                .id("1")
                .username("admin")
                .password(passwordEncoder.encode("geheim123"))
                .role(Role.ADMIN)
                .accountStatus(AccountStatus.ACTIVE)
                .build();
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(admin));

        mockMvc.perform(post("/api/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "admin", "password": "geheim123"}
                                """))
                .andExpect(status().isOk());

        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().lastLoginAt()).isNotNull();
    }

    @Test
    void login_doesNotSaveLastLoginAt_whenPasswordIsWrong() throws Exception {
        AppUser admin = AppUser.builder()
                .id("1")
                .username("admin")
                .password(passwordEncoder.encode("geheim123"))
                .role(Role.ADMIN)
                .accountStatus(AccountStatus.ACTIVE)
                .build();
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(admin));

        mockMvc.perform(post("/api/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "admin", "password": "falsch"}
                                """))
                .andExpect(status().isUnauthorized());

        verify(userRepository, never()).save(any());
    }

    @Test
    void logout_returns403_withoutCsrfToken() throws Exception {
        // Anfrage ohne CSRF-Token, wie von einer fremden Seite → muss abgelehnt werden
        mockMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isForbidden());
    }

    @Test
    void register_returns400_whenVatIdIsNotFromEu() throws Exception {
        mockMvc.perform(post("/api/auth/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "testrecycler",
                                  "email": "test@recycling.de",
                                  "password": "Geheim1!",
                                  "company": "Test Recycling GmbH",
                                  "role": "RECYCLER",
                                  "vatId": "US123456789",
                                  "commercialRegisterNumber": "HRB 12345",
                                  "registerCourt": "Amtsgericht Stuttgart"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.vatId[0]")
                        .value("USt-IdNr. muss mit einem EU-Ländercode beginnen (z. B. DE123456789)"));

        verify(userRepository, never()).save(any());
    }

    @Test
    void register_returns400_whenManufacturerHasNoEarNumber() throws Exception {
        mockMvc.perform(post("/api/auth/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "hersteller",
                                  "email": "info@batterie.de",
                                  "password": "Geheim1!",
                                  "company": "Batterie GmbH",
                                  "role": "MANUFACTURER",
                                  "vatId": "DE123456789",
                                  "commercialRegisterNumber": "HRB 12345",
                                  "registerCourt": "Amtsgericht Stuttgart"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("EAR-Nummer ist für Hersteller Pflicht"));

        verify(userRepository, never()).save(any());
    }

    private AppUser pendingWithCode() {
        return AppUser.builder()
                .id("1")
                .username("firma")
                .password(passwordEncoder.encode("geheim123"))
                .role(Role.MANUFACTURER)
                .accountStatus(AccountStatus.PENDING)
                .verificationStatus(VerificationStatus.UNVERIFIED)
                .activationCode(passwordEncoder.encode("K7MP3XRT"))
                .activationAttempts(0)
                .activationCodeExpiresAt(Instant.now().plus(5, ChronoUnit.DAYS))
                .build();
    }

    private ResultActions activate(String code) throws Exception {
        return mockMvc.perform(post("/api/auth/activate").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"username": "firma", "password": "geheim123", "activationCode": "%s"}
                        """.formatted(code)));
    }

    @Test
    void activate_returns200AndActivates_whenCodeCorrect() throws Exception {
        when(userRepository.findByUsername("firma")).thenReturn(Optional.of(pendingWithCode()));

        activate("K7MP3XRT").andExpect(status().isOk());

        verify(userRepository).save(argThat(u -> u.accountStatus() == AccountStatus.ACTIVE
                && u.verificationStatus() == VerificationStatus.VERIFIED));
    }

    @Test
    void activate_returns400_whenCodeWrong() throws Exception {
        when(userRepository.findByUsername("firma")).thenReturn(Optional.of(pendingWithCode()));

        activate("FALSCH12")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Aktivierungscode falsch"));
    }

    @Test
    void activate_returns400_whenFieldsBlank() throws Exception {
        activate("").andExpect(status().isBadRequest());

        verify(userRepository, never()).save(any());
    }

    @Test
    void activate_returns403_withoutCsrfToken() throws Exception {
        mockMvc.perform(post("/api/auth/activate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void login_returnsPendingFlag_whenAccountPending() throws Exception {
        givenUser(AccountStatus.PENDING);
        login("geheim123")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.pending").value(true));
    }

    private ResultActions changePassword(MockHttpSession session, String currentPassword, String newPassword) throws Exception {
        return mockMvc.perform(put("/api/auth/password").with(csrf()).session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"currentPassword": "%s", "newPassword": "%s"}
                        """.formatted(currentPassword, newPassword)));
    }

    @Test
    void changePassword_returns200AndSavesNewHash_whenLoggedIn() throws Exception {
        MockHttpSession session = loginAsManufacturer();
        clearInvocations(userRepository);

        changePassword(session, "geheim123", "NeuesPw1!")
                .andExpect(status().isOk());

        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(userRepository).save(captor.capture());
        assertThat(passwordEncoder.matches("NeuesPw1!", captor.getValue().password())).isTrue();
    }

    @Test
    void changePassword_returns400_whenCurrentPasswordWrong() throws Exception {
        MockHttpSession session = loginAsManufacturer();
        clearInvocations(userRepository);

        changePassword(session, "falsch", "NeuesPw1!")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Aktuelles Passwort ist falsch"));

        verify(userRepository, never()).save(any());
    }

    @Test
    void changePassword_returns400_whenFieldsBlank() throws Exception {
        MockHttpSession session = loginAsManufacturer();
        clearInvocations(userRepository);

        changePassword(session, "", "")
                .andExpect(status().isBadRequest());

        verify(userRepository, never()).save(any());
    }

    @Test
    void changePassword_returns401_whenNotLoggedIn() throws Exception {
        mockMvc.perform(put("/api/auth/password").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"currentPassword": "geheim123", "newPassword": "neu456"}
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void changePassword_returns403_withoutCsrfToken() throws Exception {
        MockHttpSession session = loginAsManufacturer();

        mockMvc.perform(put("/api/auth/password").session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"currentPassword": "geheim123", "newPassword": "neu456"}
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void changePassword_returns400_whenNewPasswordTooWeak() throws Exception {
        MockHttpSession session = loginAsManufacturer();
        clearInvocations(userRepository);

        changePassword(session, "geheim123", "einfach")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.newPassword[0]").value(
                        "Passwort braucht mindestens 8 Zeichen, einen Groß- und einen Kleinbuchstaben, eine Ziffer und ein Sonderzeichen"));

        verify(userRepository, never()).save(any());
    }

    private MockHttpSession loginAsManufacturer() throws Exception {
        AppUser manufacturer = AppUser.builder()
                .id("2")
                .username("hersteller")
                .password(passwordEncoder.encode("geheim123"))
                .role(Role.MANUFACTURER)
                .accountStatus(AccountStatus.ACTIVE)
                .build();
        when(userRepository.findByUsername("hersteller")).thenReturn(Optional.of(manufacturer));

        MvcResult result = mockMvc.perform(post("/api/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "hersteller", "password": "geheim123"}
                                """))
                .andExpect(status().isOk())
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession();
    }

    @Test
    void changePassword_returns403_whenAdmin() throws Exception {
        MockHttpSession session = loginAsAdmin();
        clearInvocations(userRepository);

        changePassword(session, "geheim123", "NeuesPw1!")
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Das Admin-Passwort wird über die Umgebungsvariable verwaltet"));

        verify(userRepository, never()).save(any());
    }

    private MockHttpSession loginAsAuthorityWithStartPassword() throws Exception {
        AppUser authority = AppUser.builder()
                .id("3")
                .username("behoerde")
                .password(passwordEncoder.encode("Start123!"))
                .role(Role.AUTHORITY)
                .accountStatus(AccountStatus.ACTIVE)
                .mustChangePassword(true)
                .build();
        when(userRepository.findByUsername("behoerde")).thenReturn(Optional.of(authority));

        MvcResult result = mockMvc.perform(post("/api/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "behoerde", "password": "Start123!"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mustChangePassword").value(true))
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession();
    }

    @Test
    void login_returnsMustChangePasswordTrue_whenAuthorityHasStartPassword() throws Exception {
        loginAsAuthorityWithStartPassword();
    }

    @Test
    void me_returnsMustChangePasswordFalse_whenFlagNotSet() throws Exception {
        MockHttpSession session = loginAsManufacturer();

        mockMvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mustChangePassword").value(false));
    }

    @Test
    void me_returns200_whenPasswordChangeRequired() throws Exception {
        MockHttpSession session = loginAsAuthorityWithStartPassword();

        mockMvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mustChangePassword").value(true));
    }

    @Test
    void changePassword_returns200_whenPasswordChangeRequired() throws Exception {
        MockHttpSession session = loginAsAuthorityWithStartPassword();
        clearInvocations(userRepository);

        changePassword(session, "Start123!", "NeuesPw1!")
                .andExpect(status().isOk());

        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().mustChangePassword()).isFalse();
    }

    @Test
    void otherApiRequest_returns403_whenPasswordChangeRequired() throws Exception {
        MockHttpSession session = loginAsAuthorityWithStartPassword();

        mockMvc.perform(get("/api/view/passports/123").session(session))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Bitte zuerst das Passwort ändern"));
    }
    
    @Test
    void forgotPassword_returns200_whenEmailUnknown() throws Exception {
        when(userRepository.findByEmail("niemand@firma.test")).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/auth/forgot-password").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "niemand@firma.test"}"""))
                .andExpect(status().isOk());

        verify(mailClient, never()).send(any(), any(), any(), any());
    }

    @Test
    void forgotPassword_returns400_whenEmailIsBlank() throws Exception {
        mockMvc.perform(post("/api/auth/forgot-password").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": ""}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email[0]").value("E-Mail darf nicht leer sein"));
    }

    @Test
    void resetPassword_returns200_whenCodeIsCorrect() throws Exception {
        when(userRepository.findByEmail("firma@firma.test")).thenReturn(Optional.of(
                AppUser.builder()
                        .username("firma")
                        .email("firma@firma.test")
                        .role(Role.MANUFACTURER)
                        .accountStatus(AccountStatus.ACTIVE)
                        .passwordResetCode(passwordEncoder.encode("K7MPX4RA"))
                        .passwordResetAttempts(0)
                        .passwordResetExpiresAt(Instant.now().plus(10, ChronoUnit.MINUTES))
                        .build()));

        mockMvc.perform(post("/api/auth/reset-password").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "firma@firma.test", "code": "K7MPX4RA", "newPassword": "NeuesPw1!"}"""))
                .andExpect(status().isOk());

        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(userRepository).save(captor.capture());
        assertThat(passwordEncoder.matches("NeuesPw1!", captor.getValue().password())).isTrue();
    }

    @Test
    void resetPassword_returns400_whenEmailUnknown() throws Exception {
        when(userRepository.findByEmail("niemand@firma.test")).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/auth/reset-password").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "niemand@firma.test", "code": "K7MPX4RA", "newPassword": "NeuesPw1!"}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Code ist falsch oder abgelaufen"));
    }

    @Test
    void resetPassword_returns400_whenNewPasswordIsWeak() throws Exception {
        mockMvc.perform(post("/api/auth/reset-password").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "firma@firma.test", "code": "K7MPX4RA", "newPassword": "schwach"}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.newPassword").exists());

        verify(userRepository, never()).save(any());
    }

}