import {Link, useParams} from "react-router";
import {useEffect, useState} from "react";
import axios from "axios";
import {BATTERY_TEMPLATE} from "../templates/BatteryTemplate.ts"
import type {UpdatePassport} from "../types/UpdatePassport.ts";

export default function PassportEditPage() {
    const [loadError, setLoadError] = useState<string>("")
    const [fieldErrors, setFieldErrors] = useState<Record<string, string[]>>({})
    const [loading, setLoading] = useState<boolean>(true)
    const [errorMessage, setErrorMessage] = useState<string>("")
    const [passportData, setPassportData] = useState<Record<string, string>>({})
    const modelFields = BATTERY_TEMPLATE.fields.filter(field => field.level === 'MODEL')
    const itemFields = BATTERY_TEMPLATE.fields.filter(field => field.level === 'ITEM')
    const [modelData, setModelData] = useState<Record<string, string>>({})
    const {id} = useParams()
    const [saved, setSaved] = useState<boolean>(false)
    const [serialNumber, setSerialNumber] = useState<string>("")
    const [modelId, setModelId] = useState<string>("")
    const [publishing, setPublishing] = useState<boolean>(false)

    const [validationErrors, setValidationErrors] = useState<Record<string, string[]>>({})

    useEffect(() => {
        axios.get(`/api/passports/${id}`)
            .then(response => {
                setPassportData(response.data.data)
                setSerialNumber(response.data.serialNumber)
                setModelId(response.data.modelId)
                return axios.get(`/api/models/${response.data.modelId}`)
            })
            .then(response => {
                setModelData(response.data.data)
                return axios.get(`/api/passports/${id}/validation`)
            })
            .then(response => {
                setValidationErrors(response.data)
            })
            .catch(error => {
                if (axios.isAxiosError(error)) {
                    setLoadError(error.response?.data?.detail ?? "Fehler beim Laden")
                }
            })
            .finally(() => setLoading(false))
    }, [id]);


    function loadValidation() {
        axios.get(`/api/passports/${id}/validation`)
            .then(response => {
                setValidationErrors(response.data);
            })
            .catch(error => {
                if (axios.isAxiosError(error)) {
                    setErrorMessage(error.response?.data?.detail ?? "Prüfung konnte nicht geladen werden");
                }
            })
    }

    function publish() {
        setPublishing(true);
    }

    async function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
        event.preventDefault();
        setErrorMessage("")
        setFieldErrors({})
        setSaved(false)

        const updatePassport: UpdatePassport = {
            data: passportData
        }

        try {
            await axios.put(`/api/passports/${id}`, updatePassport)
            setSaved(true)
            loadValidation();
        } catch (error) {
            if (axios.isAxiosError(error)) {
                const backendErrors = error.response?.data?.errors
                if (backendErrors) {
                    setFieldErrors(backendErrors)
                } else {
                    setErrorMessage(error.response?.data?.detail ?? "Fehler beim Bearbeiten des Passes")
                }
            }
        }

    }

    const complete = Object.keys(validationErrors).length === 0

    return (
        <>
            <h1>Pass bearbeiten</h1>
            {loading
                ? <p>Lade Pass …</p>
                : loadError
                    ? (
                        <>
                            <p style={{color: 'red'}}>{loadError}</p>
                            <Link to="/manufacturer/passports">Zu meinen Pässen</Link>
                        </>
                    )
                    : (
                        <>
                            {errorMessage && <p style={{color: 'red'}}>{errorMessage}</p>}
                                {
                                    saved && (<p>Pass {serialNumber} wurde gespeichert</p>)
                                }
                                <form onSubmit={handleSubmit}>
                                    <ul>
                                        <li>
                                            <strong>Seriennummer:</strong>
                                            <p>{serialNumber}</p>
                                        </li>
                                        {modelFields.map(field => (
                                            <li key={field.name}>
                                                <p>{field.label}</p>
                                                <p>{modelData[field.name] || "–"}</p>

                                            </li>
                                        ))}
                                        {itemFields.map(field => (
                                            <li key={field.name}>
                                                <label>{field.label}:
                                                    <input type={field.type.toLowerCase()}
                                                           value={passportData[field.name] || ""}
                                                           onChange={e => setPassportData({
                                                               ...passportData,
                                                               [field.name]: e.target.value
                                                           })}/>
                                                </label>
                                                {fieldErrors[field.name] &&
                                                    <p style={{color: 'red'}}>{fieldErrors[field.name].join(" ")}</p>}
                                            </li>
                                        ))}
                                    </ul>
                                    <button type="submit">Speichern</button>
                                    <Link to="/manufacturer/passports">Abbrechen</Link>
                                </form>
                                <p>Zustand: {complete ? "Vollständig" : "Unvollständig"}</p>
                                <ul style={{color: 'red'}}>
                                    {BATTERY_TEMPLATE.fields
                                        .filter(field => validationErrors[field.name])
                                        .map(field => (
                                            <li key={field.name}>
                                                {field.label}: {validationErrors[field.name].join(" ")}
                                                {field.level === 'MODEL' && " (im Modell ausfüllen)"}
                                            </li>
                                        ))}
                                </ul>
                                <button disabled={!complete}
                                        onClick={publish}>Veröffentlichen
                                </button>
                                <Link to={`/manufacturer/models/${modelId}`}>Modell bearbeiten</Link>
                                <p>Achtung: Ungespeicherte Änderungen am Pass gehen beim Verlassen der Seite
                                    verloren</p>
                                {
                                    publishing && (
                                        <dialog open>
                                            <p>Pass wirklich veröffentlichen? Danach wird das Modell gesperrt</p>
                                            <button onClick={() => setPublishing(false)}>Abbrechen</button>
                                            <button>Veröffentlichen</button>
                                        </dialog>
                                    )
                                }

                        </>
                    )
            }

        </>
    )
}