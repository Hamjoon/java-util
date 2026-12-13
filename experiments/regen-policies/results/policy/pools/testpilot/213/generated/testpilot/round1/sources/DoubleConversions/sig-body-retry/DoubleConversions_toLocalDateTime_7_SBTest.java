package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link DoubleConversions#toLocalDateTime(Object, Converter)}.
 *
 * The original test passed {@link ZonedDateTime} and {@link LocalDateTime} instances,
 * which caused a {@code ClassCastException} because {@code DoubleConversions.toLocalDateTime}
 * expects a {@code Double} (epoch seconds) as its source value.
 *
 * This fixed test supplies a {@code Double} representing epoch seconds and verifies that
 * the conversion yields the expected {@link LocalDateTime}. The system default time‑zone
 * is temporarily set to UTC to make the test deterministic regardless of the environment
 * in which it runs.
 */
public class DoubleConversions_toLocalDateTime_7_SBTest {

    @Test
    public void testToLocalDateTimeFromDouble() {
        // Preserve the original default time‑zone and force UTC for deterministic results
        TimeZone originalZone = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // Epoch seconds for 2023‑05‑10T15:30:45Z
            Double epochSeconds = 1683731445.0;

            // Expected LocalDateTime in UTC
            LocalDateTime expected = LocalDateTime.ofInstant(Instant.ofEpochSecond(epochSeconds.longValue()), ZoneId.of("UTC"));

            // A dummy Converter – not used by the method for Double inputs
            Converter dummyConverter = Mockito.mock(Converter.class);

            // Act
            LocalDateTime result = DoubleConversions.toLocalDateTime(epochSeconds, dummyConverter);

            // Assert
            assertEquals("Double epoch seconds should be converted to the correct LocalDateTime",
                         expected, result);
        } finally {
            // Restore the original default time‑zone
            TimeZone.setDefault(originalZone);
        }
    }
}
