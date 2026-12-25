import type {ProductType} from "./ProductType.ts";

export type ProductTemplate = {
    productType: ProductType;
    fields: {
        name: string;
        type: 'TEXT' | 'NUMBER' | 'DATE';
        required: boolean;
        level: 'MODEL' | 'ITEM';
        label: string;
        visibility: ('PUBLIC' | 'RECYCLER' | 'AUTHORITY')[];
    }[]
}

