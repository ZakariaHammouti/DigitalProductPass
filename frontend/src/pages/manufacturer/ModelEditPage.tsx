import {useEffect, useState} from "react";
import axios from "axios";
import {Link, useParams} from "react-router";
import {t} from "../../types/translations.ts";
import type {ProductTemplate} from "../../types/ProductTemplate.ts";
import ModelImageUpload from "./ModelImageUpload.tsx";

export default function ModelEditPage() {

    const [modelName, setModelName] = useState<string>("");
    const [editingLocked, setEditingLocked] = useState<boolean>(false);
    const [modelData, setModelData] = useState<Record<string, string>>({});
    const [edited, setEdited] = useState<boolean>(false);
    const [errorMessage, setErrorMessage] = useState<string>("");
    const [loadError, setLoadError] = useState<string>("");
    const [fieldErrors, setFieldErrors] = useState<Record<string, string[]>>({});
    const [loading, setLoading] = useState<boolean>(true);
    const [productTemplate, setProductTemplate] = useState<ProductTemplate>();
    const modelFields = productTemplate?.fields.filter(field => field.level === 'MODEL') ?? [];
    const {id} = useParams();

    useEffect(() => {
        async function loadModel() {
            try {
                const modelResponse = await axios.get(`/api/models/${id}`);
                setModelName(modelResponse.data.name);
                setModelData(modelResponse.data.data);
                setEditingLocked(modelResponse.data.locked);
                const templateResponse = await axios.get(`/api/templates/${modelResponse.data.productType}`);
                setProductTemplate(templateResponse.data);
            } catch (error) {
                if (axios.isAxiosError(error)) {
                    setLoadError(error.response?.data?.detail ?? "Fehler beim Laden");
                }
            } finally {
                setLoading(false);
            }
        }

        void loadModel();
    }, [id]);

    async function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
        event.preventDefault();
        setErrorMessage("");
        setFieldErrors({});

        if (modelName.trim() === "") {
            setFieldErrors({name: ["Modellname darf nicht leer sein"]});
            return;
        }

        try {
            await axios.put(`/api/models/${id}`, {name: modelName, data: modelData});
            setEdited(true);
        } catch (error) {
            if (axios.isAxiosError(error)) {
                const backendErrors = error.response?.data?.errors;
                if (backendErrors) {
                    setFieldErrors(backendErrors);
                } else {
                    setErrorMessage(error.response?.data?.detail ?? "Fehler beim Bearbeiten des Modells");
                }
            }
        }
    }

    if (edited) {
        return (
            <>
                <h2>{t("Modell {name} wurde gespeichert").replace("{name}", modelName)}</h2>
                <Link to="/manufacturer/models">{t("Zu meinen Modellen")}</Link>
            </>
        );
    }

    return (
        <>
            <h1>{editingLocked ? t("Modell anzeigen") : t("Modell bearbeiten")}</h1>

            {loading ? <p>{t("Lade Modell …")}</p> : loadError
                ? (
                    <>
                        <p style={{color: 'red'}}>{t(loadError)}</p>
                        <Link to="/manufacturer/models">{t("Zu meinen Modellen")}</Link>
                    </>
                )
                : (
                    <>
                        {editingLocked &&
                            <p>{t("Modellbearbeitung nach Veröffentlichung der Pässe nicht möglich. Bitte erstelle ein neues Modell.")}</p>}
                        {errorMessage && <p style={{color: 'red'}}>{t(errorMessage)}</p>}
                        <form onSubmit={handleSubmit}>
                            <ul>
                                <li>
                                    <label>{t("Modellname")}:
                                        <input disabled={editingLocked} value={modelName}
                                               onChange={e => setModelName(e.target.value)}/>
                                    </label>
                                    {fieldErrors.name &&
                                        <p style={{color: 'red'}}>{fieldErrors.name.map(message => t(message)).join(" ")}</p>}
                                </li>
                                {modelFields.map(field => (
                                    <li key={field.name}>
                                        <label>{t(field.label)}:
                                            <input disabled={editingLocked} type={field.type.toLowerCase()}
                                                   value={modelData[field.name] || ""}
                                                   onChange={e => setModelData({
                                                       ...modelData,
                                                       [field.name]: e.target.value
                                                   })}/>
                                        </label>
                                        {fieldErrors[field.name] &&
                                            <p style={{color: 'red'}}>{fieldErrors[field.name].map(message => t(message)).join(" ")}</p>}
                                    </li>
                                ))}
                                <li>
                                    {id && <ModelImageUpload modelId={id} modelName={modelName}
                                                             editingLocked={editingLocked}/>}
                                </li>
                            </ul>
                            <button disabled={editingLocked} type="submit">{t("Speichern")}</button>
                            <Link to="/manufacturer/models">{editingLocked ? t("Zurück") : t("Abbrechen")}</Link>
                        </form>
                    </>
                )
            }
        </>
    );
}
