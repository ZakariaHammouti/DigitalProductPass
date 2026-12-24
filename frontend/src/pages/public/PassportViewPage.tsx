import {useEffect, useState} from "react";
import axios from "axios";
import {useParams} from "react-router";
import type {PassportViewDto} from "../../types/PassportViewDto.ts";
import type {AppUser} from "../../types/AppUser.ts";
import {eventLabels, statusLabels} from "../../labels/labels.ts";

export default function PassportViewPage({appUser}: { appUser: AppUser | null }) {

    const [passport, setPassport] = useState<PassportViewDto | null>(null);
    const [loading, setLoading] = useState<boolean>(true);
    const [loadError, setLoadError] = useState<string>("");
    const [wasteDialog, setWasteDialog] = useState<boolean>(false);
    const [errorMessage, setErrorMessage] = useState<string>("");
    const {id} = useParams();

    const isRecycler = appUser?.role === 'RECYCLER';

    useEffect(() => {
        void loadPassport(id);
    }, [id]);

    async function loadPassport(passportId: string | undefined) {
        try {
            const response = await axios.get(`/api/view/passports/${passportId}`);
            setPassport(response.data);
        } catch (error) {
            if (axios.isAxiosError(error)) {
                setLoadError(error.response?.data?.detail ?? "Fehler beim Laden");
            }
        } finally {
            setLoading(false);
        }
    }

    if (loading) return <p>Lade Pass …</p>;
    if (loadError || !passport) return <p>{loadError}</p>;

    function openWasteDialog() {
        setWasteDialog(true);
    }

    async function handleWaste() {
        setErrorMessage("");
        try {
            await axios.post(`/api/recycler/passports/${id}/waste`);
            await loadPassport(id);
        } catch (error) {
            if (axios.isAxiosError(error)) {
                setErrorMessage(error.response?.data?.detail ?? "Fehler beim Abfall melden");
            }
        } finally {
            setWasteDialog(false);
        }
    }

    return (
        <>
            {passport.manufacturerCompany && (
                <p>Hersteller: {passport.manufacturerCompany} - geprüft</p>
            )}

            <h1> {passport.modelName} </h1>
            <p>Seriennummer: {passport.serialNumber}</p>
            <p>Status: {statusLabels[passport.status]}</p>

            {errorMessage && <p style={{color: 'red'}}>{errorMessage}</p>}

            {isRecycler && passport.status !== 'WASTE' && <button
                onClick={openWasteDialog}>Abfall melden
            </button>}

            <a href={`/api/view/passports/${id}`} download={`pass-${passport.serialNumber}.json`}>Als JSON
                herunterladen</a>

            <h2>Passdaten</h2>
            <table>
                <tbody>
                {passport.fields.map(field => (
                    <tr key={field.name}>
                        <th>{field.label}</th>
                        <td>{field.value}</td>
                    </tr>
                ))}
                </tbody>
            </table>

            <h2>Historie</h2>
            <table>
                <tbody>
                {passport.history.map(event => (
                    <tr key={event.timestamp}>
                        <th>{eventLabels[event.type]}</th>
                        <td>
                            {new Date(event.timestamp).toLocaleString('de-DE')}
                            {event.actor && ` (${event.actor})`}
                        </td>
                    </tr>
                ))}
                </tbody>
            </table>

            {
                wasteDialog && (
                    <dialog open>
                        <p>Pass wirklich als Abfall melden?
                            Das kann nicht rückgängig gemacht werden</p>
                        <button onClick={() => setWasteDialog(false)}>Abbrechen</button>
                        <button onClick={handleWaste}>Abfall melden
                        </button>
                    </dialog>
                )
            }
        </>
    );
}
