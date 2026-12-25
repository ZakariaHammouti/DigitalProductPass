import {useState} from "react";
import axios from "axios";
import type {AppUser} from '../../types/AppUser.ts';
import {Link} from "react-router";
import {t} from "../../types/translations.ts";

type LoginPageProps = { setAppUser: (user: AppUser) => void }

export default function LoginPage({setAppUser}: LoginPageProps) {

    const [userName, setUserName] = useState<string>("");
    const [password, setPassword] = useState<string>("");
    const [errorMessage, setErrorMessage] = useState<string>("");
    const [pending, setPending] = useState<boolean>(false);
    const [activationCode, setActivationCode] = useState<string>("");

    async function login() {
        setErrorMessage("");
        try {
            const response = await axios.post('/api/auth/login', {
                username: userName,
                password: password
            });
            setAppUser(response.data);
        } catch (error) {
            if (axios.isAxiosError(error)) {
                setErrorMessage(error.response?.data?.detail ?? "Fehler beim Login");
                // Konto wartet → Feld „Aktivierungscode“ zeigen
                setPending(error.response?.data?.pending === true);
            }
        }
    }

    async function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
        event.preventDefault();
        await login();
    }

    async function handleActivate(event: React.FormEvent<HTMLFormElement>) {
        event.preventDefault();
        setErrorMessage("");
        try {
            await axios.post('/api/auth/activate', {
                username: userName,
                password: password,
                activationCode: activationCode.toUpperCase().trim()
            });
            // Konto ist jetzt aktiv, direkt anmelden
            setPending(false);
            await login();
        } catch (error) {
            if (axios.isAxiosError(error)) {
                setErrorMessage(error.response?.data?.detail ?? "Aktivierung fehlgeschlagen");
            }
        }
    }

    return (
        <>
            <h1>{t("Anmelden")}</h1>

            {errorMessage &&
                <p style={{color: 'red'}}>{t(errorMessage)}</p>
            }

            <form onSubmit={handleSubmit}>
                <label>{t("Benutzername")}:
                    <input autoComplete="username" value={userName}
                           onChange={event => setUserName(event.target.value)}/>
                </label>
                <label>{t("Passwort")}:
                    <input autoComplete="current-password" value={password}
                           onChange={event => setPassword(event.target.value)}
                           type="password"/>
                </label>
                <button type="submit">Login</button>
            </form>

            {pending && (
                <form onSubmit={handleActivate}>
                    <p>{t("Du hast einen Aktivierungscode per Brief erhalten? Gib ihn hier ein.")}</p>
                    <label>{t("Aktivierungscode")}:
                        <input autoComplete="one-time-code" value={activationCode}
                               onChange={event => setActivationCode(event.target.value)}/>
                    </label>
                    <button type="submit">{t("Konto aktivieren")}</button>
                </form>
            )}
            <Link to="/forgot-password">{t("Passwort vergessen?")}</Link>
            <Link to="/">{t("Zurück zur Startseite")}</Link>
        </>
    );
}
