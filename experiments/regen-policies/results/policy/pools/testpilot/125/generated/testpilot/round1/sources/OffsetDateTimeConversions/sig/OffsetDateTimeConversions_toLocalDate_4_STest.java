package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Date;

/**
 * Tests for {@link OffsetDateTimeConversions#toLocalDate(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toLocalDate_4_STest {

    @Test
    public void testToLocalDate() {
        // ----- 1. Direct conversion from OffsetDateTime -----
        OffsetDateTime offsetDateTime = OffsetDateTime.of(2023, 5, 10, 15, 30, 0, 0, ZoneOffset.UTC);
        LocalDate expected = LocalDate.of(2023, 5, 10);
        assertEquals("OffsetDateTime should be converted to its LocalDate part",
                expected,
                OffsetDateTimeConversions.toLocalDate(offsetDateTime, null));

        // ----- 2. Conversion from ISO‑8601 String -----
        String isoString = "2023-05-10";
        assertEquals("ISO‑8601 date string should be parsed to LocalDate",
                expected,
                OffsetDateTimeConversions.toLocalDate(isoString, null));

        // ----- 3. Conversion from java.util.Date -----
        Date utilDate = Date.from(offsetDateTime.toInstant());
        assertEquals("java.util.Date should be converted to the same LocalDate",
                expected,
                OffsetDateTimeConversions.toLocalDate(utilDate, null));

        // ----- 4. Null handling -----
        assertNull("Null input should return null",
                OffsetDateTimeConversions.toLocalDate(null, null));

        // ----- 5. Delegation to provided Converter for unknown types -----
        Object unknown = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(unknown, LocalDate.class)).thenReturn(expected);

        LocalDate result = OffsetDateTimeConversions.toLocalDate(unknown, mockConverter);
        assertEquals("When type is unknown, conversion should be delegated to the Converter",
                expected,
                result);
        Mockito.verify(mockConverter).convert(unknown, LocalDate.class);
    }
}
