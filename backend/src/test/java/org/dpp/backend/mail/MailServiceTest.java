package org.dpp.backend.mail;

import org.dpp.backend.user.AppUser;
import org.dpp.backend.user.Role;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.web.client.RestClientException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class MailServiceTest {

    private final MailClient mailClient = mock(MailClient.class);
    private final MailService mailService =
            new MailService(mailClient, "admin@batteriepass.test", "http://localhost:5173");

    private final AppUser manufacturer = AppUser.builder()
            .username("firma")
            .email("firma@test.de")
            .company("Test GmbH")
            .role(Role.MANUFACTURER)
            .build();

    @Test
    void notifyAdminAboutApplication_sendsCompanyRoleAndLink() {
        mailService.notifyAdminAboutApplication(manufacturer);

        ArgumentCaptor<String> text = ArgumentCaptor.forClass(String.class);
        verify(mailClient).send(eq("admin@batteriepass.test"),
                eq("Neuer Registrierungsantrag"), text.capture(), any());

        assertThat(text.getValue())
                .contains("Firma: Test GmbH")
                .contains("Rolle: Hersteller")
                .contains("http://localhost:5173/admin/applications")
                .doesNotContain("firma@test.de");
    }

    @Test
    void notifyAdminAboutApplication_doesNotThrow_whenMailFails() {
        doThrow(new RestClientException("Mailtrap nicht erreichbar"))
                .when(mailClient).send(any(), any(), any(), any());

        assertThatCode(() -> mailService.notifyAdminAboutApplication(manufacturer))
                .doesNotThrowAnyException();
    }

    @Test
    void sendPasswordResetCode_sendsCodeToUser() {
        mailService.sendPasswordResetCode(manufacturer, "K7MPX4RA");

        verify(mailClient).send(eq("firma@test.de"), eq("Code für dein neues Passwort"),
                contains("K7MPX4RA"), contains("K7MPX4RA"));
    }

    @Test
    void sendPasswordChangedInfo_sendsInfoToUser() {
        mailService.sendPasswordChangedInfo(manufacturer);

        verify(mailClient).send(eq("firma@test.de"), eq("Dein Passwort wurde geändert"),
                any(), any());
    }
}