import {Link, useParams} from "react-router";
import {useEffect, useState} from "react";
import axios from "axios";
import type {CreatePassport} from "../../types/CreatePassport.ts";
import {t} from "../../types/translations.ts";

export default function PassportCreatePage() {

    const {id} = useParams();
    const [modelName, setModelName] = useState<string>("");
    const [serialNumber, setSerialNumber] = useState<string>("");
    const [errorMessage, setErrorMessage] = useState<string>("");
    const [loadError, setLoadError] = useState<string>("");
    const [fieldErrors, setFieldErrors] = useState<Record<string, string[]>>({});
    const [loading, setLoading] = useState<boolean>(true);
    const [created, setCreated] = useState<boolean>(false);
    const [file, setFile] = useState<File | null>(null);
    const [importError, setImportError] = useState<string>("");
    const [importErrors, setImportErrors] = useState<Record<string, string[]>>({});
    const [importMessage, setImportMessage] = useState<string>("");

    useEffect(() => {
        async function loadModel() {
            try {
                const response = await axios.get(`/api/models/${id}`);
                setModelName(response.data.name);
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

        if (serialNumber.trim() === "") {
            setFieldErrors({serialNumber: ["Seriennummer darf nicht leer sein"]});
            return;
        }

        const passportData: CreatePassport = {
            //useParam liefert string | undefined
            modelId: id ?? "",
            serialNumber: serialNumber,
        };

        try {
            await axios.post('/api/passports', passportData);
            setCreated(true);
        } catch (error) {
            if (axios.isAxiosError(error)) {
                const backendErrors = error.response?.data?.errors;
                if (backendErrors) {
                    setFieldErrors(backendErrors);
                } else if (error.response?.status === 409) {
                    setFieldErrors({serialNumber: [error.response.data.detail]});
                } else {
                    setErrorMessage(error.response?.data?.detail ?? "Fehler beim Anlegen des Passes");
                }
            }
        }
    }

    async function handleImport() {
        if (!file) {
            return;
        }
        setImportError("");
        setImportErrors({});

        const formData = new FormData();

        formData.append("file", file);
        formData.append("modelId", id ?? "");
        try {
            const response =
                await axios.post('/api/passports/import', formData);
            setImportMessage(t("{count} Pässe wurden angelegt.").replace("{count}", String(response.data)));
        } catch (error) {
            if (axios.isAxiosError(error)) {
                const backendErrors = error.response?.data?.errors;
                if (backendErrors) {
                    setImportErrors(backendErrors);
                } else {
                    setImportError(error.response?.data?.detail ?? "Fehler beim Importieren");
                }
            }
        }
    }

    if (created) {
        return (
            <>
                <h2>{t("Pass {name} wurde angelegt").replace("{name}", serialNumber)}</h2>
                <Link to="/manufacturer/models">{t("Zu meinen Modellen")}</Link>
            </>
        );
    }

    return (
        <>
            {loading
                ? <p>{t("Lade Modell …")}</p>
                : loadError
                    ? (
                        <>
                            <p style={{color: 'red'}}>{t(loadError)}</p>
                            <Link to="/manufacturer/models">{t("Zu meinen Modellen")}</Link>
                        </>
                    )
                    : (
                        <>
                            <h1>{t("Neuer Pass für {name}").replace("{name}", modelName)}</h1>
                            {errorMessage && <p style={{color: 'red'}}>{t(errorMessage)}</p>}
                            <form onSubmit={handleSubmit}>
                                <ul>
                                    <li>
                                        <label>{t("Seriennummer")}:
                                            <input value={serialNumber}
                                                   onChange={e => setSerialNumber(e.target.value)}/>
                                        </label>
                                        {fieldErrors.serialNumber &&
                                            <p style={{color: 'red'}}>{fieldErrors.serialNumber.map(message => t(message)).join(" ")}</p>}
                                    </li>
                                </ul>
                                <button type="submit">{t("Speichern")}</button>
                                <Link to="/manufacturer/models">{t("Abbrechen")}</Link>
                            </form>
                            <h2>{t("Mehrere Pässe importieren")}</h2>
                            <form>
                                <label>{t("CSV-Datei mit einer Zeile pro Produkt")}
                                    <input type="file" accept=".csv"
                                           onChange={e => setFile(e.target.files?.[0] ?? null)}/>
                                </label>
                            </form>
                            <button disabled={!file}
                                    type="button" onClick={handleImport}>{t("Importieren")}
                            </button>
                            {importError && <p style={{color: 'red'}}>{t(importError)}</p>}
                            <ul>
                                {Object.entries(importErrors).map(([row, messages]) => (
                                    <li key={row}
                                        style={{color: 'red'}}>{t(row)}: {messages.map(message => t(message)).join(", ")}</li>
                                ))}
                            </ul>
                        </>
                    )
            }
            {importMessage && (
                <dialog open>
                    <p>{importMessage}</p>
                    <Link to="/manufacturer">{t("Schließen")}</Link>
                </dialog>
            )}
        </>
    );
}
