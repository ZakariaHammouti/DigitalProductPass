import type {ProductType} from "./ProductType.ts";

export type HistoryEvent = {
    type: HistoryEventType;
    timestamp: string;
    actor: string | null;
}

export type ViewField = {
    name: string;
    label: string;
    value: string | number | null;
}

export type PassportStatus = 'ORIGINAL' | 'REFURBISHED' | 'REPURPOSED' | 'WASTE'

export type HistoryEventType = 'PRODUCED' | 'PUBLISHED' | 'REPORTED_AS_WASTE' | 'REFURBISHED'

export type PassportViewDto = {
    id: string;
    serialNumber: string;
    modelName: string;
    manufacturerCompany: string | null;
    fields: ViewField[];
    status: PassportStatus;
    history: HistoryEvent[];
    predecessorId: string | null;
    newUsage: string | null;
    successorId: string | null;
    productType: ProductType;
    hasImage: boolean;
}
