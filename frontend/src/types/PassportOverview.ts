export type PassportOverview = {
    id: string;
    serialNumber: string;
    state: 'DRAFT' | 'PUBLISHED' | 'INCOMPLETE';
    updatedAt: string;
}
