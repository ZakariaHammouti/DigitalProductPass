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
    const [edited, setEdited] = useState<boolean>(false)
    const [serialNumber, setSerialNumber] = useState<string>("")

    useEffect(() => {
        axios.get(`/api/passports/${id}`)
            .then(response => {
                setPassportData(response.data.data)
                setSerialNumber(response.data.serialNumber)
                return axios.get(`/api/models/${response.data.modelId}`)
            })
            .then(response => {
                    setModelData(response.data.data);
                }
            ).catch(error => {
            if (axios.isAxiosError(error)) {
                setLoadError(error.response?.data?.detail ??
                    "Fehler beim Laden");
            }
        }).finally(() => setLoading(false))

    }, [id]);

    async function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
        event.preventDefault();
        setErrorMessage("")
        setFieldErrors({})

        const updatePassport: UpdatePassport = {
            data: passportData
        }

        try {
            await axios.put(`/api/passports/${id}`, updatePassport)
            setEdited(true)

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

    if (edited) {
        return (
            <>
                <h2>Pass {serialNumber} wurde gespeichert</h2>
                <Link to="/manufacturer/passports">Zu meinen Pässen</Link>
            </>
        )
    }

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
                            <form onSubmit={handleSubmit}>
                                <ul>
                                    <li>
                                        <label>Seriennummer:</label>
                                        <p>{serialNumber}</p>
                                    </li>
                                    {modelFields.map(field => (
                                        <li key={field.name}>
                                            <p>{field.label}</p>
                                            <p>{modelData[field.name] || "–"}</p>

                                            {fieldErrors[field.name] &&
                                                <p style={{color: 'red'}}>{fieldErrors[field.name].join(" ")}</p>}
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
                        </>
                    )
            }

        </>
    )
}