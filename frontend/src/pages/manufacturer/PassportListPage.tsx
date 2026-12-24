import {useEffect, useState} from "react";
import axios from "axios";
import {Link} from "react-router";
import type {PassportOverview} from "../../types/PassportOverview.ts";
import {passportStateLabels} from "../../labels/labels.ts";

export default function PassportListPage() {
    const [passports, setPassports] = useState<PassportOverview[]>([]);
    const [errorMessage, setErrorMessage] = useState("");
    const [search, setSearch] = useState("");
    const [stateFilter, setStateFilter] = useState("");
    const [loading, setLoading] = useState<boolean>(true);
    const [toDelete, setToDelete] = useState<PassportOverview | null>(null);
    const filteredPassports = passports.filter(passport =>
        passport.serialNumber.toLowerCase().includes(search.toLowerCase()) &&
        passport.state.toLowerCase().includes(stateFilter.toLowerCase()));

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
                                <th>
                                    <label>Seriennummer
                                        <input className={"search"} value={search}
                                               onChange={e => setSearch(e.target.value)}/>
                                    </label>
                                </th>
                                <th>
                                    <label>Status
                                        <select value={stateFilter}
                                                onChange={e => setStateFilter(e.target.value)}>
                                            <option value="">Alle</option>
                                            <option value="INCOMPLETE">Unvollständig</option>
                                            <option value="DRAFT">Entwurf</option>
                                            <option value="PUBLISHED">Veröffentlicht</option>
                                        </select></label>
                                </th>
                                <th>Zuletzt geändert</th>
                                <th className="actions">Aktionen</th>
                            </tr>
                            </thead>
                            <tbody>
                            {filteredPassports.map(passport => (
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
            {passports.length > 0 && filteredPassports.length === 0 && <p>Keine Pässe gefunden</p>}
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
