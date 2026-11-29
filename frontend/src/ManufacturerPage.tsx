import type {AppUser} from './AppUser'
import ProfilPage from "./ProfilPage.tsx";


export default function ManufacturerPage({appUser}: { appUser: AppUser }) {
    return (
        <>
            <>
                <h1>Manufacturer Page</h1>
                <p>Willkommen, {appUser.username}</p>
                <ProfilPage appUser={appUser}/>
            </>
        </>
    )
}
