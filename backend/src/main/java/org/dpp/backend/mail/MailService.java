package org.dpp.backend.mail;

import lombok.extern.slf4j.Slf4j;
import org.dpp.backend.user.AppUser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.HtmlUtils;

@Slf4j
@Service
public class MailService {
    private final MailClient mailClient;
    private final String adminEmail;
    private final String publicBaseUrl;

    public MailService(MailClient mailClient,
                       @Value("${app.mail.admin-email}") String adminEmail,
                       @Value("${app.public-base-url}") String publicBaseUrl
    ) {
        this.adminEmail = adminEmail;
        this.publicBaseUrl = publicBaseUrl;
        this.mailClient = mailClient;
    }

    public void notifyAdminAboutApplication(AppUser user) {

        String role = switch (user.role()) {
            case MANUFACTURER -> "Hersteller";
            case RECYCLER -> "Recycler";
            case SECOND_LIFE -> "Aufbereiter/Umnutzer";
            default -> user.role().name();
        };

        String text = "Es gibt einen neuen Registrierungsantrag.\n\n"
                + "Firma: " + user.company() + "\n"
                + "Rolle: " + role + "\n\n"
                + "Antrag prüfen: " + publicBaseUrl + "/admin/applications";

        String html = "<p>Es gibt einen neuen Registrierungsantrag.</p>"
                + "<p>Firma: " + HtmlUtils.htmlEscape(user.company()) + "<br>"
                + "Rolle: " + role + "</p>"
                + "<p><a href=\"" + publicBaseUrl + "/admin/applications\">Antrag prüfen</a></p>";

        try {
            mailClient.send(adminEmail, "Neuer Registrierungsantrag", text, html);
        } catch (RestClientException e) {
            log.warn("E-Mail an den Admin konnte nicht gesendet werden: {}", e.getMessage());
        }
    }

    public void sendPasswordResetCode(AppUser user, String newCode) {

        String text = "Du hast ein neues Passwort angefordert.\n\n"
                + "Dein Code: " + newCode + "\n\n"
                + "Der Code gilt 15 Minuten.\n"
                + "Falls du das nicht warst, ignoriere diese E-Mail.";

        String html = "<p>Du hast ein neues Passwort angefordert.</p>"
                + "<p>Dein Code: <strong>" + newCode + "</strong></p>"
                + "<p>Der Code gilt 15 Minuten.<br>"
                + "Falls du das nicht warst, ignoriere diese E-Mail.</p>";

        String subject = "Code für dein neues Passwort";

        if (isEnglish()) {
            subject = "Code for your new password";
            text = "You requested a new password.\n\n"
                    + "Your code: " + newCode + "\n\n"
                    + "The code is valid for 15 minutes.\n"
                    + "If this wasn't you, please ignore this email.";
            html = "<p>You requested a new password.</p>"
                    + "<p>Your code: <strong>" + newCode + "</strong></p>"
                    + "<p>The code is valid for 15 minutes.<br>"
                    + "If this wasn't you, please ignore this email.</p>";
        }

        try {
            mailClient.send(user.email(), subject, text, html);
        } catch (RestClientException e) {
            log.warn("Code für neues Passwort konnte nicht gesendet werden: {}", e.getMessage());
        }
    }

    public void sendPasswordChangedInfo(AppUser user) {
        String text = "Dein Passwort wurde geändert.\n"
                + "Falls du das nicht warst, melde dich bitte sofort beim Betreiber.";

        String html = "<p>Dein Passwort wurde geändert.</p>"
                + "<p>Falls du das nicht warst, melde dich bitte sofort beim Betreiber.</p>";

        String subject = "Dein Passwort wurde geändert";

        if (isEnglish()) {
            subject = "Your password has been changed";
            text = "Your password has been changed.\n"
                    + "If this wasn't you, please contact the operator immediately.";
            html = "<p>Your password has been changed.</p>"
                    + "<p>If this wasn't you, please contact the operator immediately.</p>";
        }

        try {
            mailClient.send(user.email(), subject, text, html);
        } catch (RestClientException e) {
            log.warn("Info zur Passwortänderung konnte nicht gesendet werden: {}", e.getMessage());
        }
    }

    private boolean isEnglish() {
        return LocaleContextHolder.getLocale().getLanguage().equals("en");
    }
}
