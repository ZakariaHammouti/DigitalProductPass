import type {ProductTemplate} from "../types/ProductTemplate.ts";

export const BATTERY_TEMPLATE: ProductTemplate = {
    "productType": "BATTERY",
    "fields": [
        {
            "name": "chemistry",
            "type": "TEXT",
            "required": true,
            "level": "MODEL",
            "label": "Chemie",
            "visibility": ["PUBLIC", "RECYCLER", "AUTHORITY"]
        },
        {
            "label": "Kapazität (kWh)",
            "name": "capacityKWh",
            "type": "NUMBER",
            "required": true,
            "level": "MODEL",
            "visibility": ["PUBLIC", "RECYCLER", "AUTHORITY"]
        },
        {
            "label": "CO₂-Fußabdruck (kg/kWh)",
            "name": "co2FootprintKgPerKWh",
            "type": "NUMBER",
            "required": true,
            "level": "MODEL",
            "visibility": ["PUBLIC", "RECYCLER", "AUTHORITY"]
        },
        {
            "label": "Recyclinganteil (%)",
            "name": "recycledContent",
            "type": "NUMBER",
            "required": true,
            "level": "MODEL",
            "visibility": ["PUBLIC", "RECYCLER", "AUTHORITY"]
        },
        {
            "label": "Demontageanleitung",
            "name": "disassemblyInstructions",
            "type": "TEXT",
            "required": true,
            "level": "MODEL",
            "visibility": ["RECYCLER", "AUTHORITY"]
        },

        {
            "label": "Sicherheitshinweise",
            "name": "safetyInstructions",
            "type": "TEXT",
            "required": true,
            "level": "MODEL",
            "visibility": ["RECYCLER", "AUTHORITY"]
        },

        {
            "label": "Detaillierte Zusammensetzung",
            "name": "detailedComposition",
            "type": "TEXT",
            "required": true,
            "level": "MODEL",
            "visibility": ["RECYCLER", "AUTHORITY"]
        },

        {
            "label": "Herstellungsdatum",
            "name": "manufacturingDate",
            "type": "DATE",
            "required": true,
            "level": "ITEM",
            "visibility": ["PUBLIC", "RECYCLER", "AUTHORITY"]
        },
        {
            "label": "Herstellungsort",
            "name": "manufacturingPlace",
            "type": "TEXT",
            "required": false,
            "level": "ITEM",
            "visibility": ["RECYCLER", "AUTHORITY"]
        },
        {
            "label": "Prüfberichte",
            "name": "testReports",
            "type": "TEXT",
            "required": true,
            "level": "ITEM",
            "visibility": ["AUTHORITY"]
        }
    ]
};
