import type {HistoryEventType, PassportStatus} from "../types/PassportViewDto.ts";
import type {AppUser} from "../types/AppUser.ts";
import type {PassportOverview} from "../types/PassportOverview.ts";
import type {VatCheckStatus} from "../types/VatCheckStatus.ts";
import type {AdminActionType} from "../types/AdminActionType.ts";

export const statusLabels: Record<PassportStatus, string> = {
    ORIGINAL: "Original",
    REFURBISHED: "Aufbereitet",
    REPURPOSED: "Umgenutzt",
    WASTE: "Abfall",
};

export const eventLabels: Record<HistoryEventType, string> = {
    PRODUCED: "Angelegt",
    PUBLISHED: "Veröffentlicht",
    REPORTED_AS_WASTE: "Als Abfall gemeldet",
    REFURBISHED: "Aufbereitet"
};

export const roleLabels: Record<AppUser['role'], string> = {
    ADMIN: "Admin",
    MANUFACTURER: "Hersteller",
    RECYCLER: "Recycler",
    AUTHORITY: "Behörde",
    SECOND_LIFE: "Aufbereiter/Umnutzer"
};

export const passportStateLabels: Record<PassportOverview['state'], string> = {
    INCOMPLETE: "Unvollständig",
    DRAFT: "Entwurf",
    PUBLISHED: "Veröffentlicht"
};

export const verificationLabels: Record<AppUser['verificationStatus'], string> = {
    VERIFIED: "Verifiziert",
    UNVERIFIED: "Nicht verifiziert"
};

export const accountStatusLabels: Record<AppUser['accountStatus'], string> = {
    ACTIVE: "Aktiv",
    PENDING: "Ausstehend",
    REJECTED: "Abgelehnt",
    LOCKED: "Gesperrt"
};

export const vatCheckLabels: Record<VatCheckStatus, string> = {
    VALID: " gültig",
    INVALID: "ungültig",
    UNAVAILABLE: "VIES nicht erreichbar"
};

export const adminActionLabels: Record<AdminActionType, string> = {
    REJECT: "Antrag abgelehnt",
    LOCK_USER: "Konto gesperrt",
    UNLOCK_USER: "Konto entsperrt",
    CREATE_AUTHORITY: "Behörde angelegt",
    CREATE_ACTIVATION_CODE: "Aktivierungscode erzeugt"
};

export const productTypeLabels: Record<string, string> = {
    BATTERY: "Batterie",
    TEXTILE: "Textilien",
    TIRE: "Reifen",
    FURNITURE: "Möbel",
};
