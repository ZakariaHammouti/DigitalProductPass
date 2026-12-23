package org.dpp.backend.passport;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PassportStatusTest {

    @Test
    void originalCanChangeToRefurbishedRepurposedAndWaste() {
        assertThat(PassportStatus.ORIGINAL.canChangeTo(PassportStatus.REFURBISHED)).isTrue();
        assertThat(PassportStatus.ORIGINAL.canChangeTo(PassportStatus.REPURPOSED)).isTrue();
        assertThat(PassportStatus.ORIGINAL.canChangeTo(PassportStatus.WASTE)).isTrue();
    }

    @Test
    void originalCannotChangeToOriginal() {
        assertThat(PassportStatus.ORIGINAL.canChangeTo(PassportStatus.ORIGINAL)).isFalse();
    }

    @Test
    void refurbishedCanOnlyChangeToWaste() {
        assertThat(PassportStatus.REFURBISHED.canChangeTo(PassportStatus.WASTE)).isTrue();
        assertThat(PassportStatus.REFURBISHED.canChangeTo(PassportStatus.ORIGINAL)).isFalse();
        assertThat(PassportStatus.REFURBISHED.canChangeTo(PassportStatus.REPURPOSED)).isFalse();
        assertThat(PassportStatus.REFURBISHED.canChangeTo(PassportStatus.REFURBISHED)).isFalse();
    }

    @Test
    void repurposedCanOnlyChangeToWaste() {
        assertThat(PassportStatus.REPURPOSED.canChangeTo(PassportStatus.WASTE)).isTrue();
        assertThat(PassportStatus.REPURPOSED.canChangeTo(PassportStatus.ORIGINAL)).isFalse();
        assertThat(PassportStatus.REPURPOSED.canChangeTo(PassportStatus.REFURBISHED)).isFalse();
        assertThat(PassportStatus.REPURPOSED.canChangeTo(PassportStatus.REPURPOSED)).isFalse();
    }

    @Test
    void wasteCannotChangeToAnyStatus() {
        for (PassportStatus target : PassportStatus.values()) {
            assertThat(PassportStatus.WASTE.canChangeTo(target)).isFalse();
        }
    }
}
