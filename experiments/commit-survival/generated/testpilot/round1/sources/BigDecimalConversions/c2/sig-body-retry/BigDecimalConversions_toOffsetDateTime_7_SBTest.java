package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.Instant;
import java.util.TimeZone;

/**
 * Tests for {@link BigDecimalConversions#toOffsetDateTime(Object, Converter)}.
 */
public class BigDecimalConversions_toOffsetDateTime_7_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Preserve the original default time‑zone so we can restore it after the test.
        TimeZone originalZone = TimeZone.getDefault();
        try {
            // Force the JVM default zone to UTC – this makes the conversion deterministic.
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // The BigDecimal value representing the epoch second 0.
            BigDecimal epochZero = BigDecimal.valueOf(0L);

            // The Converter instance required by the method (its options are not used in this case).
            Converter converter = new Converter();

            // Call the method under test.
            OffsetDateTime result = BigDecimalConversions.toOffsetDateTime(epochZero, converter);

            // Expected OffsetDateTime is the epoch instant at UTC.
            OffsetDateTime expected = OffsetDateTime.ofInstant(Instant.EPOCH, ZoneOffset.UTC);

            assertEquals("The converted OffsetDateTime should match the epoch at UTC", expected, result);
        } finally {
            // Restore the original default time‑zone to avoid side effects on other tests.
            TimeZone.setDefault(originalZone);
        }
    }
}
