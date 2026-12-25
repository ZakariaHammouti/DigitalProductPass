import {useEffect, useState} from "react";
import type {Application} from "../../types/Application.ts";
import axios from "axios";
import {roleLabels, vatCheckLabels, verificationLabels} from "../../labels/labels.ts";
import type {VatCheckStatus} from "../../types/VatCheckStatus.ts";
import {EAR_URL, HANDELSREGISTER_URL, VIES_URL} from "../../labels/RegisterLinks.ts";
import {t} from "../../types/translations.ts";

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
                setErrorMessage(t("Antrag von {name} konnte nicht abgelehnt werden").replace("{name}", application.username) +
                    `: ${t(reason)}`);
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

        return `${t("Gültig bis")} ${expiresAt.toLocaleDateString('de-DE')}`;
    }

    return (
        <>
            <h1> {t("Offene Anträge")}</h1>
            {errorMessage && <p>{t(errorMessage)}</p>}

            {loading ? (
                <p>{t("Lade Anträge …")}</p>
            ) : applications.length === 0 ? (
                <p>{t("Keine offenen Anträge")}</p>
            ) : (
                <table className="wide">
                    <thead>
                    <tr>
                        <th>{t("Benutzername")}</th>
                        <th>{t("E-Mail")}</th>
                        <th>{t("Firma")}</th>
                        <th>
                            <label>{t("Rolle")}
                                <select value={roleFilter}
                                        onChange={e => setRoleFilter(e.target.value)}>
                                    <option value="">{t("Alle")}</option>
                                    <option value="MANUFACTURER">{t("Hersteller")}</option>
                                    <option value="RECYCLER">Recycler</option>
                                    <option value="SECOND_LIFE">{t("Aufbereiter/Umnutzer")}</option>
                                </select>
                            </label>
                        </th>
                        <th>{t("Verifizierung")}</th>
                        <th>{t("Datum")}</th>
                        <th>{t("USt-IdNr.")}</th>
                        <th>{t("Handelsregister")}</th>
                        <th>{t("EAR-Nummer")}</th>
                        <th>{t("Aktivierungscode")}</th>
                        <th>{t("Aktion")}</th>
                    </tr>
                    </thead>
                    <tbody>
                    {filteredApplications.map(application => (
                        <tr key={application.id}>
                            <td>{application.username}</td>
                            <td>{application.email}</td>
                            <td>{application.company}</td>
                            <td>{t(roleLabels[application.role])}</td>
                            <td>{t(verificationLabels[application.verificationStatus])}</td>
                            <td>{new Date(application.createdAt).toLocaleString('de-DE')}</td>
                            <td>{application.vatId}</td>
                            <td>{application.commercialRegisterNumber}, {application.registerCourt}</td>
                            <td>{application.earNumber ?? "–"}</td>
                            <td>{t(codeState(application))}</td>
                            <td>
                                <button onClick={() => setToCheck(application)}>{t("Prüfen")}</button>
                                <button onClick={() => {
                                    setErrorMessage("");
                                    setToReject(application);
                                }}>{t("Ablehnen")}
                                </button>
                            </td>
                        </tr>
                    ))}
                    </tbody>
                </table>
            )
            }
            {applications.length > 0 && filteredApplications.length === 0 && <p>{t("Keine Anträge gefunden")}</p>}
            {toReject && (
                <dialog open>
                    <p>{t("Antrag von {name} ablehnen? Das Konto wird dabei gelöscht, Benutzername und E-Mail werden wieder frei.")
                        .replace("{name}", toReject.username)}</p>
                    <button onClick={() => setToReject(null)}>{t("Abbrechen")}</button>
                    <button onClick={() => handleReject(toReject)}>{t("Ablehnen")}</button>
                </dialog>
            )}

            {toCheck && (
                <dialog open>
                    <h2>{t("Antrag prüfen")}: {toCheck.company}</h2>

                    <p>
                        {t("USt-IdNr.")}: {toCheck.vatId}{" "}
                        <button onClick={() => handleVatCheck(toCheck)}>{t("Bei VIES prüfen")}</button>
                        {" "}
                        {vatStatus && t(vatCheckLabels[vatStatus])}{" "}
                        <a href={VIES_URL} target="_blank" rel="noopener noreferrer">{t("VIES öffnen")}</a>
                    </p>

                    <p>
                        {t("Handelsregister")}: {toCheck.commercialRegisterNumber}, {toCheck.registerCourt}{" "}
                        <a href={HANDELSREGISTER_URL} target="_blank"
                           rel="noopener noreferrer">{t("Handelsregister öffnen")}</a>
                    </p>
                    <p>{t("Unter „Normale Suche“ suchen und die Geschäftsanschrift für den Brief übernehmen.")}</p>

                    {toCheck.role === 'MANUFACTURER' && (
                        <>
                            <p>
                                {t("EAR-Nummer")}: {toCheck.earNumber}{" "}
                                <a href={EAR_URL} target="_blank"
                                   rel="noopener noreferrer">{t("EAR-Verzeichnis öffnen")}</a>
                            </p>
                            <p>{t("Im Verzeichnis der Batteriehersteller nach der Nummer oder dem Firmennamen suchen.")}</p>
                        </>
                    )}

                    {toCheck.activationAttempts >= 5 && (
                        <p>{t("Achtung: 5 Fehlversuche. Erst nach Rücksprache mit dem Bewerber einen neuen Code erzeugen.")}</p>
                    )}
                    <button
                        onClick={() => handleCreateCode(toCheck)}>
                        {t("Code erzeugen")}
                    </button>
                    <button onClick={() => {
                        setToCheck(null);
                        setVatStatus(null);
                    }}>
                        {t("Schließen")}
                    </button>
                </dialog>
            )}

            {newCode && (
                <dialog open>
                    <p>{t("Aktivierungscode")}: <strong>{newCode}</strong></p>
                    <p>{t("Nur jetzt sichtbar – bitte in den Brief übernehmen.")}</p>
                    <button onClick={() => setNewCode(null)}>{t("Schließen")}</button>
                </dialog>
            )}
        </>
    );
}
