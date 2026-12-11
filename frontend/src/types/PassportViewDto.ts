export type HistoryEvent = {
    type: string,
    timestamp: string,
    actor: string | null
}

export type ViewField = {
    name: string,
    label: string,
    value: string | number | null
}

export type PassportViewDto = {
    id: string,
    serialNumber: string,
    modelName: string,
    fields: ViewField[],
    status: string,
    history: HistoryEvent[]
}
