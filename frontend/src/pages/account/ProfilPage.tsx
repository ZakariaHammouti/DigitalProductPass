import type {AppUser} from '../../types/AppUser.ts';
import {accountStatusLabels, roleLabels, verificationLabels} from "../../labels/labels.ts";
import {Link, useLocation} from "react-router";
import {t} from "../../types/translations.ts";

export default function ProfilPage({appUser}: { appUser: AppUser }) {

    const location = useLocation();

    return (
        <>
            <h1>{t("dein Profil")}</h1>
            {location.state?.message && <p style={{color: 'light-dark(blue, lightblue)'}}>{t(location.state.message)}</p>}
            <h2>{appUser.username}</h2>
            <p>{t("Benutzername")}: {appUser.username}</p>
            <p>{t("E-Mail")}: {appUser.email ?? "–"}</p>
            <p>{t("Firma")}: {appUser.company ?? "–"}</p>
            <p>{t("Rolle")}: {t(roleLabels[appUser.role])}</p>
            <p>{t("Kontostatus")}: {t(accountStatusLabels[appUser.accountStatus])}</p>
            <p>{t("Verifizierung")}: {t(verificationLabels[appUser.verificationStatus])}</p>

            {appUser.role !== "ADMIN" && <Link to="/change-password">{t("Passwort ändern")}</Link>}
        </>
    );
}
