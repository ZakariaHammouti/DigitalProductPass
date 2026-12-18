import {useEffect, useState} from "react";
import type {Application} from "../types/Application.ts";
import axios from "axios";
import {Link} from "react-router";
import {roleLabels, verificationLabels} from "../labels/labels.ts";

export default function ApplicationPage() {

    const [applications, setApplications] = useState<Application[]>([]);
    const [errorMessage, setErrorMessage] = useState("")
    const [toReject, setToReject] = useState<Application | null>(null);

    useEffect(() => {

        axios.get('/api/admin/applications')
            .then(response => {
                setApplications(response.data);
            })
            .catch(error => {
                if (axios.isAxiosError(error)) {
                    setErrorMessage(error.response?.data?.detail ?? "Fehler beim Laden");
                }
            })
    }, []);

    function handleApprove(id: string) {
        setErrorMessage("");
        axios.put(`/api/admin/applications/${id}/approve`)
            .then(() => {
                setApplications(applications.filter(application => application.id !== id));
            })
            .catch(error => {
                if (axios.isAxiosError(error)) {
                    setErrorMessage(error.response?.data?.detail ?? "Fehler beim Freigeben");
                }
            });
    }

    function handleReject(application: Application) {
        setErrorMessage("");

        axios.put(`/api/admin/applications/${application.id}/reject`)
            .then(() => {
                setApplications(applications.filter(currentApp => currentApp.id !== application.id));
                setToReject(null);
            })
            .catch(error => {
                if (axios.isAxiosError(error)) {
                    const reason = error.response?.data?.detail ?? "Server nicht erreichbar";
                    setErrorMessage(`Antrag von ${application.username} konnte nicht abgelehnt werden: ${reason}`);
                }
                setToReject(null);
            });

    }

    return (
        <>

            <h1> Offene Anträge</h1>
            {errorMessage && <p>{errorMessage}</p>}

            {applications.length === 0 ? (
                <p>Keine offenen Anträge</p>
            ) : (
                <table>
                    <thead>
                    <tr>
                        <th>Benutzername</th>
                        <th>E-Mail</th>
                        <th>Firma</th>
                        <th>Rolle</th>
                        <th>Verifizierung</th>
                        <th>Datum</th>
                        <th>USt-IdNr.</th>
                        <th>Handelsregister</th>
                        <th>EAR-Nummer</th>
                        <th>Aktion</th>
                    </tr>
                    </thead>
                    <tbody>
                    {applications.map(application => (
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
                            <td>
                                <button onClick={() => handleApprove(application.id)}>Freigeben</button>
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

            {
                toReject && (
                    <dialog open>
                        <p>Antrag von {toReject.username} wirklich ablehnen?</p>
                        <button onClick={() => setToReject(null)}>Abbrechen</button>
                        <button onClick={() => handleReject(toReject)}>Ablehnen</button>
                    </dialog>
                )}

            <Link to="/admin">TestLink: Link zu Admin-Seite</Link>
        </>
    )
}