import type {AppUser} from '../types/AppUser.ts'
import {accountStatusLabels, roleLabels, verificationLabels} from "../labels/labels.ts";
import {useState} from "react";
import axios from "axios";
import {PASSWORD_RULE} from "../utils/Validation.ts";


export default function ProfilPage({appUser}: { appUser: AppUser }) {

    const [currentPassword, setCurrentPassword] = useState<string>("")
    const [newPassword, setNewPassword] = useState<string>("")
    const [repeatPassword, setRepeatPassword] = useState<string>("")
    const [errorMessage, setErrorMessage] = useState<string>("")
    const [successMessage, setSuccessMessage] = useState<string>("")
    const [fieldErrors, setFieldErrors] = useState<Record<string, string[]>>({})

    async function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
        event.preventDefault()
        setErrorMessage("")
        setSuccessMessage("")
        setFieldErrors({})

        if (newPassword !== repeatPassword) {
            setErrorMessage("Passwörter stimmen nicht überein")
            return
        }

        if (!PASSWORD_RULE.test(newPassword)) {
            setFieldErrors({
                newPassword:
                    ["Passwort braucht mindestens 8 Zeichen, " +
                    "einen Groß- und einen Kleinbuchstaben, " +
                    "eine Ziffer und " +
                    "ein Sonderzeichen"]
            })
            return
        }

        try {
            await axios.put('/api/auth/password',
                {currentPassword, newPassword})
            setSuccessMessage("Passwort wurde geändert")
            setCurrentPassword("")
            setNewPassword("")
            setRepeatPassword("")
        } catch (error) {
            if (axios.isAxiosError(error)) {
                const backendErrors = error.response?.data?.errors
                if (backendErrors) {
                    setFieldErrors(backendErrors)
                } else {
                    setErrorMessage(error.response?.data?.detail ??
                        "Passwort konnte nicht geändert werden")
                }
            }
        }
    }

    return (
        <>
            <h1>dein Profil</h1>
            <h2>{appUser.username}</h2>
            <p>Benutzername: {appUser.username}</p>
            <p>E-Mail: {appUser.email ?? "–"}</p>
            <p>Firma: {appUser.company ?? "–"}</p>
            <p>Rolle: {roleLabels[appUser.role]}</p>
            <p>Kontostatus: {accountStatusLabels[appUser.accountStatus]}</p>
            <p>Verifizierung: {verificationLabels[appUser.verificationStatus]}</p>

            {appUser.role !== "ADMIN" &&
                <>
                    <h2>Passwort ändern</h2>
                    <form onSubmit={handleSubmit}>
                        <label>Aktuelles Passwort:
                            <input value={currentPassword} onChange={event => setCurrentPassword(event.target.value)}
                                   type="password"/>
                        </label>
                        {fieldErrors.currentPassword &&
                            <p style={{color: 'red'}}>{fieldErrors.currentPassword.join(" ")}</p>}
                        <label>Neues Passwort:
                            <input value={newPassword} onChange={event => setNewPassword(event.target.value)}
                                   type="password"/>
                        </label>
                        {fieldErrors.newPassword && <p style={{color: 'red'}}>{fieldErrors.newPassword.join(" ")}</p>}
                        <label>Neues Passwort wiederholen:
                            <input value={repeatPassword} onChange={event => setRepeatPassword(event.target.value)}
                                   type="password"/>
                        </label>
                        {errorMessage &&
                            <p style={{color: 'red'}}>{errorMessage}</p>
                        }

                        {successMessage &&
                            <p style={{color: 'blue'}}>{successMessage}</p>
                        }
                        <button type="submit">Passwort ändern</button>
                    </form>
                </>
            }
        </>
    )
}
