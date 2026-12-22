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
            mailClient.send(adminEmail, "Neuer Registrierungsantrag",text, html);
        } catch (RestClientException e) {
            log.warn("E-Mail an den Admin konnte nicht gesendet werden: {}", e.getMessage());
        }
    }
}
