import {useEffect, useState} from "react";
import axios from "axios";
import {Link} from "react-router";
import type {CreateProductModel} from "../../types/CreateProductModel.ts";
import type {DatasheetSuggestions} from "../../types/DatasheetSuggestions.ts";
import {t} from "../../types/translations.ts";
import type {ProductType} from "../../types/ProductType.ts";
import type {ProductTemplate} from "../../types/ProductTemplate.ts";
import ModelImageUpload from "./ModelImageUpload.tsx";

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
    const [imageFile, setImageFile] = useState<File | null>(null);
    const [imageError, setImageError] = useState<string>("");
    const [productType, setProductType] = useState<ProductType>("BATTERY");
    const [productTemplate, setProductTemplate] = useState<ProductTemplate>();
    const modelFields = productTemplate?.fields.filter(field => field.level === 'MODEL') ?? [];

    useEffect(() => {
        async function loadTemplates() {
            try {
                const response = await axios.get(`/api/templates/${productType}`);
                setProductTemplate(response.data);
            } catch (error) {
                if (axios.isAxiosError(error)) {
                    setErrorMessage(error.response?.data?.detail ?? "Templates konnten nicht geladen werden");
                }
            }
        }

        void loadTemplates();
    }, [productType]);

    function handleProductTypeChange(productType: ProductType) {
        setProductType(productType);
        setModelData({});
        setSuggestions({});
        setUploadId(undefined);
        setFieldErrors({});
        setDatasheetMessage("");
        setDatasheetError("");
    }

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
        formData.append("productType", productType);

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
            productType: productType,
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
            await uploadImage(response.data.id);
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

    async function uploadImage(newModelId: string) {
        if (!imageFile) {
            return;
        }
        const formData = new FormData();
        formData.append("file", imageFile);

        try {
            await axios.post(`/api/models/${newModelId}/image`, formData);
        } catch (error) {
            if (axios.isAxiosError(error)) {
                setImageError(error.response?.data?.detail ?? "Fehler beim Hochladen des Fotos");
            }
        }
    }

    if (created) {
        return (
            <>
                {imageError && <p style={{color: 'red'}}>{t(imageError)}</p>}

                <h2>{t("Modell erstellt")}</h2>
                <p>{t("Das Modell wurde erfolgreich erstellt")}</p>
                <ModelImageUpload modelId={modelId} modelName={modelName} editingLocked={true}/>
                <Link to={`/manufacturer/models/${modelId}/passports/new`}>{t("Pass für dieses Modell anlegen")}</Link>
                <Link to="/manufacturer/models">{t("Zu meinen Modellen")}</Link>
            </>
        );
    }

    function acceptSuggestion(fieldName: string) {
        setModelData({...modelData, [fieldName]: String(suggestions[fieldName])});
    }

    return (
        <>
            <h1>{t("Neues Modell erstellen")}</h1>
            {errorMessage && <p style={{color: 'red'}}>{t(errorMessage)}</p>}
            <form onSubmit={handleSubmit}>
                <label>{t("Produktgruppe")}:
                    <select value={productType}
                            onChange={e => handleProductTypeChange(e.target.value as ProductType)}>
                        <option value="BATTERY">{t("Batterie")}</option>
                        <option value="TEXTILE">{t("Textilien")}</option>
                        <option value="TIRE">{t("Reifen")}</option>
                        <option value="FURNITURE">{t("Möbel")}</option>
                    </select>
                </label>
                <ul>
                    <li>
                        <label>{t("Modellname")}:
                            <input value={modelName} onChange={
                                                         e => setModelName(e.target.value)}/>
                        </label>
                        {fieldErrors.name &&
                            <p style={{color: 'red'}}>{fieldErrors.name.map(message => t(message)).join(" ")}</p>}
                    </li>

                    <li>
                        <label>{t("Datenblatt (PDF)")}
                            <input type="file" accept="application/pdf"
                                   onChange={e => setFile(e.target.files?.[0] ?? null)}/>
                        </label>
                        <button disabled={!file || modelName.trim() === "" || extracting}
                                type="button" onClick={handleExtract}>
                            {extracting ? t("Datenblatt wird ausgewertet …") : t("Vorschläge aus Datenblatt")}
                        </button>
                        {datasheetError && <p style={{color: 'red'}}>{t(datasheetError)}</p>}
                        {datasheetMessage && <p>{t(datasheetMessage)}</p>}

                    </li>
                    <li>
                        <label>{t("Foto (JPG oder PNG, max. 2 MB)")}
                            <input type="file" accept="image/jpeg,image/png"
                                   onChange={e => setImageFile(e.target.files?.[0] ?? null)}/>
                        </label>
                    </li>
                    {modelFields.map(field => (
                        <li key={field.name}>
                            <label>{t(field.label)}:
                                <input type={field.type.toLowerCase()}
                                       value={modelData[field.name] || ""}
                                       onChange={e => setModelData({...modelData, [field.name]: e.target.value})}
                                />
                            </label>
                            {suggestions[field.name] !== undefined && <p style={{color: 'light-dark(blue, lightblue)'}}>
                                {t("Vorschlag")}: {suggestions[field.name]}
                                <button type="button"
                                        onClick={() => acceptSuggestion(field.name)}>{t("übernehmen")}</button>
                            </p>}

                            {fieldErrors[field.name] &&
                                <p style={{color: 'red'}}>{fieldErrors[field.name].map(message => t(message)).join(" ")}</p>}
                        </li>
                    ))}
                </ul>
                <button type="submit"> {t("Modell erstellen")}</button>
                <Link to="/manufacturer/models">{t("Abbrechen")}</Link>
            </form>
        </>
    );
}
