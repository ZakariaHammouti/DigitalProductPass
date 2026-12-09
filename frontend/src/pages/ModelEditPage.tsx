import {useEffect, useState} from "react";
import axios from "axios";
import {BATTERY_TEMPLATE} from "../templates/BatteryTemplate.ts";
import {Link, useParams} from "react-router";

export default function ModelEditPage() {

    const [modelName, setModelName] = useState<string>("")
    const [editingLocked, setEditingLocked] = useState<boolean>(false)
    //Daten setzen, die der Hersteller für das Modell angeben muss
    const [modelData, setModelData] = useState<Record<string, string>>({})
    const [edited, setEdited] = useState<boolean>(false)
    //Wird Beim Speichern des Modells gesetzt, falls ein Fehler auftritt
    const [errorMessage, setErrorMessage] = useState<string>("")
    //wird beim Laden des Modells gesetzt, falls ein Fehler auftritt
    //Das Formular wird dann nicht angezeigt, sondern nur die Fehlermeldung
    const [loadError, setLoadError] = useState<string>("")
    const [fieldErrors, setFieldErrors] = useState<Record<string, string[]>>({})
    const [loading, setLoading] = useState<boolean>(true)
    const modelFields = BATTERY_TEMPLATE.fields.filter(field => field.level === 'MODEL')
    const {id} = useParams()

    useEffect(() => {

        axios.get(`/api/models/${id}`)
            .then(response => {
                setModelName(response.data.name);
                setModelData(response.data.data);
                setEditingLocked(response.data.locked)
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

        if (modelName.trim() === "") {
            setFieldErrors({name: ["Modellname darf nicht leer sein"]})
            return
        }

        try {
            await axios.put(`/api/models/${id}`, {name: modelName, data: modelData})
            setEdited(true)

        } catch (error) {
            if (axios.isAxiosError(error)) {
                const backendErrors = error.response?.data?.errors
                if (backendErrors) {
                    setFieldErrors(backendErrors)
                } else {
                    setErrorMessage(error.response?.data?.detail ?? "Fehler beim Bearbeiten des Modells")
                }
            }
        }
    }

    if (edited) {
        return (
            <>
                <h2>Modell {modelName} wurde gespeichert</h2>
                <Link to="/manufacturer/models">Zu meinen Modellen</Link>
            </>
        )
    }

    return (
        <>
            <h1>{editingLocked ? "Modell anzeigen" : "Modell bearbeiten"}</h1>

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
                            {editingLocked && <p>Modellbearbeitung nach Veröffentlichung der Pässe nicht möglich.
                                Bitte erstelle ein neues Modell.</p>}
                            {errorMessage && <p style={{color: 'red'}}>{errorMessage}</p>}
                            <form onSubmit={handleSubmit}>
                                <ul>
                                    <li>
                                        <label>Modellname:
                                            <input disabled={editingLocked} value={modelName}
                                                   onChange={e => setModelName(e.target.value)}/>
                                        </label>
                                        {fieldErrors.name && <p style={{color: 'red'}}>{fieldErrors.name.join(" ")}</p>}
                                    </li>
                                    {modelFields.map(field => (
                                        <li key={field.name}>
                                            <label>{field.label}:
                                                <input disabled={editingLocked} type={field.type.toLowerCase()}
                                                       value={modelData[field.name] || ""}
                                                       onChange={e => setModelData({
                                                           ...modelData,
                                                           [field.name]: e.target.value
                                                       })}/>
                                            </label>
                                            {fieldErrors[field.name] &&
                                                <p style={{color: 'red'}}>{fieldErrors[field.name].join(" ")}</p>}
                                        </li>
                                    ))}
                                </ul>
                                <button disabled={editingLocked} type="submit">Speichern</button>
                                <Link to="/manufacturer/models">{editingLocked ? "Zurück" : "Abbrechen"}</Link>
                            </form>

                        </>
                    )
            }
        </>
    )
}
