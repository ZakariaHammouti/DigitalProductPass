import type {AppUser} from "../../types/AppUser.ts";
import {useEffect, useState} from "react";
import axios from "axios";
import type {UserResponse} from "../../types/UserResponse.ts";
import {accountStatusLabels, roleLabels, verificationLabels} from "../../labels/labels.ts";
import {t} from "../../types/translations.ts";

export default function UserPage({appUser}: { appUser: AppUser }) {

    const [userResponseList, setUserResponseList] = useState<UserResponse[]>([]);
    const [errorMessage, setErrorMessage] = useState("");
    const [toLock, setToLock] = useState<UserResponse | null>(null);
    const [loading, setLoading] = useState<boolean>(true);
    const [search, setSearch] = useState("");
    const [roleFilter, setRoleFilter] = useState("");
    const filteredUsers = userResponseList.filter(user =>
        user.username.toLowerCase().includes(search.toLowerCase()) &&
        user.role.includes(roleFilter));

    useEffect(() => {
        async function loadUsers() {
            try {
                const response = await axios.get('/api/admin/users');
                setUserResponseList(response.data);
            } catch (error) {
                if (axios.isAxiosError(error)) {
                    setErrorMessage(error.response?.data?.detail ?? "Fehler beim Laden");
                }
            } finally {
                setLoading(false);
            }
        }

        void loadUsers();
    }, []);

    async function handleLock(userResponse: UserResponse) {
        setErrorMessage("");
        try {
            await axios.put(`/api/admin/users/${userResponse.id}/lock`);
            setUserResponseList(userResponseList.map(user => {
                if (user.id === userResponse.id) {
                    return {...user, accountStatus: 'LOCKED'};
                }
                return user;
            }));
        } catch (error) {
            if (axios.isAxiosError(error)) {
                setErrorMessage(error.response?.data?.detail ?? "Fehler beim Sperren");
            }
        } finally {
            setToLock(null);
        }
    }

    async function handleUnlock(userResponse: UserResponse) {
        setErrorMessage("");
        try {
            await axios.put(`/api/admin/users/${userResponse.id}/unlock`);
            setUserResponseList(userResponseList.map(user => {
                if (user.id === userResponse.id) {
                    return {...user, accountStatus: 'ACTIVE'};
                }
                return user;
            }));
        } catch (error) {
            if (axios.isAxiosError(error)) {
                setErrorMessage(error.response?.data?.detail ?? "Fehler beim Entsperren");
            }
        }
    }

    return (
        <>
            <h1>{t("Benutzerliste")}</h1>
            {errorMessage && <p>{t(errorMessage)}</p>}
            {loading ? (
                <p>{t("Lade Benutzer …")}</p>
            ) : userResponseList.length === 0 ? (
                <p>{t("Keine Benutzer")}</p>
            ) : (
                <table className="wide">
                    <thead>
                    <tr>
                        <th>
                            <label>{t("Benutzername")}
                                <input className="search" value={search}
                                       onChange={e => setSearch(e.target.value)}/>
                            </label>
                        </th>
                        <th>
                            <label>{t("Rolle")}
                                <select value={roleFilter}
                                        onChange={e => setRoleFilter(e.target.value)}>
                                    <option value="">{t("Alle")}</option>
                                    <option value="ADMIN">Admin</option>
                                    <option value="MANUFACTURER">{t("Hersteller")}</option>
                                    <option value="RECYCLER">Recycler</option>
                                    <option value="AUTHORITY">{t("Behörde")}</option>
                                    <option value="SECOND_LIFE">{t("Aufbereiter/Umnutzer")}</option>
                                </select>
                            </label>
                        </th>
                        <th>{t("Verifizierung")}</th>
                        <th>{t("Firma")}</th>
                        <th>{t("E-Mail")}</th>
                        <th>{t("Kontostatus")}</th>
                        <th>{t("Zuletzt angemeldet")}</th>
                        <th>{t("Aktion")}</th>
                    </tr>
                    </thead>
                    <tbody>
                    {filteredUsers.map(userResponse => (
                        <tr key={userResponse.id}>
                            <td>{userResponse.username}</td>
                            <td>{t(roleLabels[userResponse.role])}</td>
                            <td>{t(verificationLabels[userResponse.verificationStatus])}</td>
                            <td>{userResponse.company ?? "-"}</td>
                            <td>{userResponse.email ?? "-"}</td>
                            <td>{t(accountStatusLabels[userResponse.accountStatus])}</td>

                            <td>{userResponse.lastLoginAt ?
                                new Date(userResponse.lastLoginAt).toLocaleString('de-DE') : t("Noch nie")}
                            </td>
                            <td>
                                {userResponse.accountStatus === 'ACTIVE' && userResponse.username !== appUser.username && (
                                    <button onClick={() => {
                                        setErrorMessage("");
                                        setToLock(userResponse);
                                    }}>{t("Sperren")}</button>
                                )}
                                {userResponse.accountStatus === 'LOCKED' && (
                                    <button onClick={() => handleUnlock(userResponse)}>{t("Entsperren")}</button>
                                )}
                            </td>
                        </tr>
                    ))}
                    </tbody>
                </table>
            )
            }
            {userResponseList.length > 0 && filteredUsers.length === 0 && <p>{t("Keine Benutzer gefunden")}</p>}
            {toLock && (
                <dialog open>
                    <p>{t("Benutzer {name} wirklich sperren?").replace("{name}", toLock.username)}</p>
                    <button onClick={() => setToLock(null)}>{t("Abbrechen")}</button>
                    <button onClick={() => handleLock(toLock)}>{t("Sperren")}</button>
                </dialog>)
            }
        </>
    );
}
