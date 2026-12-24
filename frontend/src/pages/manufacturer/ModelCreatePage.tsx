import {useState} from "react";
import {BATTERY_TEMPLATE} from "../../templates/BatteryTemplate.ts";
import axios from "axios";
import {Link} from "react-router";
import type {CreateProductModel} from "../../types/CreateProductModel.ts";
import type {DatasheetSuggestions} from "../../types/DatasheetSuggestions.ts";

export default function ModelCreatePage() {

    const [modelName, setModelName] = useState<string>("");
    const [modelData, setModelData] = useState<Record<string, string>>({});
    const [created, setCreated] = useState<boolean>(false);
    const [errorMessage, setErrorMessage] = useState<string>("");
    const [fieldErrors, setFieldErrors] = useState<Record<string, string[]>>({});
    const [file, setFile] = useState<File | null>(null);
    const [suggestions, setSuggestions] = useState<Record<string, string | number>>({});
    const [uploadId, setUploadId] = useState<string>();
    const [modelId, setModelId] = useState<string>("");
    const [datasheetMessage, setDatasheetMessage] = useState<string>("");
    const [extracting, setExtracting] = useState<boolean>(false);
    const [datasheetError, setDatasheetError] = useState<string>("");
    const modelFields = BATTERY_TEMPLATE.fields.filter(field => field.level === 'MODEL');

    async function handleExtract() {
        if (!file) {
            return;
        }
        setDatasheetMessage("");
        setDatasheetError("");
        setSuggestions({});
        setExtracting(true);

        const formData = new FormData();

        formData.append("file", file);
        formData.append("modelName", modelName);
        formData.append("productType", BATTERY_TEMPLATE.productType);

        try {
            const response =
                await axios.post<DatasheetSuggestions>('/api/models/datasheet', formData);

            setSuggestions(response.data.suggestions);
            setUploadId(response.data.uploadId);
            setDatasheetMessage(response.data.message ?? "");
        } catch (error) {
            if (axios.isAxiosError(error)) {
                setDatasheetError(error.response?.data?.detail ?? "Fehler beim Auswerten des Datenblatts");
            }
        } finally {
            setExtracting(false);
        }
    }

    async function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
        event.preventDefault();
        setErrorMessage("");
        setFieldErrors({});

        const productData: CreateProductModel = {
            name: modelName,
            productType: BATTERY_TEMPLATE.productType,
            data: modelData,
            uploadId: uploadId
        };

        if (modelName.trim() === "") {
            setFieldErrors({name: ["Modellname darf nicht leer sein"]});
            return;
        }

        try {
            const response = await axios.post('/api/models', productData);
            setModelId(response.data.id);
            setCreated(true);
        } catch (error) {
            if (axios.isAxiosError(error)) {
                const backendErrors = error.response?.data?.errors;
                if (backendErrors) {
                    setFieldErrors(backendErrors);
                } else {
                    setErrorMessage(error.response?.data?.detail ?? "Fehler beim Erstellen des Modells");
                }
            }
        }
    }

    if (created) {
        return (
            <>
                <h2>Modell erstellt</h2>
                <p>Das Modell wurde erfolgreich erstellt</p>
                <Link to={`/manufacturer/models/${modelId}/passports/new`}>Pass für dieses Modell anlegen</Link>
                <Link to="/manufacturer/models">Zu meinen Modellen</Link>
            </>
        );
    }

    function acceptSuggestion(fieldName: string) {
        setModelData({...modelData, [fieldName]: String(suggestions[fieldName])});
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

                    <li>
                        <label>Datenblatt (PDF)
                            <input type="file" accept="application/pdf"
                                   onChange={e => setFile(e.target.files?.[0] ?? null)}/>
                        </label>
                        <button disabled={!file || modelName.trim() === "" || extracting}
                                type="button" onClick={handleExtract}>PDF Datenblatt
                            {extracting ? " Datenblatt wird ausgewertet …" : " Vorschläge aus Datenblatt"}
                        </button>
                        {datasheetError && <p style={{color: 'red'}}>{datasheetError}</p>}
                        {datasheetMessage && <p>{datasheetMessage}</p>}

                    </li>

                    {modelFields.map(field => (
                        <li key={field.name}>
                            <label>{field.label}:
                                <input type={field.type.toLowerCase()}
                                       value={modelData[field.name] || ""}
                                       onChange={e => setModelData({...modelData, [field.name]: e.target.value})}
                                />
                            </label>
                            {suggestions[field.name] !== undefined && <p style={{color: 'light-dark(blue, lightblue)'}}>
                                Vorschlag: {suggestions[field.name]}
                                <button type="button" onClick={() => acceptSuggestion(field.name)}>übernehmen</button>
                            </p>}

                            {fieldErrors[field.name] &&
                                <p style={{color: 'red'}}>{fieldErrors[field.name].join(" ")}</p>}
                        </li>
                    ))}
                </ul>
                <button type="submit"> Modell erstellen</button>
                <Link to="/manufacturer/models">Abbrechen</Link>
            </form>
        </>
    );
}
