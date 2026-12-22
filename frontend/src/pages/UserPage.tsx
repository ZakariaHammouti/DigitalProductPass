import type {AppUser} from "../types/AppUser.ts";
import {useEffect, useState} from "react";
import axios from "axios";
import type {UserResponse} from "../types/UserResponse.ts";
import {Link} from "react-router";
import {accountStatusLabels, roleLabels, verificationLabels} from "../labels/labels.ts";

export default function UserPage({appUser}: { appUser: AppUser }) {

    const [userResponseList, setUserResponseList] = useState<UserResponse[]>([]);
    const [errorMessage, setErrorMessage] = useState("")
    const [toLock, setToLock] = useState<UserResponse | null>(null);

    useEffect(() => {

        axios.get('/api/admin/users')
            .then(response => {
                setUserResponseList(response.data);
            })
            .catch(error => {
                if (axios.isAxiosError(error)) {
                    setErrorMessage(error.response?.data?.detail ?? "Fehler beim Laden");
                }
            })
    }, []);

    function handleLock(userResponse: UserResponse) {
        setErrorMessage("");
        axios.put(`/api/admin/users/${userResponse.id}/lock`)
            .then(() => {
                setUserResponseList(userResponseList.map(user => {
                    if (user.id === userResponse.id) {
                        return {...user, accountStatus: 'LOCKED'};
                    }
                    return user;
                }));
                setToLock(null);
            })
            .catch(error => {
                if (axios.isAxiosError(error)) {
                    setErrorMessage(error.response?.data?.detail ?? "Fehler beim Sperren");
                }
                setToLock(null);
            });
    }

    function handleUnlock(userResponse: UserResponse) {
        setErrorMessage("");
        axios.put(`/api/admin/users/${userResponse.id}/unlock`)
            .then(() => {
                setUserResponseList(userResponseList.map(user => {
                    if (user.id === userResponse.id) {
                        return {...user, accountStatus: 'ACTIVE'};
                    }
                    return user;
                }));
            })
            .catch(error => {
                if (axios.isAxiosError(error)) {
                    setErrorMessage(error.response?.data?.detail ?? "Fehler beim Entsperren");
                }
            });
    }

    return (
        <>
            <h1>Benutzerliste</h1>
            {errorMessage && <p>{errorMessage}</p>}
            {userResponseList.length === 0 ? (
                <p>Keine Benutzer</p>
            ) : (
                <table>
                    <thead>
                    <tr>
                        <th>Benutzername</th>
                        <th>Rolle</th>
                        <th>Verifizierung</th>
                        <th>Firma</th>
                        <th>E-Mail</th>
                        <th>Kontostatus</th>
                        <th>Zuletzt angemeldet</th>
                        <th>Aktion</th>
                    </tr>
                    </thead>
                    <tbody>
                    {userResponseList.map(userResponse => (
                        <tr key={userResponse.id}>
                            <td>{userResponse.username}</td>
                            <td>{roleLabels[userResponse.role]}</td>
                            <td>{verificationLabels[userResponse.verificationStatus]}</td>
                            <td>{userResponse.company ?? "-"}</td>
                            <td>{userResponse.email ?? "-"}</td>
                            <td>{accountStatusLabels[userResponse.accountStatus]}</td>

                            <td>{userResponse.lastLoginAt ?
                                new Date(userResponse.lastLoginAt).toLocaleString('de-DE') : "Noch nie"}
                            </td>
                            <td>
                                {userResponse.accountStatus === 'ACTIVE' && userResponse.username !== appUser.username && (
                                    <button onClick={() => {
                                        setErrorMessage("");
                                        setToLock(userResponse);
                                    }}>Sperren</button>
                                )}
                                {userResponse.accountStatus === 'LOCKED' && (
                                    <button onClick={() => handleUnlock(userResponse)}>Entsperren</button>
                                )}
                            </td>
                        </tr>
                    ))}
                    </tbody>
                </table>
            )
            }

            {
                toLock && (
                    <dialog open>
                        <p>Benutzer {toLock.username} wirklich sperren?</p>
                        <button onClick={() => setToLock(null)}>Abbrechen</button>
                        <button onClick={() => handleLock(toLock)}>Sperren</button>
                    </dialog>
                )}
            <Link to="/admin">TestLink: Zurück zum Admin-Bereich</Link>
        </>
    )
}