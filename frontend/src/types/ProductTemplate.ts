export type ProductTemplate = {
    productType: 'BATTERY';
    fields: {
        name: string;
        type: 'TEXT' | 'NUMBER' | 'DATE';
        required: boolean;
        level: 'MODEL' | 'ITEM';
        label: string;
        visibility: ('PUBLIC' | 'RECYCLER' | 'AUTHORITY')[];
    }[]
}

