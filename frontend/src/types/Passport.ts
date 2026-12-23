export type Passport = {
    id: string;
    manufacturerId: string;
    serialNumber: string;
    data: Record<string, string>;
    status: string;
    modelId: string;
    published: boolean;
    createdAt: string;
    updatedAt: string;
}
