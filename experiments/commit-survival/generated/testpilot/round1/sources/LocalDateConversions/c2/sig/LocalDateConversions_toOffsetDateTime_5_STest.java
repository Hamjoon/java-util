package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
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
        // 1. Direct conversion from a LocalDate – should become start‑of‑day at UTC.
        LocalDate localDate = LocalDate.of(2020, 5, 15);
        OffsetDateTime expectedFromLocalDate = OffsetDateTime.of(2020, 5, 15,
                0, 0, 0, 0, ZoneOffset.UTC);
        OffsetDateTime actualFromLocalDate = LocalDateConversions.toOffsetDateTime(localDate, null);
        assertEquals("LocalDate should be converted to OffsetDateTime at start of day UTC",
                expectedFromLocalDate, actualFromLocalDate);

        // 2. When the source object is not a type the method knows about,
        //    it must delegate to the supplied Converter.
        Object unknown = new Object();
        OffsetDateTime expectedFromConverter = OffsetDateTime.now();
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq(unknown), Mockito.eq(OffsetDateTime.class)))
                .thenReturn(expectedFromConverter);

        OffsetDateTime actualFromConverter = LocalDateConversions.toOffsetDateTime(unknown, mockConverter);
        assertSame("Result should be the exact instance returned by the mock Converter",
                expectedFromConverter, actualFromConverter);
        Mockito.verify(mockConverter).convert(unknown, OffsetDateTime.class);

        // 3. Null source should result in null output (no conversion attempted).
        assertNull("Null input should produce null output",
                LocalDateConversions.toOffsetDateTime(null, mockConverter));
    }
}
