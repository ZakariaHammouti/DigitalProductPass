import {Link} from "react-router";
import axios from "axios";
import {useState} from "react";
import type {CreateAuthority} from "../../types/CreateAuthority.ts";

import {validateAccount} from "../../utils/Validation.ts";
import {t} from "../../types/translations.ts";

export default function AuthorityCreatePage() {
    const [errorMessage, setErrorMessage] = useState<string>("");
    const [fieldErrors, setFieldErrors] = useState<Record<string, string[]>>({});
    const [userName, setUserName] = useState<string>("");
    const [password, setPassword] = useState<string>("");
    const [repeatPassword, setRepeatPassword] = useState<string>("");
    const [email, setEmail] = useState<string>("");
    const [company, setCompany] = useState<string>("");
    const [created, setCreated] = useState<boolean>(false);

    async function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
        event.preventDefault();
        setErrorMessage("");
        setFieldErrors({});

        const errors = validateAccount(userName, email, password, company, "Behördenname");
        if (password !== repeatPassword) {
            errors.repeatPassword = ["Passwörter stimmen nicht überein"];
        }
        if (Object.keys(errors).length > 0) {
            setFieldErrors(errors);
            return;
        }

        const newUser: CreateAuthority = {
            username: userName,
            password,
            email,
            company
        };

        try {
            await axios.post('/api/admin/authorities', newUser);
            setCreated(true);
        } catch (error) {
            if (axios.isAxiosError(error)) {
                const backendErrors = error.response?.data?.errors;
                if (backendErrors) {
                    setFieldErrors(backendErrors);
                } else {
                    setErrorMessage(error.response?.data?.detail ?? "Fehler beim Anlegen der Behörde");
                }
            }
        }
    }

    if (created) {
        return (
            <>
                <h2>{t("Behörde-Konto für {name} angelegt").replace("{name}", company)}</h2>
                <p>{t("Anmelden ist ab jetzt möglich")}</p>
                <Link to="/admin">{t("Zur Admin-Seite")}</Link>
            </>
        );
    }

    return (
        <>
            <h1>{t("Behörde anlegen")}</h1>
            {errorMessage && <p style={{color: 'red'}}>{t(errorMessage)}</p>}

            <form noValidate className={"authority-registration-form"} onSubmit={handleSubmit}>
                <label>
                    {t("Benutzername")}
                    <input required autoComplete="off" value={userName}
                           onChange={event => setUserName(event.target.value)}/>
                </label>
                {fieldErrors.username &&
                    <p style={{color: 'red'}}>{fieldErrors.username.map(message => t(message)).join(" ")}</p>}

                <label>
                    {t("Passwort")}
                    <input required autoComplete="new-password" value={password}
                           onChange={event => setPassword(event.target.value)}
                           type="password"/>
                </label>
                {fieldErrors.password &&
                    <p style={{color: 'red'}}>{fieldErrors.password.map(message => t(message)).join(" ")}</p>}

                <label>
                    {t("Passwort wiederholen")}
                    <input required autoComplete="new-password" value={repeatPassword}
                           onChange={event => setRepeatPassword(event.target.value)}
                           type="password"/>
                </label>
                {fieldErrors.repeatPassword &&
                    <p style={{color: 'red'}}>{fieldErrors.repeatPassword.map(message => t(message)).join(" ")}</p>}

                <label>
                    {t("E-Mail")}
                    <input required autoComplete="off" value={email} onChange={event => setEmail(event.target.value)}
                           type="email"/>
                </label>
                {fieldErrors.email &&
                    <p style={{color: 'red'}}>{fieldErrors.email.map(message => t(message)).join(" ")}</p>}

                <label>
                    {t("Behördenname")}
                    <input required autoComplete="off" value={company}
                           onChange={event => setCompany(event.target.value)}/>
                </label>
                {fieldErrors.company &&
                    <p style={{color: 'red'}}>{fieldErrors.company.map(message => t(message)).join(" ")}</p>}

                <button type="submit">{t("Anlegen")}</button>
                <Link to="/admin">{t("Abbrechen")}</Link>
            </form>
        </>
    );
}
