import {Link} from "react-router";
import axios from "axios";
import {useState} from "react";
import type {RegisterUser} from "../types/RegisterUser.ts";
import {validateAccount} from "../utils/Validation.ts";

export default function RegisterPage() {

    const [errorMessage, setErrorMessage] = useState<string>("");
    const [userName, setUserName] = useState<string>("");
    const [password, setPassword] = useState<string>("");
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
                <h2>Antrag eingegangen</h2>
                <p>Dein Antrag wird geprüft.
                    Sobald ein Admin ihn freigibt,
                    kannst du dich anmelden.</p>
                <Link to="/">Zur Startseite</Link>
            </>
        );
    }

    return (
        <>
            <p>Register Page</p>
            {errorMessage && <p style={{color: 'red'}}>{errorMessage}</p>}
            <form noValidate className={"registration-form"} onSubmit={handleSubmit}>
                <label>
                    Benutzername
                    <input required autoComplete="username" value={userName}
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
                    <input required autoComplete="email" value={email}
                           onChange={event => setEmail(event.target.value)} type="email"/>
                </label>
                {fieldErrors.email && <p style={{color: 'red'}}>{fieldErrors.email.join(" ")}</p>}

                <label>
                    Firma
                    <input required autoComplete="organization" value={company}
                           onChange={event => setCompany(event.target.value)}/>
                </label>
                {fieldErrors.company && <p style={{color: 'red'}}>{fieldErrors.company.join(" ")}</p>}
                <label>
                    USt-IdNr.
                    <input required autoComplete="off" value={vatId}
                           onChange={event => setVatId(event.target.value.toUpperCase().replace(/\s/g, ""))}/>
                </label>
                {fieldErrors.vatId && <p style={{color: 'red'}}>{fieldErrors.vatId.join(" ")}</p>}
                <label>
                    Handelsregisternummer
                    <input required autoComplete="off" value={commercialRegisterNumber}
                           onChange={event => setCommercialRegisterNumber(event.target.value)}/>
                </label>
                {fieldErrors.commercialRegisterNumber &&
                    <p style={{color: 'red'}}>{fieldErrors.commercialRegisterNumber.join(" ")}</p>}
                <label>
                    Registergericht
                    <input required autoComplete="off" value={registerCourt}
                           onChange={event => setRegisterCourt(event.target.value)}/>
                </label>
                {fieldErrors.registerCourt && <p style={{color: 'red'}}>{fieldErrors.registerCourt.join(" ")}</p>}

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

                {role === 'MANUFACTURER' && (
                    <label>
                        EAR-Nummer
                        <input required autoComplete="off" value={earNumber}
                               onChange={event => setEarNumber(event.target.value)}/>
                    </label>
                )}

                <button type="submit">Registrieren</button>
            </form>
            <Link to="/admin">TestLink: Link zu Admin-Seite</Link>
        </>
    );
}
