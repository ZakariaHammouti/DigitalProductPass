package org.dpp.backend.passport;

public enum PassportStatus {
    //Erlaubte Übergänge:
    // ORIGINAL → AUFBEREITET,
    // ORIGINAL → UMGENUTZT,
    //ORIGINAL / AUFBEREITET / UMGENUTZT → ABFALL

    ORIGINAL,
    REFURBISHED,
    REPURPOSED,
    WASTE;

    public boolean canChangeTo(PassportStatus target) {

        return switch (this) {
            case ORIGINAL -> target == WASTE || target == REFURBISHED ||
                    target == REPURPOSED;
            case REFURBISHED, REPURPOSED -> target == WASTE;
            case WASTE -> false;
        };
    }
}
