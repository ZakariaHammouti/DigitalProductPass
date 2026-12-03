import type {ProductTemplate} from "./ProductTemplate.ts";

export const BATTERY_TEMPLATE: ProductTemplate = {
    "productType": "BATTERY",
    "fields": [
        {
            "name": "chemistry",
            "type": "TEXT",
            "required": true,
            "level": "MODEL",
            "label": "Chemie",
            "visibleTo": ["PUBLIC", "RECYCLER", "AUTHORITY"]
        },
        {
            "label": "Kapazität (kWh)",
            "name": "capacityKWh",
            "type": "NUMBER",
            "required": true,
            "level": "MODEL",
            "visibleTo": ["PUBLIC", "RECYCLER", "AUTHORITY"]
        },
        {
            "label": "CO₂-Fußabdruck (kg/kWh)",
            "name": "co2FootprintKgPerKWh",
            "type": "NUMBER",
            "required": true,
            "level": "MODEL",
            "visibleTo": ["PUBLIC", "RECYCLER", "AUTHORITY"]
        },
        {
            "label": "Recyclinganteil (%)",
            "name": "recycledContent",
            "type": "NUMBER",
            "required": true,
            "level": "MODEL",
            "visibleTo": ["PUBLIC", "RECYCLER", "AUTHORITY"]
        },
        {
            "label": "Demontageanleitung",
            "name": "disassemblyInstructions",
            "type": "TEXT",
            "required": true,
            "level": "MODEL",
            "visibleTo": ["RECYCLER", "AUTHORITY"]
        },
        {
            "label": "Sicherheitshinweise",
            "name": "safetyInstructions",
            "type": "TEXT",
            "required": true,
            "level": "MODEL",
            "visibleTo": ["RECYCLER", "AUTHORITY"]
        },
        {
            "label": "Detaillierte Zusammensetzung",
            "name": "detailedComposition",
            "type": "TEXT",
            "required": true,
            "level": "MODEL",
            "visibleTo": ["RECYCLER", "AUTHORITY"]
        },

        {
            "label": "Herstellungsdatum",
            "name": "manufacturingDate",
            "type": "DATE",
            "required": true,
            "level": "ITEM",
            "visibleTo": ["PUBLIC", "RECYCLER", "AUTHORITY"]
        },
        {
            "label": "Herstellungsort",
            "name": "manufacturingPlace",
            "type": "TEXT",
            "required": false,
            "level": "ITEM",
            "visibleTo": ["RECYCLER", "AUTHORITY"]
        },
        {
            "label": "Prüfberichte",
            "name": "testReports",
            "type": "TEXT",
            "required": true,
            "level": "ITEM",
            "visibleTo": ["AUTHORITY"]
        }
    ]
}