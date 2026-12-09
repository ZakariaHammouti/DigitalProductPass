import {useEffect, useState} from "react";
import axios from "axios";
import {Link} from "react-router";
import type {Passport} from "../types/Passport.ts";

export default function PassportListPage() {
    const [passports, setPassports] = useState<Passport[]>([]);
    const [errorMessage, setErrorMessage] = useState("")
    const [loading, setLoading] = useState<boolean>(true)

    useEffect(() => {

        axios.get('/api/passports')
            .then(response => {
                setPassports(response.data);
            })
            .catch(error => {
                if (axios.isAxiosError(error)) {
                    setErrorMessage(error.response?.data?.detail ?? "Pässe konnten nicht geladen werden");
                }
            }).finally(() => setLoading(false))
    }, []);


    return (
        <>
            <h1>Meine Pässe</h1>
            {errorMessage && <p style={{color: 'red'}}>{errorMessage}</p>}

            {loading
                ? <p>Lade Pässe …</p>
                : passports.length === 0
                    ? <p>Keine Pässe vorhanden</p>
                    :
                    (
                        <table>
                            <thead>
                            <tr>
                                <th>Seriennummer</th>
                                <th>Status</th>
                                <th>Zuletzt geändert</th>
                                <th>Aktionen</th>
                            </tr>
                            </thead>
                            <tbody>
                            {passports.map(passport => (
                                <tr key={passport.id}>
                                    <td>{passport.serialNumber}</td>
                                    <td>{passport.published ?
                                        "Veröffentlicht" : "Entwurf"}</td>

                                    <td>{new Date(passport.updatedAt).toLocaleString('de-DE')}</td>
                                    <td>
                                        <Link
                                            to={`/manufacturer/passports/${passport.id}`}>{passport.published ? "Anzeigen" : "Bearbeiten"}</Link>
                                    </td>
                                </tr>
                            ))}
                            </tbody>
                        </table>
                    )
            }
            <Link to="/manufacturer">Zurück zu Hersteller-Seite</Link>
        </>
    )
}