package org.dpp.backend.mail;

import java.util.List;

public record MailRequest(
        MailAddress from,
        List<MailAddress> to,
        String subject,
        String text,
        String html
) {
}
