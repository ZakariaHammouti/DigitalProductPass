import {useState} from "react";
import {useNavigate} from "react-router";
import {t} from "../types/translations.ts";

export default function PassSearch() {

    const [passportId, setPassportId] = useState("");
    const navigate = useNavigate();

    function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
        event.preventDefault();
        void navigate(`/p/${passportId.trim()}`);
    }

    return (
        <form onSubmit={handleSubmit}>
            <label>{t("Pass-ID")}
                <input type="text"
                       value={passportId}
                       onChange={e => setPassportId(e.target.value)}
                       required/>
            </label>
            <button type="submit">{t("Pass anzeigen")}</button>
        </form>
    );
}
