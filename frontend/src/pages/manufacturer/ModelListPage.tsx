import {useEffect, useState} from "react";
import axios from "axios";
import {Link} from "react-router";
import {productTypeLabels} from "../../labels/labels.ts";
import type {ProductModelOverview} from "../../types/ProductModelOverview.ts";
import {t} from "../../types/translations.ts";

export default function ModelListPage() {
    const [models, setModels] = useState<ProductModelOverview[]>([]);
    const [errorMessage, setErrorMessage] = useState("");
    const [loading, setLoading] = useState<boolean>(true);
    const [toDelete, setToDelete] = useState<ProductModelOverview | null>(null);
    const [search, setSearch] = useState("");
    const filteredModels = models.filter(model =>
        model.name.toLowerCase().includes(search.toLowerCase()));

    useEffect(() => {
        async function loadModels() {
            try {
                const response = await axios.get('/api/models');
                setModels(response.data);
            } catch (error) {
                if (axios.isAxiosError(error)) {
                    setErrorMessage(error.response?.data?.detail ?? "Modelle konnten nicht geladen werden");
                }
            } finally {
                setLoading(false);
            }
        }

        void loadModels();
    }, []);

    async function handleDelete(model: ProductModelOverview) {
        try {
            await axios.delete(`/api/models/${model.id}`);
            setModels(models.filter(p => p.id !== model.id));
        } catch (error) {
            if (axios.isAxiosError(error)) {
                setErrorMessage(error.response?.data?.detail ?? "Modell konnte nicht gelöscht werden");
            }
        } finally {
            setToDelete(null);
        }
    }

    return (
        <>
            <h1>{t("Meine Modelle")}</h1>
            {errorMessage && <p style={{color: 'red'}}>{t(errorMessage)}</p>}

            {loading
                ? <p>{t("Lade Modelle …")}</p>
                : models.length === 0
                    ? <p>{t("Keine Modelle vorhanden")}</p>
                    :
                    (
                        <table className="wide">
                            <thead>
                            <tr>
                                <th>
                                    <label>Name
                                        <input className="search" value={search}
                                               onChange={e => setSearch(e.target.value)}/>
                                    </label>
                                </th>
                                <th>{t("Produktart")}</th>
                                <th>{t("Zuletzt geändert")}</th>
                                <th className="actions">{t("Aktionen")}</th>
                            </tr>
                            </thead>
                            <tbody>
                            {filteredModels.map(model => (
                                <tr key={model.id}>
                                    <td>{model.name}</td>
                                    <td>{t(productTypeLabels[model.productType] ?? model.productType)}</td>
                                    <td>{new Date(model.updatedAt).toLocaleString('de-DE')}</td>
                                    <td>
                                        <Link
                                            to={`/manufacturer/models/${model.id}`}>{model.locked ? t("Anzeigen") : t("Bearbeiten")}</Link>
                                        <Link to={`/manufacturer/models/${model.id}/passports/new`}>{t("Neuer Pass")}</Link>
                                        <button disabled={model.hasPassports}
                                                onClick={() => {
                                                    setErrorMessage("");
                                                    setToDelete(model);
                                                }}>{t("Löschen")}
                                        </button>
                                    </td>
                                </tr>
                            ))}
                            </tbody>
                        </table>
                    )
            }
            {models.length > 0 && filteredModels.length === 0 && <p>{t("Keine Modelle gefunden")}</p>}
            {toDelete && (
                <dialog open>
                    <p>{t("Modell {name} wirklich löschen? Das kann nicht rückgängig gemacht werden.")
                        .replace("{name}", toDelete.name)}</p>
                    <button onClick={() => setToDelete(null)}>{t("Abbrechen")}</button>
                    <button onClick={() => handleDelete(toDelete)}>{t("Löschen")}</button>
                </dialog>
            )}
        </>
    );
}
