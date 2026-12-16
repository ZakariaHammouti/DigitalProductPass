package org.dpp.backend.aisuggestions;

import org.bson.types.Binary;
import org.dpp.backend.ai.AiClient;
import org.dpp.backend.template.*;
import org.dpp.backend.user.AppUser;
import org.dpp.backend.user.UserService;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class AiExtractionService {
    private final PdfTextService pdfTextService;
    private final AiClient aiClient;
    private final TemplateService templateService;
    private final ValidationService validationService;
    private final UserService userService;
    private final DatasheetUploadRepository datasheetUploadRepository;

    public AiExtractionService(PdfTextService pdfTextService, AiClient aiClient, TemplateService templateService, ValidationService validationService, UserService userService, DatasheetUploadRepository datasheetUploadRepository) {
        this.pdfTextService = pdfTextService;
        this.aiClient = aiClient;
        this.templateService = templateService;
        this.validationService = validationService;
        this.userService = userService;
        this.datasheetUploadRepository = datasheetUploadRepository;
    }

    public DatasheetSuggestionsDto extract(byte[] bytes,
                                           String fileName,
                                           String modelName,
                                           String productType,
                                           String username) {

        AppUser manufacturer = userService.getUserByUsername(username);
        String text = pdfTextService.extractText(bytes);
        ProductTemplate template = templateService.getTemplate(productType);

        List<TemplateField> modelFields = template.fields().stream()
                .filter(field -> field.level() == FieldLevel.MODEL)
                .toList();
        Map<String, Object> suggestions = new HashMap<>();
        String message = null;
        try {

            suggestions = aiClient.suggest(text, modelName, modelFields);
        } catch (RuntimeException rte) {
            message = "KI-Vorschläge nicht verfügbar, bitte Felder von Hand ausfüllen";
        }

        if (suggestions == null) suggestions = new HashMap<>();

        Map<String, List<String>> errors = validationService.validationTypes(template, FieldLevel.MODEL, suggestions);

        Map<String, Object> filteredSuggestions = new HashMap<>();

        for (Map.Entry<String, Object> entry : suggestions.entrySet()) {
            String fieldName = entry.getKey();
            Object value = entry.getValue();

            if (errors.containsKey(fieldName))
                continue;                          // unbekannt, falsche Ebene oder falscher Typ
            if (value == null || String.valueOf(value).isBlank())
                continue;       // leerer Vorschlag

            filteredSuggestions.put(fieldName, value);
        }

        if (filteredSuggestions.isEmpty() && message == null)
            message = "Keine Vorschläge im Datenblatt gefunden";

        DatasheetUpload datasheetUpload = DatasheetUpload.builder()
                .id(UUID.randomUUID().toString())
                .manufacturerId(manufacturer.id())
                .modelId(null)
                .fileName(fileName)
                .content(new Binary(bytes))
                .suggestions(filteredSuggestions)
                .createdAt(Instant.now())
                .build();

        datasheetUploadRepository.save(datasheetUpload);

        return new DatasheetSuggestionsDto(datasheetUpload.id(), filteredSuggestions, message);
    }
}
