import LoginPage from './pages/public/LoginPage.tsx';
import AdminPage from './pages/admin/AdminPage.tsx';
import ManufacturerPage from './pages/manufacturer/ManufacturerPage.tsx';
import RecyclerPage from './pages/recycler/RecyclerPage.tsx';
import AuthorityPage from './pages/authority/AuthorityPage.tsx';
import {Link, Navigate, Route, Routes, useLocation} from "react-router";
import {useEffect, useState} from "react";
import axios from "axios";
import type {AppUser} from "./types/AppUser.ts";
import PublicPage from "./pages/public/PublicPage.tsx";
import RegisterPage from "./pages/public/RegisterPage.tsx";
import ProfilPage from "./pages/account/ProfilPage.tsx";
import ApplicationPage from "./pages/admin/ApplicationPage.tsx";
import UserPage from "./pages/admin/UserPage.tsx";
import AuthorityCreatePage from "./pages/admin/AuthorityCreatePage.tsx";
import ModelCreatePage from "./pages/manufacturer/ModelCreatePage.tsx";
import ModelListPage from "./pages/manufacturer/ModelListPage.tsx";
import ModelEditPage from "./pages/manufacturer/ModelEditPage.tsx";
import PassportCreatePage from "./pages/manufacturer/PassportCreatePage.tsx";
import PassportListPage from "./pages/manufacturer/PassportListPage.tsx";
import PassportEditPage from "./pages/manufacturer/PassportEditPage.tsx";
import PassportViewPage from "./pages/public/PassportViewPage.tsx";
import AboutPage from "./pages/public/AboutPage.tsx";
import {roleLabels} from "./labels/labels.ts";
import ChangePasswordPage from "./pages/account/ChangePasswordPage.tsx";
import AdminActionPage from "./pages/admin/AdminActionPage.tsx";
import ForgotPasswordPage from "./pages/public/ForgotPasswordPage.tsx";
import {t} from "./types/translations.ts";
import SecondLifePage from "./pages/second-life/SecondLifePage.tsx";

function startPageFor(role: string) {
    switch (role) {
        case 'ADMIN':
            return '/admin';
        case 'MANUFACTURER':
            return '/manufacturer';
        case 'RECYCLER':
            return '/recycler';
        case 'AUTHORITY':
            return '/authority';
        case 'SECOND_LIFE':
            return '/second-life';
        default:
            return '/';
    }
}

function startsDark() {
    const savedTheme = localStorage.getItem("theme");
    if (savedTheme) {
        return savedTheme === "dark";
    }
    return window.matchMedia("(prefers-color-scheme: dark)").matches;
}

export default function App() {
    const location = useLocation();
    const [appUser, setAppUser] = useState<AppUser | null | undefined>(undefined);
    const [logoutError, setLogoutError] = useState("");
    const [darkMode, setDarkMode] = useState<boolean>(startsDark);
    const [language, setLanguage] = useState<string>(localStorage.getItem("language") ?? "de");

    useEffect(() => {
        axios.defaults.headers.common["Accept-Language"] = language;
    }, [language]);

    useEffect(() => {
        if (!appUser || appUser.role === 'ADMIN') return;

        async function checkSession() {
            try {
                await axios.get('/api/auth/me');
            } catch (error) {
                if (axios.isAxiosError(error) && error.response?.status === 401) {
                    setAppUser(null);
                }
            }
        }

        const timer = setInterval(() => void checkSession(), 30_000);

        return () => clearInterval(timer);
    }, [appUser]);

    useEffect(() => {
        async function loadAppUser() {
            try {
                const response = await axios.get('/api/auth/me');
                setAppUser(response.data);
            } catch {
                setAppUser(null);
            }
        }

        void loadAppUser();
    }, []);

    useEffect(() => {
        const interceptorId = axios.interceptors.response.use(
            response => response,
            error => {
                if (axios.isAxiosError(error) && error.response?.status === 401) {
                    setAppUser(null);
                }
                return Promise.reject(error);
            }
        );
        return () => axios.interceptors.response.eject(interceptorId);
    }, []);

    useEffect(() => {
        document.documentElement.style.colorScheme = darkMode ? "dark" : "light";
    }, [darkMode]);

    function toggleDarkMode() {
        localStorage.setItem("theme", darkMode ? "light" : "dark");
        setDarkMode(!darkMode);
    }

    function toggleLanguage() {
        const newLanguage = language === "en" ? "de" : "en";
        localStorage.setItem("language", newLanguage);
        setLanguage(newLanguage);
    }

    async function handleLogOut() {
        setLogoutError("");
        try {
            await axios.post('/api/auth/logout');
            setAppUser(null);
        } catch {
            setLogoutError("Abmelden fehlgeschlagen. Bitte erneut versuchen.");
            return;
        }

        try {
            await axios.get('/api/auth/me');
        } catch {
            // 401 ist hier normal, die Anfrage holt nur ein neues CSRF-Token
        }
    }

    if (appUser === undefined) {
        return <p>{t("Lade...")}</p>;
    }

    if (appUser?.mustChangePassword &&
        location.pathname !== "/change-password") {
        return <Navigate to="/change-password" replace/>;
    }

    return (
        <>
            <header className="switches">
                <label className="switch">{darkMode ? t("Hell") : t("Dunkel")}
                    <input type="checkbox" role="switch" checked={darkMode} onChange={toggleDarkMode}/>
                </label>
                <label className="switch">English
                    <input type="checkbox" role="switch" checked={language === "en"} onChange={toggleLanguage}/>
                </label>
            </header>

            {appUser
                ? <>
                    {!appUser.mustChangePassword &&
                        <nav>
                            <Link to={startPageFor(appUser.role)}>{t("Startseite")}</Link>
                            {appUser.role === 'MANUFACTURER' &&
                                <>
                                    <Link to="/manufacturer/models">{t("Modelle")}</Link>
                                    <Link to="/manufacturer/models/new">{t("Neues Modell")}</Link>
                                    <Link to="/manufacturer/passports">{t("Pässe")}</Link>
                                </>
                            }
                            {appUser.role === 'ADMIN' &&
                                <>
                                    <Link to="/admin/applications">{t("Anträge")}</Link>
                                    <Link to="/admin/authorities">{t("Behörden")}</Link>
                                    <Link to="/admin/users">{t("Benutzer")}</Link>
                                    <Link to="/admin/actions">{t("Protokoll")}</Link>
                                </>
                            }
                            <Link to="/profil">{t("Mein Profil")}</Link>
                            <Link to="/about">{t("Über den Batteriepass")}</Link>
                        </nav>
                    }
                    <button onClick={handleLogOut}>{t("Abmelden")}</button>
                    <p>{t("Angemeldet als")} {appUser.username} ({t(roleLabels[appUser.role])})</p>
                    {appUser.company && <p>{appUser.company}</p>}
                </>
                : <>
                    <Link to="/">{t("Startseite")}</Link>
                    <Link to="/login">{t("Anmelden")}</Link>
                    <Link to="/register">{t("Registrieren")}</Link>
                </>
            }
            {logoutError && <p style={{color: 'red'}}>{t(logoutError)}</p>}

            <Routes>
                <Route path="/" element={
                                    appUser ? <Navigate to={startPageFor(appUser.role)} replace/> : <PublicPage/>
                                }/>

                <Route path="/about" element={
                                         appUser ? <><h1>{t("Über den Batteriepass")}</h1><AboutPage/></> :
                                             <Navigate to="/" replace/>
                                     }/>
                <Route path="/p/:id" element={<PassportViewPage appUser={appUser}/>}/>

                <Route path="/register"
                       element={
                           appUser ? <Navigate to={startPageFor(appUser.role)} replace/> :
                               <RegisterPage key={location.key}/>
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
                                                     appUser?.role === 'ADMIN' ?
                                                         <AuthorityCreatePage key={location.key}/> :
                                                         <Navigate to="/" replace/>
                                                 }/>

                <Route path="/admin/actions" element={
                                                 appUser?.role === 'ADMIN' ? <AdminActionPage/> :
                                                     <Navigate to="/" replace/>
                                             }/>

                <Route path="/manufacturer" element={
                                                appUser?.role === 'MANUFACTURER' ?
                                                    <ManufacturerPage appUser={appUser}/> :
                                                    <Navigate to="/" replace/>
                                            }/>

                <Route path="/manufacturer/models/new" element={
                                                           appUser?.role === 'MANUFACTURER' ?
                                                               <ModelCreatePage key={location.key}/> :
                                                               <Navigate to="/" replace/>
                                                       }/>

                <Route path="/manufacturer/models" element={
                                                       appUser?.role === 'MANUFACTURER' ?
                                                           <ModelListPage/> :
                                                           <Navigate to="/" replace/>
                                                   }/>

                <Route path="/manufacturer/models/:id" element={
                                                           appUser?.role === 'MANUFACTURER' ?
                                                               <ModelEditPage/> :
                                                               <Navigate to="/" replace/>
                                                       }/>

                <Route path="/manufacturer/passports" element={
                                                          appUser?.role === 'MANUFACTURER' ?
                                                              <PassportListPage/> :
                                                              <Navigate to="/" replace/>
                                                      }/>

                <Route path="/manufacturer/passports/:id" element={
                                                              appUser?.role === 'MANUFACTURER' ?
                                                                  <PassportEditPage/> :
                                                                  <Navigate to="/" replace/>
                                                          }/>

                <Route path="/manufacturer/models/:id/passports/new" element={
                                                                         appUser?.role === 'MANUFACTURER' ?
                                                                             <PassportCreatePage/> :
                                                                             <Navigate to="/" replace/>
                                                                     }/>

                <Route path="/recycler" element={
                                            appUser?.role === 'RECYCLER' ? <RecyclerPage/> :
                                                <Navigate to="/" replace/>
                                        }/>

                <Route path="/second-life" element={
                                               appUser?.role === 'SECOND_LIFE' ? <SecondLifePage/> :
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

                <Route path="/change-password" element={
                                                   appUser && appUser.role !== 'ADMIN'
                                                       ? <ChangePasswordPage appUser={appUser} setAppUser={setAppUser}/>
                                                       : <Navigate to="/" replace/>
                                               }/>

                <Route path="/forgot-password"
                       element={
                           appUser ? <Navigate to={startPageFor(appUser.role)} replace/> :
                               <ForgotPasswordPage/>}/>

            </Routes>
        </>
    );
}
