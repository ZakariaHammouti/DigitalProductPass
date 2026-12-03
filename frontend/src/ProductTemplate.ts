export type ProductTemplate = {
    produktart: 'BATTERY' | 'ELECTRONIC' | 'MOTOR' | 'PHOTOVOLTAIC' | 'TIRE' | 'OTHER',
    felder: {
        name: string,
        typ: 'TEXT' | 'NUMBER' | 'DATE',
        pflicht: boolean,
        ebene: 'MODELL' | 'EINZELSTUECK',
        sichtbarFuer: ('PUBLIC' | 'RECYCLER' | 'AUTHORITY')[]
    }[]
}


