import type {AppUser} from '../../types/AppUser.ts';
import axios from "axios";
import {useEffect, useState} from "react";
import type {PassportOverview} from "../../types/PassportOverview.ts";
import {passportStateLabels} from "../../labels/labels.ts";
import type {ProductModelOverview} from "../../types/ProductModelOverview.ts";

export default function ManufacturerPage({appUser}: { appUser: AppUser }) {

    const [models, setModels] = useState<ProductModelOverview[]>([]);
    const [passports, setPassports] = useState<PassportOverview[]>([]);
    const [errorMessage, setErrorMessage] = useState<string>("");
    const [loading, setLoading] = useState<boolean>(true);

    useEffect(() => {
        async function loadData() {
            try {
                const [modelsResponse, passportsResponse] = await Promise.all([
                    axios.get('/api/models'),
                    axios.get('/api/passports')
                ]);
                setModels(modelsResponse.data);
                setPassports(passportsResponse.data);
            } catch (error) {
                if (axios.isAxiosError(error)) {
                    setErrorMessage(error.response?.data?.detail ?? "Daten konnten nicht geladen werden");
                }
            } finally {
                setLoading(false);
            }
        }

        void loadData();
    }, []);

    return (
        <>
            <>
                <h1>Hersteller-Bereich</h1>
                {errorMessage && <p style={{color: 'red'}}>{errorMessage}</p>}
                <p>Willkommen, {appUser.username}</p>
                {loading
                    ? <p>Lade...</p>
                    :
                    (
                        <>
                            <h2>Meine Modelle</h2>
                            <table>
                                <thead>
                                <tr>
                                    <th>Übersicht</th>
                                    <th>Anzahl</th>
                                </tr>
                                </thead>

                                <tbody>
                                <tr>
                                    <td>Modelle</td>
                                    <td>{models.length}</td>
                                </tr>
                                </tbody>
                            </table>

                            <h2>Meine Pässe</h2>
                            <table>
                                <thead>
                                <tr>
                                    <th>Übersicht</th>
                                    <th>Anzahl</th>
                                </tr>
                                </thead>
                                <tbody>
                                <tr>
                                    <td>Pässe gesamt</td>
                                    <td>{passports.length}</td>
                                </tr>
                                <tr>
                                    <td>{passportStateLabels.INCOMPLETE}</td>
                                    <td>{passports.filter(passport => passport.state === "INCOMPLETE").length}</td>
                                </tr>
                                <tr>
                                    <td>{passportStateLabels.DRAFT}</td>
                                    <td>{passports.filter(passport => passport.state === "DRAFT").length}</td>
                                </tr>
                                <tr>
                                    <td>{passportStateLabels.PUBLISHED}</td>
                                    <td>{passports.filter(passport => passport.state === "PUBLISHED").length}</td>
                                </tr>
                                </tbody>
                            </table>
                        </>
                    )
                }
            </>
        </>
    );
}
