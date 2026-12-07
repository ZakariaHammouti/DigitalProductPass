import type {AppUser} from '../types/AppUser.ts'
import ProfilPage from "./ProfilPage.tsx";
import {Link} from "react-router";


export default function ManufacturerPage({appUser}: { appUser: AppUser }) {
    return (
        <>
            <>
                <h1>Manufacturer Page</h1>
                <p>Willkommen, {appUser.username}</p>
                <ProfilPage appUser={appUser}/>
                <Link to="/manufacturer/models/new">Neues Modell erstellen</Link>
                <Link to="/manufacturer/models">Modellliste</Link>
                <Link to="/manufacturer/passports">Meine Pässe</Link>
            </>
        </>
    )
}
