import {Link, useParams} from "react-router";
import {useEffect, useState} from "react";
import axios from "axios";
import type {CreatePassport} from "../types/CreatePassport.ts";

export default function PassportCreatePage() {

    const {id} = useParams()
    const [modelName, setModelName] = useState<string>("")
    const [serialNumber, setSerialNumber] = useState<string>("")
    const [errorMessage, setErrorMessage] = useState<string>("")
    //wird beim Laden des Modells gesetzt, falls ein Fehler auftritt
    //Das Formular wird dann nicht angezeigt, sondern nur die Fehlermeldung
    const [loadError, setLoadError] = useState<string>("")
    const [fieldErrors, setFieldErrors] = useState<Record<string, string[]>>({})
    const [loading, setLoading] = useState<boolean>(true)
    const [created, setCreated] = useState<boolean>(false)


    useEffect(() => {

        axios.get(`/api/models/${id}`)
            .then(response => {
                setModelName(response.data.name);
            })
            .catch(error => {
                if (axios.isAxiosError(error)) {
                    setLoadError(error.response?.data?.detail ?? "Fehler beim Laden");
                }
            }).finally(() => setLoading(false))
    }, [id]);

    async function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
        event.preventDefault();
        setErrorMessage("")
        setFieldErrors({})

        if (serialNumber.trim() === "") {
            setFieldErrors({serialNumber: ["Seriennummer darf nicht leer sein"]})
            return;
        }

        const passportData: CreatePassport = {
            //useParam liefert string | undefined
            modelId: id ?? "",
            serialNumber: serialNumber,
        }

        try {
            await axios.post('/api/passports', passportData)
            setCreated(true)
        } catch (error) {
            if (axios.isAxiosError(error)) {
                const backendErrors = error.response?.data?.errors
                if (backendErrors) {
                    setFieldErrors(backendErrors)
                } else if (error.response?.status === 409) {
                    setFieldErrors({serialNumber: [error.response.data.detail]});
                } else {
                    setErrorMessage(error.response?.data?.detail ?? "Fehler beim Anlegen des Passes")
                }
            }
        }
    }

    if (created) {
        return (
            <>
                <h2>Pass {serialNumber} wurde angelegt</h2>
                <Link to="/manufacturer/models">Zu meinen Modellen</Link>
            </>
        )
    }

    return (
        <>
            {loading
                ? <p>Lade Modell …</p>
                : loadError
                    ? (
                        <>
                            <p style={{color: 'red'}}>{loadError}</p>
                            <Link to="/manufacturer/models">Zu meinen Modellen</Link>
                        </>
                    )
                    : (
                        <>
                            <h1>Neuer Pass für {modelName}</h1>
                            {errorMessage && <p style={{color: 'red'}}>{errorMessage}</p>}
                            <form onSubmit={handleSubmit}>
                                <ul>
                                    <li>
                                        <label>Seriennummer:
                                            <input value={serialNumber}
                                                   onChange={e => setSerialNumber(e.target.value)}/>
                                        </label>
                                        {fieldErrors.serialNumber &&
                                            <p style={{color: 'red'}}>{fieldErrors.serialNumber.join(" ")}</p>}
                                    </li>
                                </ul>
                                <button type="submit">Speichern</button>
                                <Link to="/manufacturer/models">Abbrechen</Link>
                            </form>

                        </>
                    )
            }
        </>
    )
}