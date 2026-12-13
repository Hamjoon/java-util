package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.util.Date;

/**
 * Fixed test for {@link StringConversions#toInstant(Object, Converter)}.
 * The original test passed {@code null} as the {@link Converter} argument,
 * which caused a {@link NullPointerException} inside the implementation.
 * This version creates a default {@link Converter} instance and re‑uses it
 * for all conversion calls.
 */
public class StringConversions_toInstant_38_SBTest {

    @Test
    public void testToInstant() {
        // Create a default Converter instance – it provides the required options
        Converter converter = new Converter();

        // null input should return null (converter must be non‑null)
        assertNull(StringConversions.toInstant(null, converter));

        // Instant input should be returned unchanged
        Instant now = Instant.now();
        assertEquals(now, StringConversions.toInstant(now, converter));

        // java.util.Date should be converted to the equivalent Instant
        Date epochDate = new Date(0L);
        Instant epochInstant = Instant.ofEpochMilli(0L);
        assertEquals(epochInstant, StringConversions.toInstant(epochDate, converter));

        // ISO‑8601 UTC string should be parsed correctly
        String isoUtc = "2023-03-15T10:15:30Z";
        Instant expectedUtc = Instant.parse(isoUtc);
        assertEquals(expectedUtc, StringConversions.toInstant(isoUtc, converter));

        // ISO‑8601 string with offset should be converted to the same instant as UTC
        String isoOffset = "2023-03-15T12:15:30+02:00";
        Instant expectedOffset = Instant.parse("2023-03-15T10:15:30Z"); // same moment as isoUtc
        assertEquals(expectedOffset, StringConversions.toInstant(isoOffset, converter));
    }
}
