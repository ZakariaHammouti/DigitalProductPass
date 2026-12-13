import type {PassportStatus, HistoryEventType} from "../types/PassportViewDto.ts";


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