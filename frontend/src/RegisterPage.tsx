import {Link} from "react-router";
import axios from "axios";
import {useState} from "react";
import type {RegisterUser} from "./RegisterUser.ts";

export default function RegisterPage() {

    const [errorMessage, setErrorMessage] = useState<string>("")
    const [userName, setUserName] = useState<string>("")
    const [password, setPassword] = useState<string>("")
    const [email, setEmail] = useState<string>("")
    const [company, setCompany] = useState<string>("")
    const [role, setRole] = useState<RegisterUser['role'] | "">("")
    const [registered, setRegistered] = useState<boolean>(false)
    const [fieldErrors, setFieldErrors] = useState<Record<string, string[]>>({})

    const PASSWORD_RULE = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[^A-Za-z0-9]).{8,}$/
    const EMAIL_RULE = /^[^\s@]+@[^\s@]+$/

    function validate(username: string, email: string, password: string,
                      company: string, role: string): Record<string, string[]> {
        const errors: Record<string, string[]> = {}

        if (username.trim() === "") {
            errors.username = ["Benutzername darf nicht leer sein"]
        }

        if (email.trim() === "") {
            errors.email = ["E-Mail darf nicht leer sein"]
        } else if (!EMAIL_RULE.test(email)) {
            errors.email = ["E-Mail-Adresse ist ungültig"]
        }

        if (password === "") {
            errors.password = ["Passwort darf nicht leer sein"]
        } else if (new TextEncoder().encode(password).length > 72) {
            errors.password = ["Passwort ist zu lang"]
        } else if (!PASSWORD_RULE.test(password)) {
            errors.password = ["Passwort braucht mindestens 8 Zeichen, einen Groß- und einen Kleinbuchstaben, eine Ziffer und ein Sonderzeichen"]
        }

        if (company.trim() === "") {
            errors.company = ["Firma darf nicht leer sein"]
        }

        if (role === "") {
            errors.role = ["Bitte eine Rolle wählen"]
        }

        return errors
    }

    async function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
        event.preventDefault()
        setErrorMessage("")
        setFieldErrors({})

        const errors = validate(userName, email, password, company, role)
        if (Object.keys(errors).length > 0 || role === "") {
            setFieldErrors(errors)
            return
        }

        const newUser: RegisterUser = {
            username: userName,
            password,
            email,
            company,
            role,
        }

        try {
            await axios.post('/api/auth/register', newUser)
            setRegistered(true)

        } catch (error) {
            if (axios.isAxiosError(error)) {
                const backendErrors = error.response?.data?.errors
                if (backendErrors) {
                    setFieldErrors(backendErrors)
                } else {
                    setErrorMessage(error.response?.data?.detail ?? "Fehler beim Registrieren")
                }
            }
        }
    }

    if (registered) {
        return (
            <>
                <h2>Antrag eingegangen</h2>
                <p>Dein Antrag wird geprüft.
                    Sobald ein Admin ihn freigibt,
                    kannst du dich anmelden.</p>
                <Link to="/">Zur Startseite</Link>
            </>
        )
    }

    return (
        <>
            <p>Register Page</p>
            {errorMessage && <p style={{color: 'red'}}>{errorMessage}</p>}
            <form noValidate className={"registration-form"} onSubmit={handleSubmit}>
                <label>
                    Benutzername
                    <input required value={userName} onChange={event => setUserName(event.target.value)}/>
                </label>
                {fieldErrors.username && <p style={{color: 'red'}}>{fieldErrors.username.join(" ")}</p>}

                <label>
                    Passwort
                    <input required value={password} onChange={event => setPassword(event.target.value)}
                           type="password"/>
                </label>
                {fieldErrors.password && <p style={{color: 'red'}}>{fieldErrors.password.join(" ")}</p>}

                <label>
                    E-Mail
                    <input required value={email} onChange={event => setEmail(event.target.value)} type="email"/>
                </label>
                {fieldErrors.email && <p style={{color: 'red'}}>{fieldErrors.email.join(" ")}</p>}

                <label>
                    Firma
                    <input required value={company} onChange={event => setCompany(event.target.value)}/>
                </label>
                {fieldErrors.company && <p style={{color: 'red'}}>{fieldErrors.company.join(" ")}</p>}

                <label>
                    Rolle
                    <select value={role} onChange={event =>
                        setRole(event.target.value as RegisterUser['role'])}>
                        <option value="" disabled>Bitte Rolle wählen</option>
                        <option value="MANUFACTURER">Hersteller</option>
                        <option value="RECYCLER">Recycler</option>
                    </select>
                </label>
                {fieldErrors.role && <p style={{color: 'red'}}>{fieldErrors.role.join(" ")}</p>}

                <button type="submit">Registrieren</button>
            </form>
            <Link to="/admin">TestLink: Link zu Admin-Seite</Link>
        </>
    )
}