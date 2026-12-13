package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.Year;
import java.time.ZonedDateTime;
import java.time.ZoneId;

public class StringConversions_toYear_47_SBTest {

    @Test
    public void testToYear() {
        // 1. Direct parsing of a well‑formed 4‑digit year string
        Year y1 = StringConversions.toYear("2023", null);
        assertEquals(Year.of(2023), y1);

        // 2. String with surrounding whitespace should be trimmed before parsing
        Year y2 = StringConversions.toYear("  2021  ", null);
        assertEquals(Year.of(2021), y2);

        // 3. Null input should result in an IllegalArgumentException (the method does not accept null)
        try {
            StringConversions.toYear(null, null);
            fail("Expected IllegalArgumentException for null input");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                       Matchers.containsString("null"));
        }

        // 4. Fallback to ZonedDateTime when the input cannot be parsed as a year.
        //    We mock a Converter that returns a specific ZonedDateTime.
        Converter mockConverter = Mockito.mock(Converter.class);
        ZonedDateTime zdt = ZonedDateTime.of(2025, 5, 10, 12, 0, 0, 0, ZoneId.of("UTC"));
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(ZonedDateTime.class)))
               .thenReturn(zdt);

        // Pass a non‑String object to force the fallback path.
        Year yFallback = StringConversions.toYear(123, mockConverter);
        assertEquals(Year.of(2025), yFallback);

        // 5. Invalid string and a converter that cannot supply a ZonedDateTime
        //    should result in an IllegalArgumentException with the expected message.
        try {
            StringConversions.toYear("notayear", mockConverter);
            fail("Expected IllegalArgumentException for unparsable string");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                       Matchers.containsString("Unable to parse 4-digit year"));
        }
    }
}
