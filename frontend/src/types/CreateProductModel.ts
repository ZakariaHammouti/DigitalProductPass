export type CreateProductModel = {
    name: string;
    productType: 'BATTERY';
    data: Record<string, string>;
    uploadId?: string;
}
