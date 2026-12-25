import {useEffect, useState} from "react";
import axios from "axios";
import {Link, useParams} from "react-router";
import type {PassportViewDto} from "../../types/PassportViewDto.ts";
import type {AppUser} from "../../types/AppUser.ts";
import {eventLabels, statusLabels} from "../../labels/labels.ts";
import {t} from "../../types/translations.ts";
import FollowUpDialog from "../second-life/FollowUpDialog.tsx";

export default function PassportViewPage({appUser}: { appUser: AppUser | null }) {

    const [passport, setPassport] = useState<PassportViewDto | null>(null);
    const [loading, setLoading] = useState<boolean>(true);
    const [loadError, setLoadError] = useState<string>("");
    const [wasteDialog, setWasteDialog] = useState<boolean>(false);
    const [errorMessage, setErrorMessage] = useState<string>("");
    const [followUpDialog, setFollowUpDialog] = useState<boolean>(false);
    const {id} = useParams();

    const isRecycler = appUser?.role === 'RECYCLER';
    const isSecondLife = appUser?.role === 'SECOND_LIFE';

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

    if (loading) return <p>{t("Lade Pass …")}</p>;
    if (loadError || !passport) return <p>{t(loadError)}</p>;

    function openWasteDialog() {
        setWasteDialog(true);
    }

    function openFollowUpDialog() {
        setFollowUpDialog(true);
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

    const isOwnFollowUp = isSecondLife && passport.status === 'REFURBISHED'
        && passport.manufacturerCompany === appUser?.company;

    return (
        <>
            {passport.manufacturerCompany && (
                <p>{t("Hersteller")}: {passport.manufacturerCompany} - {t("geprüft")}</p>
            )}

            <h1> {passport.modelName} </h1>
            {passport.hasImage && <img src={`/api/view/passports/${passport.id}/image`} alt={passport.modelName}
                                       className="product-image"/>}
            <p>{t("Seriennummer")}: {passport.serialNumber}</p>
            <p>Status: {t(statusLabels[passport.status])}</p>
            {passport.newUsage && <p>{t("Neue Verwendung")}: {passport.newUsage}</p>}

            {passport.successorId && <p>{t("Dieses Produkt wurde aufbereitet.")}</p>}
            {errorMessage && <p style={{color: 'red'}}>{t(errorMessage)}</p>}

            {isRecycler && passport.status !== 'WASTE' && !passport.successorId && (
                <button onClick={openWasteDialog}>{t("Abfall melden")}</button>
            )}

            {isSecondLife && passport.status === 'ORIGINAL' && !passport.successorId && (
                <button onClick={openFollowUpDialog}>{t("Folgepass anlegen")}</button>
            )}

            <a href={`/api/view/passports/${id}`}
               download={`pass-${passport.serialNumber}.json`}>{t("Als JSON herunterladen")}</a>

            {passport.predecessorId && <Link to={`/p/${passport.predecessorId}`}>{t("Zum alten Pass")}</Link>}
            {passport.successorId && <Link to={`/p/${passport.successorId}`}>{t("Zum neuen Pass")}</Link>}
            {isOwnFollowUp && <a href={`/api/second-life/passports/${id}/qr`}
                                 download={`qr-${passport.serialNumber}.png`}>{t("QR-Code herunterladen")}</a>}
            <h2>{t("Passdaten")}</h2>
            <table>
                <tbody>
                {passport.fields.map(field => (
                    <tr key={field.name}>
                        <th>{t(field.label)}</th>
                        <td>{field.value}</td>
                    </tr>
                ))}
                </tbody>
            </table>

            <h2>{t("Historie")}</h2>
            <table>
                <tbody>
                {passport.history.map(event => (
                    <tr key={event.timestamp}>
                        <th>{t(eventLabels[event.type])}</th>
                        <td>
                            {new Date(event.timestamp).toLocaleString('de-DE')}
                            {event.actor && ` (${event.actor})`}
                        </td>
                    </tr>
                ))}
                </tbody>
            </table>
            {isOwnFollowUp && <img src={`/api/second-life/passports/${id}/qr`} alt="QR-Code" width={300}/>}
            {
                wasteDialog && (
                    <dialog open>
                        <p>{t("Pass wirklich als Abfall melden? Das kann nicht rückgängig gemacht werden")}</p>
                        <button onClick={() => setWasteDialog(false)}>{t("Abbrechen")}</button>
                        <button onClick={handleWaste}>{t("Abfall melden")}</button>
                    </dialog>
                )
            }

            {followUpDialog && <FollowUpDialog passportId={passport.id} productType={passport.productType}
                                               onClose={() => setFollowUpDialog(false)}/>}
        </>
    );
}
