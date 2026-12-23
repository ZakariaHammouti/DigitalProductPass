package org.dpp.backend.ai;


import org.dpp.backend.template.TemplateField;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class AiClient {

    private final RestClient restClient;
    private final String model;
    private final String aiApiKey;

    public AiClient(RestClient.Builder restClientBuilder,
                    @Value("${app.ai.base-url}") String baseUrl,
                    @Value("${app.ai.model}") String model,
                    @Value("${app.ai-api-key}") String aiApiKey) {

        this.restClient = restClientBuilder
                .baseUrl(baseUrl)
                .defaultHeader("Authorization", "Bearer " + aiApiKey)
                .build();
        this.model = model;
        this.aiApiKey = aiApiKey;
    }

    public Map<String, Object> suggest(String text, String modelName, List<TemplateField> fields) {

        if (aiApiKey.isBlank()) {
            throw new IllegalStateException("KI nicht konfiguriert");
        }

        String fieldList = fields.stream()
                .map(field -> "- " + field.name()
                        + " (" + field.label() + ", "
                        + field.type() + ")")
                .collect(Collectors.joining("\n"));

        String prompt = "Du liest Werte aus einem Batterie-Datenblatt für das Modell " + modelName + ".\n" +
                "Antworte nur mit einem JSON-Objekt. Verwende als Schlüssel genau diese Feldnamen:\n" +
                fieldList + "\n" +
                "Übernimm nur Werte, die im Text stehen. Erfinde nichts.\n" +
                "Lass Felder weg, die nicht im Text stehen.\n" +
                "NUMBER-Felder als Zahl ohne Einheit, alle anderen als Text.\n" +
                "Schreibe alle Texte auf Deutsch, auch wenn das Datenblatt in einer anderen Sprache ist.\n" +
                "Sicherheitshinweise sind nur Handlungsanweisungen (z. B. Lagerung, Transport, Umgang); " +
                "Normen und Zertifikate gehören nicht dazu.\n" +
                "Beschreibt das Datenblatt mehrere Varianten, nimm nur die Werte für " + modelName + ".";

        List<OpenAiMessages> messages = List.of(
                new OpenAiMessages("system",
                        prompt),
                new OpenAiMessages("user", text)
        );

        OpenAiRequest request = new OpenAiRequest(model, messages, Map.of("type", "json_object"));

        OpenAiResponse response = restClient.post()
                .uri("/chat/completions").
                body(request).
                retrieve().
                body(OpenAiResponse.class);

        if (response == null || response.choices() == null || response.choices().isEmpty()) {
            throw new IllegalStateException("KI hat keine Antwort geliefert");
        }

        String content = response.choices()
                .getFirst()
                .message()
                .content()
                .trim();

        return new ObjectMapper().readValue(content, new TypeReference<>() {
        });
    }
}
