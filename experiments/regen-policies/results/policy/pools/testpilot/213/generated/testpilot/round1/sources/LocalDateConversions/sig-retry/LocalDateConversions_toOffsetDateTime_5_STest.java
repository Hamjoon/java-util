package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link LocalDateConversions#toOffsetDateTime(Object, Converter)}.
 */
public class LocalDateConversions_toOffsetDateTime_5_STest {

    @Test
    public void testToOffsetDateTime() {
        // 1. Null input should return null
        assertNull(LocalDateConversions.toOffsetDateTime(null, null));

        // 2. Convert a LocalDate – should become start‑of‑day at UTC
        LocalDate localDate = LocalDate.of(2023, 5, 15);
        OffsetDateTime fromLocalDate = LocalDateConversions.toOffsetDateTime(localDate, null);
        OffsetDateTime expectedFromLocalDate = localDate.atStartOfDay(ZoneOffset.UTC).toOffsetDateTime();
        assertEquals("LocalDate conversion failed", expectedFromLocalDate, fromLocalDate);

        // 3. Convert an ISO‑8601 string with offset – should be parsed directly
        String isoString = "2023-05-15T10:20:30+02:00";
        OffsetDateTime fromString = LocalDateConversions.toOffsetDateTime(isoString, null);
        assertEquals("String parsing failed", OffsetDateTime.parse(isoString), fromString);

        // 4. Fallback conversion using a supplied Converter for an unknown type
        Converter mockConverter = Mockito.mock(Converter.class);
        Object unknown = new Object();
        OffsetDateTime fallbackResult = OffsetDateTime.now();
        Mockito.when(mockConverter.convert(unknown, OffsetDateTime.class)).thenReturn(fallbackResult);

        OffsetDateTime fromUnknown = LocalDateConversions.toOffsetDateTime(unknown, mockConverter);
        assertSame("Fallback conversion did not use the supplied Converter", fallbackResult, fromUnknown);
        Mockito.verify(mockConverter).convert(unknown, OffsetDateTime.class);
    }
}
