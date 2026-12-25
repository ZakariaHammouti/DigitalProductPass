import PassSearch from "../../components/PassSearch.tsx";
import AboutPage from "../public/AboutPage.tsx";
import {t} from "../../types/translations.ts";

export default function AuthorityPage() {
    return (
        <>
            <h1>{t("Behörde")}</h1>
            <PassSearch/>
            <AboutPage/>
        </>
    );
}
