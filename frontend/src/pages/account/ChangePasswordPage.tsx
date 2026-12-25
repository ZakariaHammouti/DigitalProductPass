import type {AppUser} from '../../types/AppUser.ts';
import {Link} from "react-router";
import {useState} from "react";
import ChangePasswordForm from "../../components/ChangePasswordForm.tsx";
import {t} from "../../types/translations.ts";

export default function ChangePasswordPage({appUser, setAppUser}: {
    appUser: AppUser;
    setAppUser: (user: AppUser) => void
}) {
    const [successMessage, setSuccessMessage] = useState<string>("");

    function handleSuccess() {
        if (appUser.mustChangePassword) {
            setAppUser({...appUser, mustChangePassword: false});
        }
        setSuccessMessage("Passwort wurde geändert");
    }

    return (
        <>
            <h1>{t("Passwort ändern")}</h1>
            {appUser.mustChangePassword && <p>{t("Bitte ändere dein Startpasswort, um vollen Zugriff zu haben.")}</p>}
            {!successMessage && <ChangePasswordForm onSuccess={handleSuccess}/>}
            {successMessage && <p style={{color: 'light-dark(blue, lightblue)'}}>{t(successMessage)}</p>}
            {!appUser.mustChangePassword && <Link to="/profil">{t("Zurück zum Profil")}</Link>}
        </>
    );
}
