import {useEffect, useState} from "react";
import axios from "axios";
import {Link} from "react-router";
import type {PassportOverview} from "../../types/PassportOverview.ts";
import {passportStateLabels} from "../../labels/labels.ts";

export default function PassportListPage() {
    const [passports, setPassports] = useState<PassportOverview[]>([]);
    const [errorMessage, setErrorMessage] = useState("");
    const [loading, setLoading] = useState<boolean>(true);

    useEffect(() => {
        async function loadPassports() {
            try {
                const response = await axios.get('/api/passports');
                setPassports(response.data);
            } catch (error) {
                if (axios.isAxiosError(error)) {
                    setErrorMessage(error.response?.data?.detail ?? "Pässe konnten nicht geladen werden");
                }
            } finally {
                setLoading(false);
            }
        }

        void loadPassports();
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
                        <table className="wide">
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
                                    <td><span
                                        className={`state ${passport.state}`}>{passportStateLabels[passport.state]}</span>
                                    </td>
                                    <td>{new Date(passport.updatedAt).toLocaleString('de-DE')}</td>
                                    <td>
                                        <Link
                                            to={`/manufacturer/passports/${passport.id}`}>{passport.state === "PUBLISHED" ? "Anzeigen" : "Bearbeiten"}</Link>
                                    </td>
                                </tr>
                            ))}
                            </tbody>
                        </table>
                    )
            }
        </>
    );
}
