import {useEffect, useState} from "react";
import axios from "axios";
import {useParams} from "react-router";
import type {PassportViewDto} from "../types/PassportViewDto.ts";

export default function PassportViewPage() {

    const [passport, setPassport] = useState<PassportViewDto | null>(null)
    const [loading, setLoading] = useState<boolean>(true)
    const [loadError, setLoadError] = useState<string>("")
    const {id} = useParams()

    useEffect(() => {
        axios.get(`/api/view/passports/${id}`)
            .then(response => {
                setPassport(response.data)
            })
            .catch(error => {
                if (axios.isAxiosError(error)) {
                    setLoadError(error.response?.data?.detail ?? "Fehler beim Laden")
                }
            })
            .finally(() => setLoading(false))
    }, [id]);

    if (loading) return <p>Lade Pass …</p>
    if (loadError || !passport) return <p>{loadError}</p>

    return (
        <>
            <h1> {passport.modelName} </h1>
            <p>Seriennummer: {passport.serialNumber}</p>
            <p>Status: {passport.status}</p>

            <h2>Passdaten</h2>
            {passport.fields.map(field =>
                <p key={field.name}>{field.label}: {field.value}</p>
            )}

            <h2>Historie</h2>
            {passport.history.map(event => (
                <p key={event.timestamp}>
                    {event.type}: {new Date(event.timestamp).toLocaleString('de-DE')}
                    {event.actor && ` (${event.actor})`}
                </p>
            ))}
        </>
    )
}
