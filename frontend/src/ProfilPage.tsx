import type {AppUser} from './AppUser'


export default function ProfilPage({appUser}: { appUser: AppUser }) {
    return (
        <>
            <h1>dein Profil</h1>
            <h2>{appUser.username}</h2>
            <p>Benutzername: {appUser.username}</p>
            <p>E-Mail: {appUser.email ?? "–"}</p>
            <p>Firma: {appUser.company ?? "–"}</p>
            <p>Rolle: {appUser.role}</p>
            <p>Kontostatus: {appUser.accountStatus}</p>
            <p>Verifizierung: {appUser.verificationStatus === 'UNVERIFIED' ?
                "Nicht verifiziert" : "Verifiziert"}</p>
            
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