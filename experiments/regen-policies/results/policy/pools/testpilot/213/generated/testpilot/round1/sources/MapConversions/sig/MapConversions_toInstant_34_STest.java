package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.Date;

/**
 * Tests for {@link MapConversions#toInstant(Object, Converter)}.
 */
public class MapConversions_toInstant_34_STest {

    @Test
    public void testToInstant() {
        // Create a mock Converter – the method under test should not need to invoke it for the
        // supported source types we are exercising.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. java.util.Date → Instant
        Date date = new Date(1609459200123L); // 2021‑01‑01T00:00:00.123Z
        Instant expectedFromDate = date.toInstant();
        assertEquals("Date should be converted to its Instant representation",
                expectedFromDate, MapConversions.toInstant(date, mockConverter));

        // 2. Long epoch‑millis → Instant
        Long epochMillis = 1609459200123L;
        Instant expectedFromLong = Instant.ofEpochMilli(epochMillis);
        assertEquals("Long epoch‑millis should be converted to Instant.ofEpochMilli",
                expectedFromLong, MapConversions.toInstant(epochMillis, mockConverter));

        // 3. ISO‑8601 String → Instant
        String isoString = "2021-01-01T00:00:00.123Z";
        Instant expectedFromString = Instant.parse(isoString);
        assertEquals("ISO‑8601 string should be parsed to the correct Instant",
                expectedFromString, MapConversions.toInstant(isoString, mockConverter));

        // 4. Already an Instant → same instance
        Instant now = Instant.now();
        assertSame("If the source is already an Instant, the same instance should be returned",
                now, MapConversions.toInstant(now, mockConverter));

        // 5. Null input → null result
        assertNull("Null input should result in null output",
                MapConversions.toInstant(null, mockConverter));
    }
}
