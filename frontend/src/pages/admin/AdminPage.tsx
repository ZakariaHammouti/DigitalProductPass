import {t} from "../../types/translations.ts";

function AdminPage() {
    return (
        <>
            <h1>{t("Admin-Bereich")}</h1>
            <p>{t("Wähle einen Bereich aus der Navigation.")}</p>
        </>
    );
}

export default AdminPage;
