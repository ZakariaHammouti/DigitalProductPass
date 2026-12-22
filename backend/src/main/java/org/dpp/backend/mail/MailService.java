package org.dpp.backend.mail;

import lombok.extern.slf4j.Slf4j;
import org.dpp.backend.user.AppUser;
import org.dpp.backend.user.Role;
import org.springframework.beans.factory.annotation.Value;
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

        String role = user.role() == Role.MANUFACTURER ? "Hersteller" : "Recycler";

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

        try {
            mailClient.send(user.email(), "Code für dein neues Passwort", text, html);
        } catch (RestClientException e) {
            log.warn("Code für neues Passwort konnte nicht gesendet werden: {}", e.getMessage());
        }
    }

    public void sendPasswordChangedInfo(AppUser user) {
        String text = "Dein Passwort wurde geändert.\n"
                + "Falls du das nicht warst, melde dich bitte sofort beim Betreiber.";

        String html = "<p>Dein Passwort wurde geändert.</p>"
                + "<p>Falls du das nicht warst, melde dich bitte sofort beim Betreiber.</p>";

        try {
            mailClient.send(user.email(), "Dein Passwort wurde geändert", text, html);
        } catch (RestClientException e) {
            log.warn("Info zur Passwortänderung konnte nicht gesendet werden: {}", e.getMessage());
        }
    }
}
