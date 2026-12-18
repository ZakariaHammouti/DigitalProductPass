import type {PassportStatus, HistoryEventType} from "../types/PassportViewDto.ts";
import type {AppUser} from "../types/AppUser.ts";
import type {PassportOverview} from "../types/PassportOverview.ts";
import type {VatCheckStatus} from "../types/VatCheckStatus.ts";


export const statusLabels: Record<PassportStatus, string> = {
    ORIGINAL: "Original",
    REFURBISHED: "Aufbereitet",
    REPURPOSED: "Umgenutzt",
    WASTE: "Abfall",
}

export const eventLabels: Record<HistoryEventType, string> = {
    PRODUCED: "Angelegt",
    PUBLISHED: "Veröffentlicht",
    REPORTED_AS_WASTE: "Als Abfall gemeldet",
}

export const roleLabels: Record<AppUser['role'], string> = {
    ADMIN: "Admin",
    MANUFACTURER: "Hersteller",
    RECYCLER: "Recycler",
    AUTHORITY: "Behörde"
}

export const passportStateLabels: Record<PassportOverview['state'], string> = {
    INCOMPLETE: "Unvollständig",
    DRAFT: "Entwurf",
    PUBLISHED: "Veröffentlicht"
}

export const verificationLabels: Record<AppUser['verificationStatus'], string> = {
    VERIFIED: "Verifiziert",
    UNVERIFIED: "Nicht verifiziert"
}

export const accountStatusLabels: Record<AppUser['accountStatus'], string> = {
    ACTIVE: "Aktiv",
    PENDING: "Ausstehend",
    REJECTED: "Abgelehnt",
    LOCKED: "Gesperrt"
}

export const vatCheckLabels: Record<VatCheckStatus, string> = {
    VALID: " gültig",
    INVALID: "ungültig",
    UNAVAILABLE: "VIES nicht erreichbar"
}
