import {useEffect, useState} from "react";
import axios from "axios";
import type {AdminAction} from "../types/AdminActionType.ts";
import {adminActionLabels} from "../labels/labels.ts";
import {Link} from "react-router";

export default function AdminActionPage() {

    const [adminActionList, setAdminActionList] = useState<AdminAction[]>([]);
    const [errorMessage, setErrorMessage] = useState("");

    useEffect(() => {
        async function loadAdminActions() {
            try {
                const response = await axios.get('/api/admin/actions');
                setAdminActionList(response.data);
            } catch (error) {
                if (axios.isAxiosError(error)) {
                    setErrorMessage(error.response?.data?.detail ??
                        "Protokoll konnte nicht geladen werden");
                }
            }
        }

        void loadAdminActions();
    }, []);

    return (
        <>
            <h1>Protokoll</h1>
            {errorMessage && <p>{errorMessage}</p>}
            {adminActionList.length === 0 ? (
                <p>Keine Aktionen</p>
            ) : (
                <table>
                    <thead>
                    <tr>
                        <th>Benutzername</th>
                        <th>Firma</th>
                        <th>Aktion</th>
                        <th>Datum</th>
                    </tr>
                    </thead>
                    <tbody>
                    {adminActionList.map(adminAction => (
                        <tr key={adminAction.id}>
                            <td>{adminAction.targetUsername}</td>
                            <td>{adminAction.targetCompany ?? "-"}</td>
                            <td>{adminActionLabels[adminAction.type]}</td>
                            <td>{new Date(adminAction.createdAt).toLocaleString('de-DE')}</td>
                        </tr>
                    ))}
                    </tbody>
                </table>
            )
            }
            <Link to="/admin">TestLink: Zurück zum Admin-Bereich</Link>
        </>
    );

}
