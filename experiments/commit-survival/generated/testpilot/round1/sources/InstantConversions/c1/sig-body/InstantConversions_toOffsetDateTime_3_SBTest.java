package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.TimeZone;

/**
 * Tests for {@link InstantConversions#toOffsetDateTime(Object, Converter)}.
 */
public class InstantConversions_toOffsetDateTime_3_SBTest {

    /**
     * Simple stub implementation of the {@link Converter} contract required for the test.
     */
    private static class SimpleConverter implements Converter {
        private final SimpleOptions options;

        SimpleConverter(TimeZone tz) {
            this.options = new SimpleOptions(tz);
        }

        @Override
        public SimpleOptions getOptions() {
            return options;
        }
    }

    /**
     * Minimal options holder exposing only {@code getTimeZone()} – the only method used by the conversion code.
     */
    private static class SimpleOptions {
        private final TimeZone timeZone;

        SimpleOptions(TimeZone timeZone) {
            this.timeZone = timeZone;
        }

        public TimeZone getTimeZone() {
            return timeZone;
        }
    }

    @Test
    public void testToOffsetDateTime() {
        // Arrange – an instant and a time‑zone whose offset we know.
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        TimeZone timeZone = TimeZone.getTimeZone("America/New_York"); // UTC‑05:00 (standard time)

        Converter converter = new SimpleConverter(timeZone);

        // Act – perform the conversion.
        OffsetDateTime actual = InstantConversions.toOffsetDateTime(instant, converter);

        // Assert – compute the expected OffsetDateTime using the same logic as the method under test.
        int offsetMillis = timeZone.getOffset(instant.toEpochMilli());
        ZoneOffset expectedOffset = ZoneOffset.ofTotalSeconds(offsetMillis / 1000);
        OffsetDateTime expected = instant.atOffset(expectedOffset);

        assertEquals("OffsetDateTime should reflect the Instant adjusted by the converter's TimeZone offset",
                     expected, actual);
    }
}
