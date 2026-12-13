package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.TimeZone;

/**
 * Tests for {@link LocalDateTimeConversions#toInstant(Object, Converter)}.
 */
public class LocalDateTimeConversions_toInstant_3_SBTest {

    @Test
    public void testToInstant() {
        // Ensure the system default zone is UTC so the conversion is deterministic
        TimeZone originalZone = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // Arrange – a known LocalDateTime (UTC) and a mock Converter (not used for this path)
            LocalDateTime ldt = LocalDateTime.of(2023, 5, 10, 12, 30, 45, 0);
            Object from = ldt;
            Converter converter = Mockito.mock(Converter.class);

            // Act – convert to Instant via the method under test
            Instant instant = LocalDateTimeConversions.toInstant(from, converter);

            // Expected Instant is the one obtained by interpreting the LocalDateTime in UTC
            Instant expected = ldt.atZone(ZoneId.of("UTC")).toInstant();

            // Assert – the Instant should be exactly the one represented by the LocalDateTime in UTC
            assertEquals("Instant derived from LocalDateTime does not match expected value",
                         expected, instant);

            // Additional sanity checks: the same Instant should be equal to itself and have the expected epoch second
            assertEquals(expected.getEpochSecond(), instant.getEpochSecond());
            assertEquals(expected.getNano(), instant.getNano());
        } finally {
            // Restore the original default time zone to avoid side‑effects on other tests
            TimeZone.setDefault(originalZone);
        }
    }
}
