export const PASSWORD_RULE = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[^A-Za-z0-9]).{8,}$/;
export const EMAIL_RULE = /^[^\s@]+@[^\s@]+$/;

export function validateAccount(username: string, email: string, password: string,
                                company: string, companyLabel: string): Record<string, string[]> {

    const errors: Record<string, string[]> = {};

    if (username.trim() === "") {
        errors.username = ["Benutzername darf nicht leer sein"];
    }

    if (email.trim() === "") {
        errors.email = ["E-Mail darf nicht leer sein"];
    } else if (!EMAIL_RULE.test(email)) {
        errors.email = ["E-Mail-Adresse ist ungültig"];
    }

    if (password === "") {
        errors.password = ["Passwort darf nicht leer sein"];
    } else if (new TextEncoder().encode(password).length > 72) {
        errors.password = ["Passwort ist zu lang"];
    } else if (!PASSWORD_RULE.test(password)) {
        errors.password = ["Passwort braucht mindestens 8 Zeichen, einen Groß- und einen Kleinbuchstaben, eine Ziffer und ein Sonderzeichen"];
    }

    if (company.trim() === "") {
        errors.company = [`${companyLabel} darf nicht leer sein`];
    }

    return errors;
}
