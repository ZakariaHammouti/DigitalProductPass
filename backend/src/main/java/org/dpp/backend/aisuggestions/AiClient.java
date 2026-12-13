package org.dpp.backend.aisuggestions;


import org.dpp.backend.template.TemplateField;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class AiClient {

    public Map<String, Object> suggest(String text, String modelName, List<TemplateField> fields) {
        // Vorläufig feste Antwort statt echter KI; wird später durch den echten Aufruf ersetzt
        return Map.of(
                "chemistry", "Lithium-Eisenphosphat (LFP)",
                "capacityKWh", 75,
                "co2FootprintKgPerKWh", 62,
                "recycledContent", 18,
                "detailedComposition", "Kathode: LiFePO4, Anode: Graphit, Elektrolyt: LiPF6, Separator: Polyethylen, Gehäuse: Aluminium",
                "disassemblyInstructions", "Hochvolt spannungsfrei schalten, 24 Torx-Schrauben (T30) lösen, BMS abklemmen, Module einzeln entnehmen",
                "safetyInstructions", "Nur durch Hochvolt-Fachpersonal öffnen; nicht kurzschließen, nicht durchstechen, nicht über 60 °C erhitzen",
                // zum Testen des Filters: ITEM-Feld und unbekanntes Feld, beide müssen herausfallen
                "manufacturingPlace", "Stuttgart",
                "voltage", 400
        );
    }
}

