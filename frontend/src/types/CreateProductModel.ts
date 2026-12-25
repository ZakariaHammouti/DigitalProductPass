import type {ProductType} from "./ProductType.ts";

export type CreateProductModel = {
    name: string;
    productType: ProductType;
    data: Record<string, string>;
    uploadId?: string;
}
