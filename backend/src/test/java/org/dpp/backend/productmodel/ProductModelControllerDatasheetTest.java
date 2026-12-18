package org.dpp.backend.productmodel;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.dpp.backend.ai.AiClient;
import org.dpp.backend.aisuggestions.DatasheetUploadRepository;
import org.dpp.backend.user.AccountStatus;
import org.dpp.backend.user.AppUser;
import org.dpp.backend.user.Role;
import org.dpp.backend.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ProductModelControllerDatasheetTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private DatasheetUploadRepository datasheetUploadRepository;

    @MockitoBean
    private AiClient aiClient;

    @BeforeEach
    void usersExist() {
        activeUser("maker", Role.MANUFACTURER);
        activeUser("recycler", Role.RECYCLER);
    }

    private void activeUser(String username, Role role) {
        AppUser appUser = AppUser.builder()
                .id(username + "-id")
                .username(username)
                .company("Testfirma")
                .role(role)
                .accountStatus(AccountStatus.ACTIVE)
                .build();
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(appUser));
    }

    private MockMultipartFile pdfFile() throws IOException {
        return new MockMultipartFile("file", "datenblatt.pdf", "application/pdf",
                pdfWithText("Zellchemie: Lithium-Eisenphosphat"));
    }

    @Test
    void uploadDatasheet_returns200WithSuggestions_whenManufacturer() throws Exception {
        when(aiClient.suggest(anyString(), anyString(), anyList()))
                .thenReturn(Map.of("chemistry", "LFP", "voltage", 400));

        mockMvc.perform(multipart("/api/models/datasheet")
                        .file(pdfFile())
                        .with(csrf())
                        .param("modelName", "HVS 10.2")
                        .param("productType", "BATTERY")
                        .with(user("maker").roles("MANUFACTURER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uploadId").isNotEmpty())
                .andExpect(jsonPath("$.suggestions.chemistry").value("LFP"))
                .andExpect(jsonPath("$.suggestions.voltage").doesNotExist())
                .andExpect(jsonPath("$.message").isEmpty());

        verify(datasheetUploadRepository).save(any());
    }

    @Test
    void uploadDatasheet_returns400_whenFileIsNoPdf() throws Exception {
        MockMultipartFile noPdf = new MockMultipartFile("file", "notiz.txt", "text/plain", "kein pdf".getBytes());

        mockMvc.perform(multipart("/api/models/datasheet")
                        .file(noPdf)
                        .with(csrf())
                        .param("modelName", "HVS 10.2")
                        .param("productType", "BATTERY")
                        .with(user("maker").roles("MANUFACTURER")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Datei ist kein lesbares PDF"));

        verify(datasheetUploadRepository, never()).save(any());
    }

    @Test
    void uploadDatasheet_returns400_whenModelNameIsMissing() throws Exception {
        mockMvc.perform(multipart("/api/models/datasheet")
                        .file(pdfFile())
                        .with(csrf())
                        .param("productType", "BATTERY")
                        .with(user("maker").roles("MANUFACTURER")))
                .andExpect(status().isBadRequest());

        verify(datasheetUploadRepository, never()).save(any());
    }

    @Test
    void uploadDatasheet_returns200WithMessage_whenAiFails() throws Exception {
        when(aiClient.suggest(anyString(), anyString(), anyList()))
                .thenThrow(new RuntimeException("KI nicht erreichbar"));

        mockMvc.perform(multipart("/api/models/datasheet")
                        .file(pdfFile())
                        .with(csrf())
                        .param("modelName", "HVS 10.2")
                        .param("productType", "BATTERY")
                        .with(user("maker").roles("MANUFACTURER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.suggestions").isEmpty())
                .andExpect(jsonPath("$.message")
                        .value("KI-Vorschläge nicht verfügbar, bitte Felder von Hand ausfüllen"));
    }

    @Test
    void uploadDatasheet_returns403_whenRecycler() throws Exception {
        mockMvc.perform(multipart("/api/models/datasheet")
                        .file(pdfFile())
                        .with(csrf())
                        .param("modelName", "HVS 10.2")
                        .param("productType", "BATTERY")
                        .with(user("recycler").roles("RECYCLER")))
                .andExpect(status().isForbidden());

        verify(aiClient, never()).suggest(anyString(), anyString(), anyList());
    }

    @Test
    void uploadDatasheet_returns401_whenNotLoggedIn() throws Exception {
        mockMvc.perform(multipart("/api/models/datasheet")
                        .file(pdfFile())
                        .with(csrf())
                        .param("modelName", "HVS 10.2")
                        .param("productType", "BATTERY"))
                .andExpect(status().isUnauthorized());
    }

    // Erzeugt ein PDF mit einer Seite und dem angegebenen Text
    private byte[] pdfWithText(String text) throws IOException {
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);
            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                content.beginText();
                content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                content.newLineAtOffset(50, 700);
                content.showText(text);
                content.endText();
            }
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            document.save(outputStream);
            return outputStream.toByteArray();
        }
    }
}