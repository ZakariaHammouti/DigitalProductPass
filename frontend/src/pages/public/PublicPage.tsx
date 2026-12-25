import PassSearch from "../../components/PassSearch.tsx";
import AboutPage from "./AboutPage.tsx";
import {t} from "../../types/translations.ts";

export default function PublicPage() {

    return (
        <>
            <h1>{t("Digitaler Produkt-Pass")}</h1>
            <PassSearch/>
            <AboutPage/>
        </>
    );
}
