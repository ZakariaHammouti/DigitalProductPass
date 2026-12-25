import {useState} from "react";
import axios from "axios";
import {useNavigate} from "react-router";
import {BATTERY_TEMPLATE} from "../../templates/BatteryTemplate.ts";
import type {CreateFollowUpPassport} from "../../types/CreateFollowUpPassport.ts";
import {t} from "../../types/translations.ts";

type Props = {
    passportId: string;
    onClose: () => void;
}

export default function FollowUpDialog({passportId, onClose}: Props) {
    const [serialNumber, setSerialNumber] = useState<string>("");
    const [newUsage, setNewUsage] = useState<string>("");
    const [data, setData] = useState<Record<string, string>>({});
    const [fieldErrors, setFieldErrors] = useState<Record<string, string[]>>({});
    const [errorMessage, setErrorMessage] = useState<string>("");
    const navigate = useNavigate();
    const itemFields = BATTERY_TEMPLATE.fields.filter(field => field.level === 'ITEM');

    async function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
        event.preventDefault();
        setErrorMessage("");
        setFieldErrors({});

        const followUpPassport: CreateFollowUpPassport = {
            serialNumber: serialNumber,
            newUsage: newUsage,
            data: data
        };

        try {
            const response = await axios.post(`/api/second-life/passports/${passportId}/follow-up`, followUpPassport);
            onClose();
            void navigate(`/p/${response.data.id}`);
        } catch (error) {
            if (axios.isAxiosError(error)) {
                const backendErrors = error.response?.data?.errors;
                if (backendErrors) {
                    setFieldErrors(backendErrors);
                } else {
                    setErrorMessage(error.response?.data?.detail ?? "Fehler beim Folgepass anlegen");
                }
            }
        }
    }

    return (
        <dialog open>
            <h2>{t("Folgepass anlegen")}</h2>
            <p>{t("Der neue Pass wird sofort veröffentlicht und kann nicht mehr geändert werden.")}</p>
            {errorMessage && <p style={{color: 'red'}}>{t(errorMessage)}</p>}

            <form onSubmit={handleSubmit}>
                <label>{t("Seriennummer")}
                    <input required maxLength={24} value={serialNumber}
                           onChange={event => setSerialNumber(event.target.value)}/>
                </label>
                {fieldErrors.serialNumber &&
                    <p style={{color: 'red'}}>{fieldErrors.serialNumber.map(message => t(message)).join(" ")}</p>}

                <label>{t("Neue Verwendung")}
                    <input required value={newUsage}
                           onChange={event => setNewUsage(event.target.value)}/>
                </label>
                {fieldErrors.newUsage &&
                    <p style={{color: 'red'}}>{fieldErrors.newUsage.map(message => t(message)).join(" ")}</p>}

                {itemFields.map(field => (
                    <label key={field.name}>{t(field.label)}
                        <input type={field.type.toLowerCase()} required={field.required}
                               value={data[field.name] || ""}
                               onChange={event => setData({...data, [field.name]: event.target.value})}/>
                        {fieldErrors[field.name] &&
                            <p style={{color: 'red'}}>{fieldErrors[field.name].map(message => t(message)).join(" ")}</p>}
                    </label>
                ))}

                <button type="button" onClick={onClose}>{t("Abbrechen")}</button>
                <button type="submit">{t("Folgepass anlegen")}</button>
            </form>
        </dialog>
    );
}
