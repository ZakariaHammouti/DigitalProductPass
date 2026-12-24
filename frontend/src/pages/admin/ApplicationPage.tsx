import {useEffect, useState} from "react";
import type {Application} from "../../types/Application.ts";
import axios from "axios";
import {roleLabels, vatCheckLabels, verificationLabels} from "../../labels/labels.ts";
import type {VatCheckStatus} from "../../types/VatCheckStatus.ts";
import {EAR_URL, HANDELSREGISTER_URL, VIES_URL} from "../../labels/RegisterLinks.ts";

export default function ApplicationPage() {

    const [applications, setApplications] = useState<Application[]>([]);
    const [errorMessage, setErrorMessage] = useState("");
    const [toReject, setToReject] = useState<Application | null>(null);

    const [toCheck, setToCheck] = useState<Application | null>(null);
    const [vatStatus, setVatStatus] = useState<VatCheckStatus | null>(null);
    const [newCode, setNewCode] = useState<string | null>(null);
    const [loading, setLoading] = useState<boolean>(true);
    const [roleFilter, setRoleFilter] = useState("");
    const filteredApplications = applications.filter(application =>
        application.role.includes(roleFilter));

    useEffect(() => {
        void loadApplications();
    }, []);

    async function loadApplications() {
        try {
            const response = await axios.get('/api/admin/applications');
            setApplications(response.data);
        } catch (error) {
            if (axios.isAxiosError(error)) {
                setErrorMessage(error.response?.data?.detail ?? "Fehler beim Laden");
            }
        } finally {
            setLoading(false);
        }
    }

    async function handleReject(application: Application) {
        setErrorMessage("");
        try {
            await axios.put(`/api/admin/applications/${application.id}/reject`);
            setApplications(applications.filter(currentApp => currentApp.id !== application.id));
        } catch (error) {
            if (axios.isAxiosError(error)) {
                const reason = error.response?.data?.detail ?? "Server nicht erreichbar";
                setErrorMessage(`Antrag von ${application.username} konnte nicht abgelehnt werden: ${reason}`);
            }
        } finally {
            setToReject(null);
        }
    }

    async function handleVatCheck(application: Application) {
        setVatStatus(null);
        try {
            const response = await axios.get(`/api/admin/applications/${application.id}/vat-check`);
            setVatStatus(response.data.status);
        } catch {
            setVatStatus("UNAVAILABLE");
        }
    }

    async function handleCreateCode(application: Application) {
        setErrorMessage("");
        try {
            const response = await axios.post(`/api/admin/applications/${application.id}/activation-code`);
            setNewCode(response.data.activationCode);
            setToCheck(null);
            setVatStatus(null);
            await loadApplications();
        } catch (error) {
            if (axios.isAxiosError(error)) {
                setErrorMessage(error.response?.data?.detail ?? "Code konnte nicht erzeugt werden");
            }
            setToCheck(null);
            setVatStatus(null);
        }
    }

    function codeState(application: Application): string {
        if (application.activationAttempts >= 5) {
            return "5 Fehlversuche";
        }

        if (!application.activationCodeExpiresAt) {
            return "Kein Code";
        }

        const expiresAt = new Date(application.activationCodeExpiresAt);

        if (expiresAt < new Date()) {
            return "Code abgelaufen";
        }

        return `Gültig bis ${expiresAt.toLocaleDateString('de-DE')}`;
    }

    return (
        <>
            <h1> Offene Anträge</h1>
            {errorMessage && <p>{errorMessage}</p>}

            {loading ? (
                <p>Lade Anträge …</p>
            ) : applications.length === 0 ? (
                <p>Keine offenen Anträge</p>
            ) : (
                <table className="wide">
                    <thead>
                    <tr>
                        <th>Benutzername</th>
                        <th>E-Mail</th>
                        <th>Firma</th>
                        <th>
                            <label>Rolle
                                <select value={roleFilter}
                                        onChange={e => setRoleFilter(e.target.value)}>
                                    <option value="">Alle</option>
                                    <option value="MANUFACTURER">Hersteller</option>
                                    <option value="RECYCLER">Recycler</option>
                                </select>
                            </label>
                        </th>
                        <th>Verifizierung</th>
                        <th>Datum</th>
                        <th>USt-IdNr.</th>
                        <th>Handelsregister</th>
                        <th>EAR-Nummer</th>
                        <th>Aktivierungscode</th>
                        <th>Aktion</th>
                    </tr>
                    </thead>
                    <tbody>
                    {filteredApplications.map(application => (
                        <tr key={application.id}>
                            <td>{application.username}</td>
                            <td>{application.email}</td>
                            <td>{application.company}</td>
                            <td>{roleLabels[application.role]}</td>
                            <td>{verificationLabels[application.verificationStatus]}</td>
                            <td>{new Date(application.createdAt).toLocaleString('de-DE')}</td>
                            <td>{application.vatId}</td>
                            <td>{application.commercialRegisterNumber}, {application.registerCourt}</td>
                            <td>{application.earNumber ?? "–"}</td>
                            <td>{codeState(application)}</td>
                            <td>
                                <button onClick={() => setToCheck(application)}>Prüfen</button>
                                <button onClick={() => {
                                    setErrorMessage("");
                                    setToReject(application);
                                }}>Ablehnen
                                </button>
                            </td>
                        </tr>
                    ))}
                    </tbody>
                </table>
            )
            }
            {applications.length > 0 && filteredApplications.length === 0 && <p>Keine Anträge gefunden</p>}
            {toReject && (
                <dialog open>
                    <p>Antrag von {toReject.username} ablehnen? Das Konto wird dabei gelöscht,
                        Benutzername und E-Mail werden wieder frei.</p>
                    <button onClick={() => setToReject(null)}>Abbrechen</button>
                    <button onClick={() => handleReject(toReject)}>Ablehnen</button>
                </dialog>
            )}

            {toCheck && (
                <dialog open>
                    <h2>Antrag prüfen: {toCheck.company}</h2>

                    <p>
                        USt-IdNr.: {toCheck.vatId}{" "}
                        <button onClick={() => handleVatCheck(toCheck)}>Bei VIES prüfen</button>
                        {" "}
                        {vatStatus && vatCheckLabels[vatStatus]}{" "}
                        <a href={VIES_URL} target="_blank" rel="noopener noreferrer">VIES öffnen</a>
                    </p>

                    <p>
                        Handelsregister: {toCheck.commercialRegisterNumber}, {toCheck.registerCourt}{" "}
                        <a href={HANDELSREGISTER_URL} target="_blank" rel="noopener noreferrer">Handelsregister
                            öffnen</a>
                    </p>
                    <p>Unter „Normale Suche“ suchen und die Geschäftsanschrift für den Brief übernehmen.</p>

                    {toCheck.role === 'MANUFACTURER' && (
                        <>
                            <p>
                                EAR-Nummer: {toCheck.earNumber}{" "}
                                <a href={EAR_URL} target="_blank" rel="noopener noreferrer">EAR-Verzeichnis öffnen</a>
                            </p>
                            <p>Im Verzeichnis der Batteriehersteller nach der Nummer oder dem Firmennamen suchen.</p>
                        </>
                    )}

                    {toCheck.activationAttempts >= 5 && (
                        <p>Achtung: 5 Fehlversuche. Erst nach Rücksprache mit dem Bewerber einen neuen Code
                            erzeugen.</p>
                    )}
                    <button
                        onClick={() => handleCreateCode(toCheck)}>
                        Code erzeugen
                    </button>
                    <button onClick={() => {
                        setToCheck(null);
                        setVatStatus(null);
                    }}>
                        Schließen
                    </button>
                </dialog>
            )}

            {newCode && (
                <dialog open>
                    <p>Aktivierungscode: <strong>{newCode}</strong></p>
                    <p>Nur jetzt sichtbar – bitte in den Brief übernehmen.</p>
                    <button onClick={() => setNewCode(null)}>Schließen</button>
                </dialog>
            )}
        </>
    );
}
