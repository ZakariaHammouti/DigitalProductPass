import {useState} from "react";
import axios from "axios";
import {PASSWORD_RULE} from "../utils/Validation.ts";
import {t} from "../types/translations.ts";

export default function ChangePasswordForm({onSuccess}: { onSuccess: () => void }) {

    const [currentPassword, setCurrentPassword] = useState<string>("");
    const [newPassword, setNewPassword] = useState<string>("");
    const [repeatPassword, setRepeatPassword] = useState<string>("");
    const [errorMessage, setErrorMessage] = useState<string>("");
    const [fieldErrors, setFieldErrors] = useState<Record<string, string[]>>({});

    async function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
        event.preventDefault();
        setErrorMessage("");
        setFieldErrors({});

        if (newPassword !== repeatPassword) {
            setErrorMessage("Passwörter stimmen nicht überein");
            return;
        }

        if (!PASSWORD_RULE.test(newPassword)) {
            setFieldErrors({
                newPassword:
                    ["Passwort braucht mindestens 8 Zeichen, " +
                    "einen Groß- und einen Kleinbuchstaben, " +
                    "eine Ziffer und " +
                    "ein Sonderzeichen"]
            });
            return;
        }

        try {
            await axios.put('/api/auth/password',
                {currentPassword, newPassword});
            setCurrentPassword("");
            setNewPassword("");
            setRepeatPassword("");
            onSuccess();
        } catch (error) {
            if (axios.isAxiosError(error)) {
                const backendErrors = error.response?.data?.errors;
                if (backendErrors) {
                    setFieldErrors(backendErrors);
                } else {
                    setErrorMessage(error.response?.data?.detail ??
                        "Passwort konnte nicht geändert werden");
                }
            }
        }
    }

    return (
        <>
            <form onSubmit={handleSubmit}>
                <label>{t("Aktuelles Passwort")}:
                    <input autoComplete="current-password" value={currentPassword}
                           onChange={event => setCurrentPassword(event.target.value)}
                           type="password"/>
                </label>
                {fieldErrors.currentPassword &&
                    <p style={{color: 'red'}}>{fieldErrors.currentPassword.map(message => t(message)).join(" ")}</p>}
                <label>{t("Neues Passwort")}:
                    <input autoComplete="new-password" value={newPassword}
                           onChange={event => setNewPassword(event.target.value)}
                           type="password"/>
                </label>
                {fieldErrors.newPassword && <p style={{color: 'red'}}>{fieldErrors.newPassword.map(message => t(message)).join(" ")}</p>}
                <label>{t("Neues Passwort wiederholen")}:
                    <input autoComplete="new-password" value={repeatPassword}
                           onChange={event => setRepeatPassword(event.target.value)}
                           type="password"/>
                </label>
                {errorMessage &&
                    <p style={{color: 'red'}}>{t(errorMessage)}</p>
                }

                <button type="submit">{t("Passwort ändern")}</button>
            </form>
        </>
    );
}
