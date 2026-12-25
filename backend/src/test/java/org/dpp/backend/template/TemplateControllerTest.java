package org.dpp.backend.template;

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

import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TemplateControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserRepository userRepository;

    @BeforeEach
    void refurbisherExists() {
        AppUser refurbisher = AppUser.builder()
                .username("refurbisher")
                .role(Role.SECOND_LIFE)
                .accountStatus(AccountStatus.ACTIVE)
                .build();
        when(userRepository.findByUsername("refurbisher")).thenReturn(Optional.of(refurbisher));
    }

    @Test
    void getTemplate_returnsTemplate_whenLoggedIn() throws Exception {
        mockMvc.perform(get("/api/templates/TIRE")
                        .with(user("refurbisher").roles("SECOND_LIFE")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productType").value("TIRE"))
                .andExpect(jsonPath("$.fields.length()").value(8));
    }

    @Test
    void getTemplate_returns404_whenProductTypeUnknown() throws Exception {
        mockMvc.perform(get("/api/templates/UNKNOWN")
                        .with(user("refurbisher").roles("SECOND_LIFE")))
                .andExpect(status().isNotFound());
    }

    @Test
    void getTemplate_returns401_withoutLogin() throws Exception {
        mockMvc.perform(get("/api/templates/TIRE"))
                .andExpect(status().isUnauthorized());
    }
}
