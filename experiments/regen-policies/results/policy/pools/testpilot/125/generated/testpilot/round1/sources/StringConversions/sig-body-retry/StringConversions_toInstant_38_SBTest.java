package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.ZoneOffset;
import java.util.Date;

/**
 * Fixed test for {@link StringConversions#toInstant(Object, Converter)}.
 * <p>
 * The original test passed {@code null} as the {@link Converter} argument,
 * which caused a {@link NullPointerException} because the implementation
 * accesses {@code converter.getOptions()}.  This version creates a minimal
 * {@link Converter} instance and re‑uses it for all calls.
 */
public class StringConversions_toInstant_38_SBTest {

    /** A simple, reusable {@link Converter} instance for the test. */
    private static final Converter CONVERTER = new Converter();

    @Test
    public void testToInstant() {
        // 1. Null input should return null
        assertNull("Null input should produce null", StringConversions.toInstant(null, CONVERTER));

        // 2. String ISO‑8601 UTC should be parsed correctly
        String isoUtc = "2023-01-02T03:04:05Z";
        Instant expectedInstant = Instant.parse(isoUtc);
        Instant actualInstant = StringConversions.toInstant(isoUtc, CONVERTER);
        assertEquals("String ISO‑8601 UTC conversion failed", expectedInstant, actualInstant);

        // 3. java.util.Date should be converted to the same instant (epoch milliseconds)
        Date date = new Date(0L); // epoch
        Instant epochInstant = Instant.ofEpochMilli(0L);
        assertEquals("Date conversion failed", epochInstant, StringConversions.toInstant(date, CONVERTER));

        // 4. java.time.Instant should be returned unchanged
        Instant now = Instant.now();
        assertEquals("Instant conversion failed", now, StringConversions.toInstant(now, CONVERTER));

        // 5. ZonedDateTime with a non‑UTC offset should be converted to its instant correctly
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 12, 30, 45, 0, ZoneOffset.ofHours(2));
        Instant expectedFromZdt = zdt.toInstant();
        assertEquals("ZonedDateTime conversion failed", expectedFromZdt, StringConversions.toInstant(zdt, CONVERTER));
    }
}
