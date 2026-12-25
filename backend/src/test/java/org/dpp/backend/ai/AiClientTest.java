package org.dpp.backend.ai;

import org.dpp.backend.template.FieldLevel;
import org.dpp.backend.template.FieldType;
import org.dpp.backend.template.TemplateField;
import org.dpp.backend.template.Visibility;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class AiClientTest {

    private static final String BASE_URL = "http://ai.test";
    private static final List<TemplateField> FIELDS = List.of(
            new TemplateField("chemistry", FieldType.TEXT, true, FieldLevel.MODEL,
                    "Batteriechemie", List.of(Visibility.PUBLIC), null, null));

    @Test
    void suggest_throwsException_whenApiKeyIsBlank() {
        AiClient aiClient = new AiClient(RestClient.builder(), BASE_URL, "test-model", "");

        assertThatThrownBy(() -> aiClient.suggest("Datenblatt-Text", "Modell X", FIELDS))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("KI nicht konfiguriert");
    }

    @Test
    void suggest_returnsSuggestions_fromAiResponse() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        AiClient aiClient = new AiClient(builder, BASE_URL, "test-model", "test-key");

        server.expect(requestTo(BASE_URL + "/chat/completions"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer test-key"))
                .andRespond(withSuccess("""
                        {
                          "choices": [
                            { "message": { "role": "assistant", "content": "{\\"chemistry\\": \\"LFP\\"}" } }
                          ]
                        }
                        """, MediaType.APPLICATION_JSON));

        Map<String, Object> result = aiClient.suggest("Datenblatt-Text", "Modell X", FIELDS);

        assertThat(result).containsEntry("chemistry", "LFP");
        server.verify();
    }

    @ParameterizedTest
    @ValueSource(strings = {"null", "{}", "{\"choices\": []}"})
    void suggest_throwsException_whenResponseHasNoChoices(String responseBody) {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        AiClient aiClient = new AiClient(builder, BASE_URL, "test-model", "test-key");
        server.expect(requestTo(BASE_URL + "/chat/completions"))
                .andRespond(withSuccess(responseBody, MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> aiClient.suggest("Datenblatt-Text", "Modell X", FIELDS))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("KI hat keine Antwort geliefert");
    }
}
