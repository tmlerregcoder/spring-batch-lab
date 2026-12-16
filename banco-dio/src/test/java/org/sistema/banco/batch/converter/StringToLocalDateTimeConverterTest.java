package org.sistema.banco.batch.converter;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StringToLocalDateTimeConverterTest {

    private final StringToLocalDateTimeConverter converter = new StringToLocalDateTimeConverter();

    @Test
    void convertsDateAndTime() {
        assertEquals(LocalDateTime.of(2024, 2, 29, 13, 14, 15),
                converter.convert("2024-02-29 13:14:15"));
    }

    @Test
    void returnsNullForNullOrBlankInput() {
        assertNull(converter.convert(null));
        assertNull(converter.convert(""));
        assertNull(converter.convert("   "));
    }

    @Test
    void rejectsInvalidDateTime() {
        assertThrows(DateTimeParseException.class, () -> converter.convert("2024-02-29"));
        assertThrows(DateTimeParseException.class, () -> converter.convert("2024-02-30 13:14:15"));
    }
}
