import {Link} from "react-router";
import {useEffect, useState} from "react";
import axios from "axios";
import {PASSWORD_RULE} from "../../utils/Validation.ts";
import {t} from "../../types/translations.ts";

export default function ForgotPasswordPage() {

    const [resetCode, setResetCode] = useState<string>("");
    const [email, setMail] = useState<string>("");
    const [newPassword, setNewPassword] = useState<string>("");
    const [repeatPassword, setRepeatPassword] = useState<string>("");
    const [errorMessage, setErrorMessage] = useState<string>("");
    const [fieldErrors, setFieldErrors] = useState<Record<string, string[]>>({});
    const [step, setStep] = useState<'REQUEST' | 'RESET' | 'DONE'>('REQUEST');
    const [resetAllowed, setResetAllowed] = useState<boolean>(false);

    useEffect(() => {
        if (step !== 'RESET' || resetAllowed) return;

        const timer = setTimeout(() => setResetAllowed(true), 60_000);
        return () => clearTimeout(timer);
    }, [step, resetAllowed]);

    async function handleSubmitRequest(event: React.FormEvent<HTMLFormElement>) {
        event.preventDefault();
        await requestCode();
    }

    async function requestCode() {
        setErrorMessage("");
        try {
            await axios.post('/api/auth/forgot-password', {
                email: email
            });
            setStep('RESET');
            setResetAllowed(false);
        } catch (error) {
            if (axios.isAxiosError(error)) {
                setErrorMessage(error.response?.data?.detail ?? "Fehler beim Passwort anfordern");
            }
        }
        setResetAllowed(false);
    }

    async function handleSubmitReset(event: React.FormEvent<HTMLFormElement>) {
        event.preventDefault();
        setErrorMessage("");
        setFieldErrors({});

        if (newPassword !== repeatPassword) {
            setErrorMessage("Passwörter stimmen nicht überein");
            return;
        }

        if (!PASSWORD_RULE.test(newPassword)) {
            setFieldErrors({
                newPassword: ["Passwort braucht mindestens 8 Zeichen, " +
                "einen Groß- und einen Kleinbuchstaben, " +
                "eine Ziffer und ein Sonderzeichen"]
            });
            return;
        }

        try {
            await axios.post('/api/auth/reset-password', {
                email: email,
                code: resetCode,
                newPassword: newPassword
            });
            setStep('DONE');
        } catch (error) {
            if (axios.isAxiosError(error)) {
                const backendErrors = error.response?.data?.errors;
                if (backendErrors) {
                    setFieldErrors(backendErrors);
                } else {
                    setErrorMessage(error.response?.data?.detail ?? "Fehler beim Zurücksetzen des Passwortes");
                }
            }
        }
    }

    return (<>
            <h1>{t("Passwort vergessen")}</h1>
            {step === 'REQUEST' &&
                <form onSubmit={handleSubmitRequest}>
                    <label>{t("E-Mail")}
                        <input autoComplete="email" type="email"
                               value={email}
                               onChange={e => setMail(e.target.value)}
                               required/>
                    </label>
                    <button type="submit">{t("Code anfordern")}</button>
                </form>
            }
            {step === 'RESET' && (
                <form onSubmit={handleSubmitReset}>
                    <p>{t("Falls ein Konto existiert, wurde ein Code gesendet. Er gilt 15 Minuten.")}</p>
                    <label>Code
                        <input autoComplete="one-time-code" type="text"
                               value={resetCode}
                               onChange={e => setResetCode(e.target.value)}
                               required/>
                    </label>
                    <label>{t("Neues Passwort")}
                        <input autoComplete="new-password" type="password"
                               value={newPassword}
                               onChange={e => setNewPassword(e.target.value)}
                               required/>
                    </label>
                    {fieldErrors.newPassword &&
                        <p style={{color: 'red'}}>{fieldErrors.newPassword.map(message => t(message)).join(" ")}</p>}

                    <label>{t("Neues Passwort wiederholen")}
                        <input autoComplete="new-password" type="password"
                               value={repeatPassword}
                               onChange={e => setRepeatPassword(e.target.value)}
                               required/>
                    </label>

                    <button type="submit">{t("Passwort speichern")}</button>
                    <button type="button" disabled={!resetAllowed} onClick={requestCode}>
                        {t("Neuen Code anfordern")}
                    </button>
                </form>
            )}
            {errorMessage && <p style={{color: 'red'}}>{t(errorMessage)}</p>}

            {
                step === 'DONE' && (
                    <>
                        <p>{t("Passwort geändert. Du kannst dich jetzt anmelden.")}</p>
                        <Link to="/login">{t("Zurück zur Anmeldeseite")}</Link>
                    </>
                )
            }
        </>
    );
}
