package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;

/**
 * Tests for {@link LocalDateConversions#toLocalDateTime(Object, Converter)}.
 */
public class LocalDateConversions_toLocalDateTime_3_SBTest {

    /**
     * Verify that a {@link LocalDate} is converted to a {@link LocalDateTime}
     * at the start of the day in the system default time‑zone.
     */
    @Test
    public void testLocalDateIsConvertedToStartOfDay() {
        LocalDate dateOnly = LocalDate.of(2023, 5, 10);
        LocalDateTime expected = dateOnly.atStartOfDay();

        // The method should handle a plain LocalDate without needing a Converter.
        LocalDateTime result = LocalDateConversions.toLocalDateTime(dateOnly, null);

        assertEquals("LocalDate should be converted to the start of day LocalDateTime",
                     expected, result);
    }

    /**
     * Verify that a {@link java.util.Date} is converted via a {@link Converter}
     * that returns a {@link ZonedDateTime}. The resulting {@link LocalDateTime}
     * must match the original value.
     */
    @Test
    public void testDateIsConvertedThroughZonedDateTime() {
        // Original LocalDateTime that we want to obtain after conversion.
        LocalDateTime originalLdt = LocalDateTime.of(2023, 5, 10, 12, 30, 45);
        // Corresponding java.util.Date (system default zone).
        Date date = Date.from(originalLdt.atZone(ZoneId.systemDefault()).toInstant());

        // Mocked Converter – it will be asked to convert the Date to a ZonedDateTime.
        @SuppressWarnings("unchecked")
        Converter mockConverter = mock(Converter.class);
        ZonedDateTime expectedZdt = originalLdt.atZone(ZoneId.systemDefault());

        // Stub the conversion: Date -> ZonedDateTime.
        when(mockConverter.convert(eq(date), eq(ZonedDateTime.class))).thenReturn(expectedZdt);

        // Invoke the method under test.
        LocalDateTime result = LocalDateConversions.toLocalDateTime(date, mockConverter);

        // The result must equal the original LocalDateTime.
        assertEquals("Converted LocalDateTime should match the original value",
                     originalLdt, result);

        // Verify the mock was used exactly once with the expected arguments.
        verify(mockConverter, times(1)).convert(eq(date), eq(ZonedDateTime.class));
        verifyNoMoreInteractions(mockConverter);
    }
}
