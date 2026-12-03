import LoginPage from './LoginPage'
import AdminPage from './AdminPage'
import ManufacturerPage from './ManufacturerPage'
import RecyclerPage from './RecyclerPage'
import AuthorityPage from './AuthorityPage'
import {Routes, Route, Navigate, Link} from "react-router";
import {useEffect, useState} from "react";
import axios from "axios";
import type {AppUser} from "./AppUser.ts";
import PublicPage from "./Public.tsx";
import RegisterPage from "./RegisterPage.tsx";
import ProfilPage from "./ProfilPage.tsx";
import ApplicationPage from "./ApplicationPage.tsx";
import UserPage from "./UserPage.tsx";
import AuthorityCreatePage from "./AuthorityCreatePage.tsx";
import ModelCreatePage from "./ModelCreatePage.tsx";

function startPageFor(role: string) {
    switch (role) {
        case 'ADMIN':
            return '/admin'
        case 'MANUFACTURER':
            return '/manufacturer'
        case 'RECYCLER':
            return '/recycler'
        case 'AUTHORITY':
            return '/authority'
        default:
            return '/'
    }
}

export default function App() {

    const [appUser, setAppUser] = useState<AppUser | null | undefined>(undefined);
    const [logoutError, setLogoutError] = useState("")

    useEffect(() => {
        // nur prüfen, wenn jemand angemeldet ist
        // und nicht Admin, da Admins nicht gesperrt werden können
        if (!appUser || appUser.role === 'ADMIN') return;

        const timer = setInterval(() => {
            axios.get('/api/auth/me')
                .catch(error => {
                    if (axios.isAxiosError(error) && error.response?.status === 401) {
                        setAppUser(null);
                    }
                });
        }, 30_000);

        return () => clearInterval(timer);
    }, [appUser]);

    useEffect(() => {
        axios.get('/api/auth/me')
            .then(response => {
                setAppUser(response.data);
            })
            .catch(() => {
                setAppUser(null)
            })
    }, [])

    function handleLogOut() {
        setLogoutError("")
        axios.post('/api/auth/logout')
            .then(() => {
                setAppUser(null)
            })
            .catch(() =>
                setLogoutError("Abmelden fehlgeschlagen. Bitte erneut versuchen."))
    }

    if (appUser === undefined) return <p>Lade...</p>

    return (
        <>
            {appUser
                ? <>
                    <Link to="/profil">Mein Profil</Link>
                    <button onClick={handleLogOut}>Abmelden</button>
                </>
                : <> <Link to="/login">Anmelden</Link>
                    <Link to="/register">Registrieren</Link>
                </>
            }

            {logoutError && <p style={{color: 'red'}}>{logoutError}</p>}

            <Routes>
                <Route path="/" element={<PublicPage/>}/>
                <Route path="/register"
                       element={
                           appUser ? <Navigate to={startPageFor(appUser.role)} replace/> :
                               <RegisterPage/>
                       }/>

                <Route path="/login"
                       element={
                           appUser ? <Navigate to={startPageFor(appUser.role)} replace/> :
                               <LoginPage setAppUser={setAppUser}/>}/>

                <Route path="/admin" element={
                                         appUser?.role === 'ADMIN' ? <AdminPage/> : <Navigate to="/" replace/>
                                     }/>
                <Route path="/admin/applications" element={
                                                      appUser?.role === 'ADMIN' ? <ApplicationPage/> :
                                                          <Navigate to="/" replace/>
                                                  }/>

                <Route path="/admin/users" element={
                                               appUser?.role === 'ADMIN' ? <UserPage appUser={appUser}/> :
                                                   <Navigate to="/" replace/>
                                           }/>
                <Route path="/admin/authorities" element={
                                                     appUser?.role === 'ADMIN' ? <AuthorityCreatePage/> :
                                                         <Navigate to="/" replace/>
                                                 }/>

                <Route path="/manufacturer" element={
                                                appUser?.role === 'MANUFACTURER' ?
                                                    <ManufacturerPage appUser={appUser}/> :
                                                    <Navigate to="/" replace/>
                                            }/>
                <Route path="/manufacturer/models" element={
                                                       appUser?.role === 'MANUFACTURER' ?
                                                           <ModelCreatePage/> :
                                                           <Navigate to="/" replace/>
                                                   }/>

                <Route path="/recycler" element={
                                            appUser?.role === 'RECYCLER' ? <RecyclerPage/> :
                                                <Navigate to="/" replace/>
                                        }/>

                <Route path="/authority" element={
                                             appUser?.role === 'AUTHORITY' ? <AuthorityPage/> :
                                                 <Navigate to="/" replace/>
                                         }/>

                <Route path="/profil" element={
                                          appUser ? <ProfilPage appUser={appUser}/> :
                                              <Navigate to="/" replace/>
                                      }/>
            </Routes>
        </>
    )
}