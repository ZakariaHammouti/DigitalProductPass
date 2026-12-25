import {useEffect, useState} from "react";
import axios from "axios";
import type {AdminAction} from "../../types/AdminActionType.ts";
import {adminActionLabels} from "../../labels/labels.ts";
import {t} from "../../types/translations.ts";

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
            <h1>{t("Protokoll")}</h1>
            {errorMessage && <p>{t(errorMessage)}</p>}
            {adminActionList.length === 0 ? (
                <p>{t("Keine Aktionen")}</p>
            ) : (
                <table className="wide">
                    <thead>
                    <tr>
                        <th>{t("Benutzername")}</th>
                        <th>{t("Firma")}</th>
                        <th>{t("Aktion")}</th>
                        <th>{t("Datum")}</th>
                    </tr>
                    </thead>
                    <tbody>
                    {adminActionList.map(adminAction => (
                        <tr key={adminAction.id}>
                            <td>{adminAction.targetUsername}</td>
                            <td>{adminAction.targetCompany ?? "-"}</td>
                            <td>{t(adminActionLabels[adminAction.type])}</td>
                            <td>{new Date(adminAction.createdAt).toLocaleString('de-DE')}</td>
                        </tr>
                    ))}
                    </tbody>
                </table>
            )
            }
        </>
    );
}
