import {useEffect, useState} from "react";
import axios from "axios";
import {Link} from "react-router";
import type {PassportOverview} from "../../types/PassportOverview.ts";
import {passportStateLabels} from "../../labels/labels.ts";

export default function PassportListPage() {
    const [passports, setPassports] = useState<PassportOverview[]>([]);
    const [errorMessage, setErrorMessage] = useState("");
    const [loading, setLoading] = useState<boolean>(true);
    const [toDelete, setToDelete] = useState<PassportOverview | null>(null);

    useEffect(() => {
        async function loadPassports() {
            try {
                const response = await axios.get('/api/passports');
                setPassports(response.data);
            } catch (error) {
                if (axios.isAxiosError(error)) {
                    setErrorMessage(error.response?.data?.detail ?? "Pässe konnten nicht geladen werden");
                }
            } finally {
                setLoading(false);
            }
        }

        void loadPassports();
    }, []);

    async function handleDelete(passport: PassportOverview) {
        try {
            await axios.delete(`/api/passports/${passport.id}`);
            setPassports(passports.filter(p => p.id !== passport.id));
        } catch (error) {
            if (axios.isAxiosError(error)) {
                setErrorMessage(error.response?.data?.detail ?? "Pass konnte nicht gelöscht werden");
            }
        } finally {
            setToDelete(null);
        }
    }

    return (
        <>
            <h1>Meine Pässe</h1>
            {errorMessage && <p style={{color: 'red'}}>{errorMessage}</p>}

            {loading
                ? <p>Lade Pässe …</p>
                : passports.length === 0
                    ? <p>Keine Pässe vorhanden</p>
                    :
                    (
                        <table className="wide">
                            <thead>
                            <tr>
                                <th>Seriennummer</th>
                                <th>Status</th>
                                <th>Zuletzt geändert</th>
                                <th className="actions">Aktionen</th>
                            </tr>
                            </thead>
                            <tbody>
                            {passports.map(passport => (
                                <tr key={passport.id}>
                                    <td>{passport.serialNumber}</td>
                                    <td><span
                                        className={`state ${passport.state}`}>{passportStateLabels[passport.state]}</span>
                                    </td>
                                    <td>{new Date(passport.updatedAt).toLocaleString('de-DE')}</td>
                                    <td>
                                        <Link
                                            to={`/manufacturer/passports/${passport.id}`}>{passport.state === "PUBLISHED" ? "Anzeigen" : "Bearbeiten"}</Link>
                                        <button disabled={passport.state === "PUBLISHED"}
                                                onClick={() => {
                                                    setErrorMessage("");
                                                    setToDelete(passport);
                                                }}>Löschen
                                        </button>
                                    </td>
                                </tr>
                            ))}
                            </tbody>
                        </table>
                    )
            }
            {toDelete && (
                <dialog open>
                    <p>Pass {toDelete.serialNumber} wirklich löschen? Das kann nicht rückgängig gemacht werden.</p>
                    <button onClick={() => setToDelete(null)}>Abbrechen</button>
                    <button onClick={() => handleDelete(toDelete)}>Löschen</button>
                </dialog>
            )}
        </>
    );
}
