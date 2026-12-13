package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Date;

/**
 * Tests for {@link StringConversions#toInstant(Object, Converter)}.
 */
public class StringConversions_toInstant_38_STest {

    @Test
    public void testToInstant() {
        // a mock Converter – the method under test does not need any special behaviour from it
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. null input should return null
        assertNull(StringConversions.toInstant(null, mockConverter));

        // 2. ISO‑8601 string should be parsed correctly
        String isoString = "2023-01-02T03:04:05Z";
        Instant expectedFromString = Instant.parse(isoString);
        assertEquals(expectedFromString, StringConversions.toInstant(isoString, mockConverter));

        // 3. java.util.Date should be converted to the same instant
        Date date = Date.from(expectedFromString);
        assertEquals(expectedFromString, StringConversions.toInstant(date, mockConverter));

        // 4. Long representing epoch milliseconds should be converted correctly
        Long epochMillis = expectedFromString.toEpochMilli();
        assertEquals(expectedFromString, StringConversions.toInstant(epochMillis, mockConverter));

        // 5. LocalDateTime (treated as UTC) should be converted to the correct instant
        LocalDateTime ldt = LocalDateTime.of(2023, 1, 2, 3, 4, 5);
        Instant expectedFromLdt = ldt.toInstant(ZoneOffset.UTC);
        assertEquals(expectedFromLdt, StringConversions.toInstant(ldt, mockConverter));
    }
}
