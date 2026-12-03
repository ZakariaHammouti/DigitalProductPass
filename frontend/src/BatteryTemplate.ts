import type {ProductTemplate} from "./ProductTemplate.ts";

export const BATTERY_TEMPLATE: ProductTemplate = {
    "produktart": "BATTERY",
    "felder": [
        {
            "name": "chemie",
            "typ": "TEXT",
            "pflicht": true,
            "ebene": "MODELL",
            "sichtbarFuer": ["PUBLIC", "RECYCLER", "AUTHORITY"]
        },
        {
            "name": "kapazitaetKWh",
            "typ": "NUMBER",
            "pflicht": true,
            "ebene": "MODELL",
            "sichtbarFuer": ["PUBLIC", "RECYCLER", "AUTHORITY"]
        },
        {
            "name": "co2FussabdruckKgProKWh",
            "typ": "NUMBER",
            "pflicht": true,
            "ebene": "MODELL",
            "sichtbarFuer": ["PUBLIC", "RECYCLER", "AUTHORITY"]
        },
        {
            "name": "recyclinganteil",
            "typ": "NUMBER",
            "pflicht": true,
            "ebene": "MODELL",
            "sichtbarFuer": ["PUBLIC", "RECYCLER", "AUTHORITY"]
        },
        {
            "name": "demontageanleitung",
            "typ": "TEXT",
            "pflicht": true,
            "ebene": "MODELL",
            "sichtbarFuer": ["RECYCLER", "AUTHORITY"]
        },
        {
            "name": "sicherheitshinweise",
            "typ": "TEXT",
            "pflicht": true,
            "ebene": "MODELL",
            "sichtbarFuer": ["RECYCLER", "AUTHORITY"]
        },
        {
            "name": "detailZusammensetzung",
            "typ": "TEXT",
            "pflicht": true,
            "ebene": "MODELL",
            "sichtbarFuer": ["RECYCLER", "AUTHORITY"]
        },

        {
            "name": "herstellungsdatum",
            "typ": "DATE",
            "pflicht": true,
            "ebene": "EINZELSTUECK",
            "sichtbarFuer": ["PUBLIC", "RECYCLER", "AUTHORITY"]
        },
        {
            "name": "herstellungsort",
            "typ": "TEXT",
            "pflicht": false,
            "ebene": "EINZELSTUECK",
            "sichtbarFuer": ["RECYCLER", "AUTHORITY"]
        },
        {
            "name": "pruefberichte",
            "typ": "TEXT",
            "pflicht": true,
            "ebene": "EINZELSTUECK",
            "sichtbarFuer": ["AUTHORITY"]
        }
    ]
}