import {useEffect, useState} from "react";
import axios from "axios";
import type {ProductModel} from "../types/ProductModel.ts";
import {Link} from "react-router";

export default function ModelListPage() {
    const [models, setModels] = useState<ProductModel[]>([]);
    const [errorMessage, setErrorMessage] = useState("");
    const [loading, setLoading] = useState<boolean>(true);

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

    return (
        <>
            <h1>Meine Modelle</h1>
            {errorMessage && <p style={{color: 'red'}}>{errorMessage}</p>}

            {loading
                ? <p>Lade Modelle …</p>
                : models.length === 0
                    ? <p>Keine Modelle vorhanden</p>
                    :
                    (
                        <table>
                            <thead>
                            <tr>
                                <th>Name</th>
                                <th>Produktart</th>
                                <th>Zuletzt geändert</th>
                                <th>Aktionen</th>
                            </tr>
                            </thead>
                            <tbody>
                            {models.map(model => (
                                <tr key={model.id}>
                                    <td>{model.name}</td>
                                    <td>{model.productType}</td>
                                    <td>{new Date(model.updatedAt).toLocaleString('de-DE')}</td>
                                    <td>
                                        <Link
                                            to={`/manufacturer/models/${model.id}`}>{model.locked ? "Anzeigen" : "Bearbeiten"}</Link>
                                        <Link to={`/manufacturer/models/${model.id}/passports/new`}>Neuer Pass</Link>
                                    </td>
                                </tr>
                            ))}
                            </tbody>
                        </table>
                    )
            }
            <Link to="/manufacturer">Zurück zu Hersteller-Seite</Link>
            <Link to="/manufacturer/models/new">Neues Modell erstellen</Link>
        </>
    );
}
