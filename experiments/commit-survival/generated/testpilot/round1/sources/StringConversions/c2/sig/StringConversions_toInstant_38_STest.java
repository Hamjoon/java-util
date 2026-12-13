package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.util.Date;

/**
 * Tests for {@link StringConversions#toInstant(Object, Converter)}.
 */
public class StringConversions_toInstant_38_STest {

    @Test
    public void testToInstant() {
        // 1. ISO‑8601 string
        Instant fromString = StringConversions.toInstant("2023-01-02T03:04:05Z", null);
        assertEquals(Instant.parse("2023-01-02T03:04:05Z"), fromString);

        // 2. Long representing epoch milliseconds
        long epochMillis = 1609459200123L; // 2021‑01‑01T00:00:00.123Z
        Instant fromLong = StringConversions.toInstant(epochMillis, null);
        assertEquals(Instant.ofEpochMilli(epochMillis), fromLong);

        // 3. java.util.Date instance
        Date date = new Date(0L); // epoch start
        Instant fromDate = StringConversions.toInstant(date, null);
        assertEquals(Instant.EPOCH, fromDate);

        // 4. Unsupported type should result in IllegalArgumentException
        try {
            StringConversions.toInstant(new Object(), null);
            fail("Expected IllegalArgumentException for unsupported input type");
        } catch (IllegalArgumentException expected) {
            // expected exception – test passes
        }
    }
}
