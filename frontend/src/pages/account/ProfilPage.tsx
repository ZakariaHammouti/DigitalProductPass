import type {AppUser} from '../../types/AppUser.ts';
import {accountStatusLabels, roleLabels, verificationLabels} from "../../labels/labels.ts";
import {Link, useLocation} from "react-router";

export default function ProfilPage({appUser}: { appUser: AppUser }) {

    const location = useLocation();

    return (
        <>
            <h1>dein Profil</h1>
            {location.state?.message && <p style={{color: 'light-dark(blue, lightblue)'}}>{location.state.message}</p>}
            <h2>{appUser.username}</h2>
            <p>Benutzername: {appUser.username}</p>
            <p>E-Mail: {appUser.email ?? "–"}</p>
            <p>Firma: {appUser.company ?? "–"}</p>
            <p>Rolle: {roleLabels[appUser.role]}</p>
            <p>Kontostatus: {accountStatusLabels[appUser.accountStatus]}</p>
            <p>Verifizierung: {verificationLabels[appUser.verificationStatus]}</p>

            {appUser.role !== "ADMIN" && <Link to="/change-password">Passwort ändern</Link>}
        </>
    );
}
