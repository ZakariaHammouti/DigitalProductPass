import {Link} from "react-router";
import axios from "axios";
import {useState} from "react";
import type {CreateAuthority} from "../types/CreateAuthority.ts";

import {validateAccount} from "../utils/Validation.ts";

export default function AuthorityCreatePage() {
    const [errorMessage, setErrorMessage] = useState<string>("");
    const [fieldErrors, setFieldErrors] = useState<Record<string, string[]>>({});
    const [userName, setUserName] = useState<string>("");
    const [password, setPassword] = useState<string>("");
    const [email, setEmail] = useState<string>("");
    const [company, setCompany] = useState<string>("");
    const [created, setCreated] = useState<boolean>(false);

    async function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
        event.preventDefault();
        setErrorMessage("");
        setFieldErrors({});

        const errors = validateAccount(userName, email, password, company, "Behördenname");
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
                <h2>Behörde-Konto für {company} angelegt</h2>
                <p>Anmelden ist ab jetzt möglich</p>
                <Link to="/admin">Zur Admin-Seite</Link>
            </>
        );
    }

    return (
        <>
            <h1>Behörde anlegen</h1>
            {errorMessage && <p style={{color: 'red'}}>{errorMessage}</p>}

            <form noValidate className={"authority-registration-form"} onSubmit={handleSubmit}>
                <label>
                    Benutzername
                    <input required autoComplete="off" value={userName}
                           onChange={event => setUserName(event.target.value)}/>
                </label>
                {fieldErrors.username && <p style={{color: 'red'}}>{fieldErrors.username.join(" ")}</p>}

                <label>
                    Passwort
                    <input required autoComplete="new-password" value={password}
                           onChange={event => setPassword(event.target.value)}
                           type="password"/>
                </label>
                {fieldErrors.password && <p style={{color: 'red'}}>{fieldErrors.password.join(" ")}</p>}

                <label>
                    E-Mail
                    <input required autoComplete="off" value={email} onChange={event => setEmail(event.target.value)}
                           type="email"/>
                </label>
                {fieldErrors.email && <p style={{color: 'red'}}>{fieldErrors.email.join(" ")}</p>}

                <label>
                    Behördenname
                    <input required autoComplete="off" value={company}
                           onChange={event => setCompany(event.target.value)}/>
                </label>
                {fieldErrors.company && <p style={{color: 'red'}}>{fieldErrors.company.join(" ")}</p>}

                <button type="submit">Anlegen</button>
            </form>
            <Link to="/admin">TestLink: Link zu Admin-Seite</Link>
        </>
    );
}
