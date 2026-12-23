package org.dpp.backend.exceptions;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class GlobalExceptionHandlerTest {

    @Test
    void handleException_includesDetails_whenShowDetailsIsTrue() {
        // given
        GlobalExceptionHandler handler = new GlobalExceptionHandler(true);

        // when
        ProblemDetail problem = handler.handleException(new RuntimeException("Testfehler"));

        // then
        assertThat(problem.getStatus()).isEqualTo(500);
        assertThat(problem.getDetail()).isEqualTo("Es ist ein Fehler aufgetreten. Bitte versuche es später erneut.");
        assertThat(problem.getProperties())
                .containsKey("timestamp")
                .containsEntry("exception", "java.lang.RuntimeException")
                .containsEntry("message", "Testfehler");
    }

    @Test
    void handleException_hidesDetails_whenShowDetailsIsFalse() {
        // given
        GlobalExceptionHandler handler = new GlobalExceptionHandler(false);

        // when
        ProblemDetail problem = handler.handleException(new RuntimeException("Testfehler"));

        // then
        assertThat(problem.getStatus()).isEqualTo(500);
        assertThat(problem.getProperties())
                .containsKey("timestamp")
                .doesNotContainKeys("exception", "message");
    }

    @Test
    void handleMaxUploadSizeExceeded_returns413WithGermanMessage() {
        // given
        GlobalExceptionHandler handler = new GlobalExceptionHandler(false);
        MaxUploadSizeExceededException exception = new MaxUploadSizeExceededException(5 * 1024 * 1024);

        // when
        ResponseEntity<Object> response = handler.handleMaxUploadSizeExceededException(
                exception, new HttpHeaders(), HttpStatus.CONTENT_TOO_LARGE, mock(WebRequest.class));

        // then
        assertThat(response).isNotNull();
        assertThat(response.getStatusCode().value()).isEqualTo(413);
        ProblemDetail problem = (ProblemDetail) response.getBody();
        assertThat(problem).isNotNull();
        assertThat(problem.getDetail()).isEqualTo("Datei zu groß (max. 5 MB)");
    }

    @Test
    void handleDuplicateKeyException_returns409WithGermanMessage() {
        // given
        GlobalExceptionHandler handler = new GlobalExceptionHandler(false);

        // when
        ProblemDetail problem = handler.handleDuplicateKeyException();

        // then
        assertThat(problem.getStatus()).isEqualTo(409);
        assertThat(problem.getDetail()).isEqualTo("Eintrag existiert bereits");
    }
}
