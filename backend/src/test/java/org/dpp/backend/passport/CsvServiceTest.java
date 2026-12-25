package org.dpp.backend.passport;

import org.dpp.backend.exceptions.InvalidCsvException;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CsvServiceTest {

    private final CsvService csvService = new CsvService();

    private byte[] bytes(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }

    @Test
    void readRows_returnsOneMapPerRow_andKeepsEmptyValues() {
        List<Map<String, String>> rows = csvService.readRows(
                bytes("Seriennummer;Herstellungsort\nA1;Köln\nA2;"));

        assertThat(rows).containsExactly(
                Map.of("Seriennummer", "A1", "Herstellungsort", "Köln"),
                Map.of("Seriennummer", "A2", "Herstellungsort", ""));
    }

    @Test
    void readRows_ignoresInvisibleExcelCharacter() {
        List<Map<String, String>> rows = csvService.readRows(bytes("\uFEFFSeriennummer\nA1"));

        assertThat(rows).containsExactly(Map.of("Seriennummer", "A1"));
    }

    @Test
    void readRows_throws_whenFileIsEmpty() {
        assertThatThrownBy(() -> csvService.readRows(bytes("")))
                .isInstanceOf(InvalidCsvException.class);
    }

    @Test
    void readRows_throws_whenOnlyHeadersExist() {
        assertThatThrownBy(() -> csvService.readRows(bytes("Seriennummer;Herstellungsort")))
                .isInstanceOf(InvalidCsvException.class);
    }

    @Test
    void readRows_throws_whenSerialNumberColumnIsMissing() {
        assertThatThrownBy(() -> csvService.readRows(bytes("Herstellungsort\nBerlin")))
                .isInstanceOf(InvalidCsvException.class);
    }

    @Test
    void readRows_throws_whenRowHasTooFewColumns() {
        assertThatThrownBy(() -> csvService.readRows(bytes("Seriennummer;Herstellungsort\nA1")))
                .isInstanceOf(InvalidCsvException.class);
    }

    @Test
    void readRows_acceptsEnglishSerialNumberColumn() {
        List<Map<String, String>> rows = csvService.readRows(bytes("Serial Number\nA1"));
        assertThat(rows).containsExactly(Map.of("Seriennummer", "A1"));
    }
}
