export type ProductModel = {
    id: string;
    manufacturerId: string;
    productType: string;
    name: string;
    data: Record<string, string>;
    createdAt: string;
    updatedAt: string;
    locked: boolean;
}
