package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.util.Date;

/**
 * Tests for {@link StringConversions#toInstant(Object, Converter)}.
 */
public class StringConversions_toInstant_38_SBTest {

    @Test
    public void testToInstant() {
        // Prepare a known instant
        Instant expected = Instant.parse("2023-01-02T03:04:05Z");

        // 1. Convert from an ISO‑8601 string
        String isoString = expected.toString(); // "2023-01-02T03:04:05Z"
        Instant fromString = StringConversions.toInstant(isoString, null);
        assertEquals("String conversion failed", expected, fromString);

        // 2. Convert from a java.util.Date
        Date date = Date.from(expected);
        Instant fromDate = StringConversions.toInstant(date, null);
        assertEquals("Date conversion failed", expected, fromDate);

        // 3. Convert from a java.time.Instant (should be identity)
        Instant fromInstant = StringConversions.toInstant(expected, null);
        assertEquals("Instant conversion failed", expected, fromInstant);

        // 4. Convert from null (should return null)
        assertNull("Null input should return null", StringConversions.toInstant(null, null));

        // 5. Convert from an unsupported type (e.g., Integer) – should also return null
        assertNull("Unsupported type should return null", StringConversions.toInstant(12345, null));
    }
}
