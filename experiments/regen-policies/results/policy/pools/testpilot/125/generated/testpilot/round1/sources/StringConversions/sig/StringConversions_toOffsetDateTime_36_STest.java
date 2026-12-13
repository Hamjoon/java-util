package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link StringConversions#toOffsetDateTime(Object, Converter)}.
 */
public class StringConversions_toOffsetDateTime_36_STest {

    @Test
    public void testToOffsetDateTime() {
        // 1. Direct conversion from a well‑formed ISO‑8601 string with offset.
        String isoString = "2023-08-15T12:34:56+02:00";
        OffsetDateTime fromString = StringConversions.toOffsetDateTime(isoString, null);
        assertNotNull("Result should not be null for a valid ISO‑8601 string", fromString);
        assertEquals(2023, fromString.getYear());
        assertEquals(8, fromString.getMonthValue());
        assertEquals(15, fromString.getDayOfMonth());
        assertEquals(12, fromString.getHour());
        assertEquals(34, fromString.getMinute());
        assertEquals(56, fromString.getSecond());
        assertEquals(ZoneOffset.ofHours(2), fromString.getOffset());

        // 2. Delegation to a provided Converter when the source type is not directly supported.
        // Create a mock Converter that pretends to convert any object to a specific OffsetDateTime.
        Converter mockConverter = Mockito.mock(Converter.class);
        OffsetDateTime expected = OffsetDateTime.of(2021, 5, 10, 8, 30, 0, 0, ZoneOffset.UTC);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(OffsetDateTime.class)))
               .thenReturn(expected);

        Object unknownSource = new Object(); // type that StringConversions does not handle directly
        OffsetDateTime fromConverter = StringConversions.toOffsetDateTime(unknownSource, mockConverter);
        assertSame("Result should be the exact instance returned by the mock Converter",
                   expected, fromConverter);
    }
}
