import {useState} from "react";
import {BATTERY_TEMPLATE} from "../templates/BatteryTemplate.ts";
import axios from "axios";
import {Link} from "react-router";
import type {CreateProductModel} from "../types/CreateProductModel.ts";

export default function ModelCreatePage() {

    const [modelName, setModelName] = useState<string>("")

    //Daten setzen, die der Hersteller für das Modell angeben muss
    const [modelData, setModelData] = useState<Record<string, string>>({})
    const [created, setCreated] = useState<boolean>(false)
    const [errorMessage, setErrorMessage] = useState<string>("")
    const [fieldErrors, setFieldErrors] = useState<Record<string, string[]>>({})

    const modelFields = BATTERY_TEMPLATE.fields.filter(field => field.level === 'MODEL')

    async function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
        event.preventDefault();
        setErrorMessage("")
        setFieldErrors({})

        const productData: CreateProductModel = {
            name: modelName,
            productType: BATTERY_TEMPLATE.productType,
            data: modelData
        }

        if (modelName.trim() === "") {
            setFieldErrors({name: ["Modellname darf nicht leer sein"]})
            return
        }

        try {
            await axios.post('/api/models', productData)
            setCreated(true)

        } catch (error) {
            if (axios.isAxiosError(error)) {
                const backendErrors = error.response?.data?.errors
                if (backendErrors) {
                    setFieldErrors(backendErrors)
                } else {
                    setErrorMessage(error.response?.data?.detail ?? "Fehler beim Erstellen des Modells")
                }
            }
        }
    }

    if (created) {
        return (
            <>
                <h2>Modell erstellt</h2>
                <p>Das Modell wurde erfolgreich erstellt</p>
                <Link to="/manufacturer/models">Zur meinen Modellen</Link>
            </>
        )
    }

    return (
        <>
            <h1>Neues Modell erstellen</h1>
            {errorMessage && <p style={{color: 'red'}}>{errorMessage}</p>}
            <form onSubmit={handleSubmit}>
                <ul>
                    <li>
                        <label>Modellname:
                            <input value={modelName} onChange={
                                                         e => setModelName(e.target.value)}/>
                        </label>
                        {fieldErrors.name && <p style={{color: 'red'}}>{fieldErrors.name.join(" ")}</p>}
                    </li>
                    {modelFields.map(field => (
                        <li key={field.name}>
                            <label>{field.label}:
                                <input type={field.type.toLowerCase()}
                                       value={modelData[field.name] || ""}
                                       onChange={e => setModelData({...modelData, [field.name]: e.target.value})}
                                />
                            </label>
                            {fieldErrors[field.name] &&
                                <p style={{color: 'red'}}>{fieldErrors[field.name].join(" ")}</p>}
                        </li>
                    ))}
                </ul>
                <button type="submit"> Modell erstellen
                </button>
            </form>
        </>
    )
}
