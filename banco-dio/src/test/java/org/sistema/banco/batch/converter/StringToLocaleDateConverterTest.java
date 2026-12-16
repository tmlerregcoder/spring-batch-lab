package org.sistema.banco.batch.converter;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StringToLocaleDateConverterTest {

    private final StringToLocaleDateConverter converter = new StringToLocaleDateConverter();

    @Test
    void convertsIsoDate() {
        assertEquals(LocalDate.of(2024, 2, 29), converter.convert("2024-02-29"));
    }

    @Test
    void returnsNullForNullOrBlankInput() {
        assertNull(converter.convert(null));
        assertNull(converter.convert(""));
        assertNull(converter.convert("   "));
    }

    @Test
    void rejectsInvalidDate() {
        assertThrows(DateTimeParseException.class, () -> converter.convert("2023-02-29"));
        assertThrows(DateTimeParseException.class, () -> converter.convert("29/02/2024"));
    }
}
