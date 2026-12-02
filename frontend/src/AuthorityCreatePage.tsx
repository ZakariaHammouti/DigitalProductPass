import {Link} from "react-router";
import axios from "axios";
import {useState} from "react";
import type {CreateAuthority} from "./CreateAuthority.ts";

export default function AuthorityCreatePage() {
    const [errorMessage, setErrorMessage] = useState<string>("")
    const [fieldErrors, setFieldErrors] = useState<Record<string, string[]>>({})
    const [userName, setUserName] = useState<string>("")
    const [password, setPassword] = useState<string>("")
    const [email, setEmail] = useState<string>("")
    const [company, setCompany] = useState<string>("")
    const [created, setCreated] = useState<boolean>(false)

    const PASSWORD_RULE = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[^A-Za-z0-9]).{8,}$/
    const EMAIL_RULE = /^[^\s@]+@[^\s@]+$/

    function validate(username: string, email: string, password: string,
                      company: string): Record<string, string[]> {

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
            errors.company = ["Behördenname darf nicht leer sein"]
        }

        return errors
    }

    async function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
        event.preventDefault()
        setErrorMessage("")
        setFieldErrors({})

        const errors = validate(userName, email, password, company)
        if (Object.keys(errors).length > 0) {
            setFieldErrors(errors)
            return
        }

        const newUser: CreateAuthority = {
            username: userName,
            password,
            email,
            company
        }

        try {
            await axios.post('/api/admin/authorities', newUser)
            setCreated(true)

        } catch (error) {
            if (axios.isAxiosError(error)) {
                const backendErrors = error.response?.data?.errors
                if (backendErrors) {
                    setFieldErrors(backendErrors)
                } else {
                    setErrorMessage(error.response?.data?.detail ?? "Fehler beim Anlegen der Behörde")
                }
            }
        }


    }

    if (created) {
        return (
            <>
                <h2>Behörde-Konto für {company} angelegt</h2>
                <p>Anmelden ist ab jetzt möglich</p>
                <Link to="/admin">Zur Admin-Seite</Link>
            </>
        )
    }

    return (
        <>
            <h1>Behörde anlegen</h1>
            {errorMessage && <p style={{color: 'red'}}>{errorMessage}</p>}

            <form noValidate className={"authority-registration-form"} onSubmit={handleSubmit}>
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
                    Behördenname
                    <input required value={company} onChange={event => setCompany(event.target.value)}/>
                </label>
                {fieldErrors.company && <p style={{color: 'red'}}>{fieldErrors.company.join(" ")}</p>}

                <button type="submit">Anlegen</button>
            </form>
            <Link to="/admin">TestLink: Link zu Admin-Seite</Link>
        </>
    )

}