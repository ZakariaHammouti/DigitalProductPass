import type {PassportStatus, HistoryEventType} from "../types/PassportViewDto.ts";
import type {AppUser} from "../types/AppUser.ts";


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