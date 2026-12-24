import {Link, useParams} from "react-router";
import {useEffect, useState} from "react";
import axios from "axios";
import {BATTERY_TEMPLATE} from "../../templates/BatteryTemplate.ts";
import type {UpdatePassport} from "../../types/UpdatePassport.ts";
import {passportStateLabels} from "../../labels/labels.ts";

export default function PassportEditPage() {
    const [loadError, setLoadError] = useState<string>("");
    const [fieldErrors, setFieldErrors] = useState<Record<string, string[]>>({});
    const [loading, setLoading] = useState<boolean>(true);
    const [errorMessage, setErrorMessage] = useState<string>("");
    const [passportData, setPassportData] = useState<Record<string, string>>({});
    const [lastSavedPassportData, setLastSavedPassportData] = useState<Record<string, string>>({});
    const modelFields = BATTERY_TEMPLATE.fields.filter(field => field.level === 'MODEL');
    const itemFields = BATTERY_TEMPLATE.fields.filter(field => field.level === 'ITEM');
    const [modelData, setModelData] = useState<Record<string, string>>({});
    const {id} = useParams();
    const [saving, setSaving] = useState<boolean>(false);
    const [saved, setSaved] = useState<boolean>(false);
    const [serialNumber, setSerialNumber] = useState<string>("");
    const [modelId, setModelId] = useState<string>("");
    const [publishingDialog, setPublishingDialog] = useState<boolean>(false);

    const [published, setPublished] = useState<boolean>(false);
    const [modelLocked, setModelLocked] = useState<boolean>(false);

    const [validationErrors, setValidationErrors] = useState<Record<string, string[]>>({});

    useEffect(() => {
        async function loadPassport() {
            try {
                const passportResponse = await axios.get(`/api/passports/${id}`);
                setPassportData(passportResponse.data.data);
                setLastSavedPassportData(passportResponse.data.data);
                setSerialNumber(passportResponse.data.serialNumber);
                setModelId(passportResponse.data.modelId);
                setPublished(passportResponse.data.published);

                const modelResponse = await axios.get(`/api/models/${passportResponse.data.modelId}`);
                setModelData(modelResponse.data.data);
                setModelLocked(modelResponse.data.locked);

                const validationResponse = await axios.get(`/api/passports/${id}/validation`);
                setValidationErrors(validationResponse.data);
            } catch (error) {
                if (axios.isAxiosError(error)) {
                    setLoadError(error.response?.data?.detail ?? "Fehler beim Laden");
                }
            } finally {
                setLoading(false);
            }
        }

        void loadPassport();
    }, [id]);

    async function loadValidation() {
        try {
            const response = await axios.get(`/api/passports/${id}/validation`);
            setValidationErrors(response.data);
        } catch (error) {
            if (axios.isAxiosError(error)) {
                setErrorMessage(error.response?.data?.detail ?? "Prüfung konnte nicht geladen werden");
            }
        }
    }

    function publish() {
        setPublishingDialog(true);
    }

    async function handlePublish() {
        setErrorMessage("");
        setSaved(false);
        try {
            await axios.post(`/api/passports/${id}/publish`);
            setPublished(true);
            setModelLocked(true);
        } catch (error) {
            if (axios.isAxiosError(error)) {
                const backendErrors = error.response?.data?.errors;
                if (backendErrors) {
                    setValidationErrors(backendErrors);
                } else {
                    setErrorMessage(error.response?.data?.detail ?? "Fehler beim Veröffentlichen");
                }
            }
        } finally {
            setPublishingDialog(false);
        }
    }

    async function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
        event.preventDefault();
        setErrorMessage("");
        setFieldErrors({});
        setSaved(false);
        setSaving(true);
        const updatePassport: UpdatePassport = {
            data: passportData
        };

        try {
            await axios.put(`/api/passports/${id}`, updatePassport);
            setSaved(true);
            setLastSavedPassportData(passportData);
            await loadValidation();
        } catch (error) {
            if (axios.isAxiosError(error)) {
                const backendErrors = error.response?.data?.errors;
                if (backendErrors) {
                    setFieldErrors(backendErrors);
                } else {
                    setErrorMessage(error.response?.data?.detail ?? "Fehler beim Bearbeiten des Passes");
                }
            }
        } finally {
            setSaving(false);
        }
    }

    const complete = Object.keys(validationErrors).length === 0;
    const passportDataChanged = itemFields.some(field =>
        (passportData[field.name] ?? "") !== (lastSavedPassportData[field.name] ?? ""));

    return (
        <>
            <h1>{published ? "Pass anzeigen" : "Pass bearbeiten"}</h1>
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
                                                <input disabled={published} type={field.type.toLowerCase()}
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
                                <button disabled={published || !passportDataChanged || saving} type="submit">Speichern
                                </button>

                                <Link to="/manufacturer/passports">{published ? "Zurück" : "Abbrechen"}</Link>

                            </form>
                            <p>Zustand: {passportStateLabels[published ? 'PUBLISHED' : complete ? 'DRAFT' :
                                'INCOMPLETE']}</p>
                            {published && <p>Pass wurde veröffentlicht und kann nicht mehr bearbeitet werden.</p>}

                            {published && <img src={`/api/passports/${id}/qr`}
                                               alt="QR-Code" width={300}/>
                            }
                            {published && <a href={`/api/passports/${id}/qr`} download={`qr-${serialNumber}.png`}>QR-Code
                                herunterladen</a>}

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

                            <button disabled={!complete || published}
                                    onClick={publish}>Veröffentlichen
                            </button>
                            {
                                !modelLocked &&
                                <Link to={`/manufacturer/models/${modelId}`}>Modell bearbeiten</Link>
                            }
                            {
                                !published &&
                                <p>Achtung: Ungespeicherte Änderungen am Pass gehen beim Verlassen der Seite
                                    verloren</p>
                            }
                            {
                                publishingDialog && (
                                    <dialog open>
                                        <p>Pass wirklich veröffentlichen? Danach können Pass und Modell
                                            nicht mehr bearbeitet werden.</p>
                                        <button onClick={() => setPublishingDialog(false)}>Abbrechen</button>
                                        <button onClick={handlePublish}>Veröffentlichen
                                        </button>
                                    </dialog>
                                )
                            }

                        </>
                    )
            }

        </>
    );
}
