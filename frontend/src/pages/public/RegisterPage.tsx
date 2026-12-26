import {Link} from "react-router";
import axios from "axios";
import {useState} from "react";
import type {RegisterUser} from "../../types/RegisterUser.ts";
import {validateAccount} from "../../utils/Validation.ts";
import {t} from "../../types/translations.ts";

export default function RegisterPage() {

    const [errorMessage, setErrorMessage] = useState<string>("");
    const [userName, setUserName] = useState<string>("");
    const [password, setPassword] = useState<string>("");
    const [repeatPassword, setRepeatPassword] = useState<string>("");
    const [email, setEmail] = useState<string>("");
    const [company, setCompany] = useState<string>("");
    const [role, setRole] = useState<RegisterUser['role'] | "">("");
    const [vatId, setVatId] = useState<string>("");
    const [commercialRegisterNumber, setCommercialRegisterNumber] = useState<string>("");
    const [registerCourt, setRegisterCourt] = useState<string>("");
    const [earNumber, setEarNumber] = useState<string>("");
    const [registered, setRegistered] = useState<boolean>(false);
    const [fieldErrors, setFieldErrors] = useState<Record<string, string[]>>({});

    async function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
        event.preventDefault();
        setErrorMessage("");
        setFieldErrors({});

        const errors = validateAccount(userName, email, password, company, "Firma");
        if (password !== repeatPassword) {
            errors.repeatPassword = ["Passwörter stimmen nicht überein"];
        }

        if (Object.keys(errors).length > 0 || role === "") {
            if (role === "") {
                errors.role = ["Bitte eine Rolle wählen"];
            }
            setFieldErrors(errors);
            return;
        }

        const newUser: RegisterUser = {
            username: userName,
            password,
            email,
            company,
            role,
            vatId,
            commercialRegisterNumber,
            registerCourt,
            earNumber: role === 'MANUFACTURER' ? earNumber : undefined
        };

        try {
            await axios.post('/api/auth/register', newUser);
            setRegistered(true);
        } catch (error) {
            if (axios.isAxiosError(error)) {
                const backendErrors = error.response?.data?.errors;
                if (backendErrors) {
                    setFieldErrors(backendErrors);
                } else {
                    setErrorMessage(error.response?.data?.detail ?? "Fehler beim Registrieren");
                }
            }
        }
    }

    if (registered) {
        return (
            <>
                <h2>{t("Antrag eingegangen")}</h2>
                <p>{t("Dein Antrag wird geprüft. Sobald ein Admin ihn freigibt, kannst du dich anmelden.")}</p>
                <Link to="/">{t("Zur Startseite")}</Link>
            </>
        );
    }

    return (
        <>
            <h1>{t("Registrieren")}</h1>
            {errorMessage && <p style={{color: 'red'}}>{t(errorMessage)}</p>}
            <form noValidate className={"registration-form"} onSubmit={handleSubmit}>
                <label>
                    {t("Benutzername")}
                    <input required autoComplete="username" value={userName}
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
                    <input required autoComplete="email" value={email}
                           onChange={event => setEmail(event.target.value)} type="email"/>
                </label>
                {fieldErrors.email &&
                    <p style={{color: 'red'}}>{fieldErrors.email.map(message => t(message)).join(" ")}</p>}

                <label>
                    {t("Firma")}
                    <input required autoComplete="organization" value={company}
                           onChange={event => setCompany(event.target.value)}/>
                </label>
                {fieldErrors.company &&
                    <p style={{color: 'red'}}>{fieldErrors.company.map(message => t(message)).join(" ")}</p>}
                <label>
                    {t("USt-IdNr.")}
                    <input required autoComplete="off" value={vatId}
                           onChange={event => setVatId(event.target.value.toUpperCase().replace(/\s/g, ""))}/>
                </label>
                {fieldErrors.vatId &&
                    <p style={{color: 'red'}}>{fieldErrors.vatId.map(message => t(message)).join(" ")}</p>}
                <label>
                    {t("Handelsregisternummer")}
                    <input required autoComplete="off" value={commercialRegisterNumber}
                           onChange={event => setCommercialRegisterNumber(event.target.value)}/>
                </label>
                {fieldErrors.commercialRegisterNumber &&
                    <p style={{color: 'red'}}>{fieldErrors.commercialRegisterNumber.map(message => t(message)).join(" ")}</p>}
                <label>
                    {t("Registergericht")}
                    <input required autoComplete="off" value={registerCourt}
                           onChange={event => setRegisterCourt(event.target.value)}/>
                </label>
                {fieldErrors.registerCourt &&
                    <p style={{color: 'red'}}>{fieldErrors.registerCourt.map(message => t(message)).join(" ")}</p>}

                <label>
                    {t("Rolle")}
                    <select value={role} onChange={event =>
                        setRole(event.target.value as RegisterUser['role'])}>
                        <option value="" disabled>{t("Bitte Rolle wählen")}</option>
                        <option value="MANUFACTURER">{t("Hersteller")}</option>
                        <option value="RECYCLER">Recycler</option>
                        <option value="SECOND_LIFE">{t("Aufbereiter/Umnutzer")}</option>
                    </select>
                </label>
                {fieldErrors.role &&
                    <p style={{color: 'red'}}>{fieldErrors.role.map(message => t(message)).join(" ")}</p>}

                {role === 'MANUFACTURER' && (
                    <label>
                        {t("EAR-Nummer")}
                        <input required autoComplete="off" value={earNumber}
                               onChange={event => setEarNumber(event.target.value)}/>
                    </label>
                )}

                <button type="submit">{t("Registrieren")}</button>
                <Link to="/">{t("Abbrechen")}</Link>
            </form>
        </>
    );
}
