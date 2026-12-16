package org.dpp.backend.aisuggestions;

import org.dpp.backend.ai.AiClient;
import org.dpp.backend.exceptions.InvalidPdfException;
import org.dpp.backend.template.FieldLevel;
import org.dpp.backend.template.TemplateService;
import org.dpp.backend.template.ValidationService;
import org.dpp.backend.user.AccountStatus;
import org.dpp.backend.user.AppUser;
import org.dpp.backend.user.Role;
import org.dpp.backend.user.UserRepository;
import org.dpp.backend.user.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AiExtractionServiceTest {

    private static final byte[] PDF = "pdf-bytes".getBytes();
    private static final String TEXT = "Datenblatt-Text";

    private final PdfTextService pdfTextService = mock(PdfTextService.class);
    private final AiClient aiClient = mock(AiClient.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final DatasheetUploadRepository datasheetUploadRepository = mock(DatasheetUploadRepository.class);

    private final AiExtractionService aiExtractionService = new AiExtractionService(
            pdfTextService, aiClient, new TemplateService(), new ValidationService(),
            new UserService(userRepository), datasheetUploadRepository);

    @BeforeEach
    void manufacturerAndPdfExist() {
        AppUser maker = AppUser.builder()
                .id("u1")
                .username("maker")
                .company("VoltNova GmbH")
                .role(Role.MANUFACTURER)
                .accountStatus(AccountStatus.ACTIVE)
                .build();
        when(userRepository.findByUsername("maker")).thenReturn(Optional.of(maker));
        when(pdfTextService.extractText(PDF)).thenReturn(TEXT);
    }

    private DatasheetSuggestionsDto extract() {
        return aiExtractionService.extract(PDF, "datenblatt.pdf", "HVS 10.2", "BATTERY", "maker");
    }

    private void aiReturns(Map<String, Object> suggestions) {
        when(aiClient.suggest(anyString(), anyString(), anyList())).thenReturn(suggestions);
    }

    @Test
    void extract_returnsValidModelSuggestions_withoutMessage() {
        aiReturns(Map.of("chemistry", "LFP", "capacityKWh", 75));

        DatasheetSuggestionsDto result = extract();

        assertThat(result.suggestions()).isEqualTo(Map.of("chemistry", "LFP", "capacityKWh", 75));
        assertThat(result.message()).isNull();
        assertThat(result.uploadId()).isNotNull();
    }

    @Test
    void extract_passesTextModelNameAndOnlyModelFieldsToAi() {
        aiReturns(Map.of("chemistry", "LFP"));

        extract();

        verify(aiClient).suggest(eq(TEXT), eq("HVS 10.2"), argThat(fields ->
                fields.size() == 7 && fields.stream().allMatch(field -> field.level() == FieldLevel.MODEL)));
    }

    @Test
    void extract_removesUnknownField() {
        aiReturns(Map.of("chemistry", "LFP", "voltage", 400));

        DatasheetSuggestionsDto result = extract();

        assertThat(result.suggestions()).containsOnlyKeys("chemistry");
    }

    @Test
    void extract_removesItemField() {
        aiReturns(Map.of("chemistry", "LFP", "manufacturingPlace", "Stuttgart"));

        DatasheetSuggestionsDto result = extract();

        assertThat(result.suggestions()).containsOnlyKeys("chemistry");
    }

    @Test
    void extract_removesValueWithWrongType() {
        aiReturns(Map.of("chemistry", "LFP", "capacityKWh", "viel"));

        DatasheetSuggestionsDto result = extract();

        assertThat(result.suggestions()).containsOnlyKeys("chemistry");
    }

    @Test
    void extract_removesEmptyValues() {
        Map<String, Object> suggestions = new HashMap<>();
        suggestions.put("chemistry", "LFP");
        suggestions.put("capacityKWh", null);
        suggestions.put("safetyInstructions", "   ");
        aiReturns(suggestions);

        DatasheetSuggestionsDto result = extract();

        assertThat(result.suggestions()).containsOnlyKeys("chemistry");
    }

    @Test
    void extract_returnsNoSuggestionsAndMessage_whenAiFails() {
        when(aiClient.suggest(anyString(), anyString(), anyList()))
                .thenThrow(new RuntimeException("KI nicht erreichbar"));

        DatasheetSuggestionsDto result = extract();

        assertThat(result.suggestions()).isEmpty();
        assertThat(result.message()).isEqualTo("KI-Vorschläge nicht verfügbar, bitte Felder von Hand ausfüllen");
    }

    @Test
    void extract_returnsNoSuggestionsAndMessage_whenAiReturnsNull() {
        aiReturns(null);

        DatasheetSuggestionsDto result = extract();

        assertThat(result.suggestions()).isEmpty();
        assertThat(result.message()).isEqualTo("Keine Vorschläge im Datenblatt gefunden");
    }

    @Test
    void extract_returnsMessage_whenNoSuggestionIsUsable() {
        aiReturns(Map.of("voltage", 400, "manufacturingPlace", "Stuttgart"));

        DatasheetSuggestionsDto result = extract();

        assertThat(result.suggestions()).isEmpty();
        assertThat(result.message()).isEqualTo("Keine Vorschläge im Datenblatt gefunden");
    }

    @Test
    void extract_savesUploadWithFileAndFilteredSuggestions() {
        aiReturns(Map.of("chemistry", "LFP", "voltage", 400));

        DatasheetSuggestionsDto result = extract();

        ArgumentCaptor<DatasheetUpload> captor = ArgumentCaptor.forClass(DatasheetUpload.class);
        verify(datasheetUploadRepository).save(captor.capture());
        DatasheetUpload saved = captor.getValue();

        assertThat(saved.id()).isEqualTo(result.uploadId());
        assertThat(saved.manufacturerId()).isEqualTo("u1");
        assertThat(saved.modelId()).isNull();
        assertThat(saved.fileName()).isEqualTo("datenblatt.pdf");
        assertThat(saved.content().getData()).isEqualTo(PDF);
        assertThat(saved.suggestions()).isEqualTo(Map.of("chemistry", "LFP"));
        assertThat(saved.createdAt()).isNotNull();
    }

    @Test
    void extract_savesUpload_evenWhenAiFails() {
        when(aiClient.suggest(anyString(), anyString(), anyList()))
                .thenThrow(new RuntimeException("KI nicht erreichbar"));

        extract();

        verify(datasheetUploadRepository).save(any(DatasheetUpload.class));
    }

    @Test
    void extract_throws_andSavesNothing_whenFileIsNoPdf() {
        when(pdfTextService.extractText(PDF)).thenThrow(new InvalidPdfException());

        assertThatThrownBy(this::extract).isInstanceOf(InvalidPdfException.class);

        verify(aiClient, never()).suggest(anyString(), anyString(), anyList());
        verify(datasheetUploadRepository, never()).save(any());
    }
}