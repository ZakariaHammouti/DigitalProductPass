import type {AppUser} from '../types/AppUser.ts'
import {accountStatusLabels, roleLabels, verificationLabels} from "../labels/labels.ts";


export default function ProfilPage({appUser}: { appUser: AppUser }) {
    return (
        <>
            <h1>dein Profil</h1>
            <h2>{appUser.username}</h2>
            <p>Benutzername: {appUser.username}</p>
            <p>E-Mail: {appUser.email ?? "–"}</p>
            <p>Firma: {appUser.company ?? "–"}</p>
            <p>Rolle: {roleLabels[appUser.role]}</p>
            <p>Kontostatus: {accountStatusLabels[appUser.accountStatus]}</p>
            <p>Verifizierung: {verificationLabels[appUser.verificationStatus]}</p>

            {appUser.verificationStatus === 'UNVERIFIED' && (
                <p>
                    <button disabled>Verifizieren</button>
                    bald verfügbar
                </p>
            )}

            <p></p>
        </>
    )
}