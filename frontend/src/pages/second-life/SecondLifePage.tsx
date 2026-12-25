import PassSearch from "../../components/PassSearch.tsx";
import AboutPage from "../public/AboutPage.tsx";
import {t} from "../../types/translations.ts";

export default function SecondLifePage() {
    return (
        <>
            <h1>{t("Aufbereiter/Umnutzer")}</h1>
            <PassSearch/>
            <AboutPage/>
        </>
    );
}
