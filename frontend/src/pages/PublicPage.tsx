import {useState} from "react";
import {useNavigate} from "react-router";

export default function PublicPage() {

    const [passportId, setPassportId] = useState("");
    const navigate = useNavigate();

    function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
        event.preventDefault();
        void navigate(`/p/${passportId.trim()}`);
    }

    return (
        <>
            <h1>DigitalProductPass</h1>

            <form onSubmit={handleSubmit}>
                <label>Pass-ID
                    <input type="text"
                           value={passportId}
                           onChange={e => setPassportId(e.target.value)}
                           required/>
                </label>
                <button type="submit">Pass anzeigen</button>
            </form>

        </>
    )
}