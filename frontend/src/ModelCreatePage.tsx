import {useState} from "react";
import {BATTERY_TEMPLATE} from "./BatteryTemplate.ts";
import axios from "axios";
import {Link} from "react-router";
import type {CreateProductModel} from "./CreateProductModel.ts";

export default function ModelCreatePage() {

    const [modelName, setModelName] = useState<string>("")

    //Daten setzen, die der Hersteller für das Modell angeben muss
    const [modelData, setModelData] = useState<Record<string, string>>({})
    const [created, setCreated] = useState<boolean>(false)
    const [errorMessage, setErrorMessage] = useState<string>("")

    const modelFields = BATTERY_TEMPLATE.felder.filter(feld => feld.ebene === 'MODELL')

    async function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
        event.preventDefault();

        const productData: CreateProductModel = {
            name: modelName,
            produktart: 'BATTERY',
            daten: modelData
        }

        try {
            await axios.post('/api/models', productData)
            setCreated(true)

        } catch (error) {
            if (axios.isAxiosError(error)) {
                setErrorMessage(error.response?.data?.detail ?? "Fehler beim Erstellen des Modells")
            }
        }
    }

    if (created) {
        return (
            <>
                <h2>Modell erstellt</h2>
                <p>Das Modell wurde erfolgreich erstellt</p>
                <Link to="/manufacturer">Zur Hersteller-Seite</Link>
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
                        <label>Modellname:</label>
                        <input value={modelName} onChange={
                                                     e => setModelName(e.target.value)}/>
                    </li>
                    {modelFields.map(feld => (
                        <li key={feld.name}>
                            <label>{feld.name}:</label>
                            <input type={feld.typ}
                                   value={modelData[feld.name] || ""}
                                   onChange={e => setModelData({...modelData, [feld.name]: e.target.value})}
                            ></input>
                        </li>
                    ))}
                </ul>
                <button type="submit"> Modell erstellen
                </button>
            </form>

        </>
    )
}
