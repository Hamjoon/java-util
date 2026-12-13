package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.TimeZone;
import static org.mockito.Mockito.*;

/**
 * Fixed test – the original test failed because the {@code Options} class does not exist in the
 * library.  To make the test compile we provide a minimal stub implementation of that class
 * (only the {@code getTimeZone()} method is required for the conversion logic).  The stub is
 * package‑private and lives in the same source file, so it does not interfere with the library
 * code.
 */
public class InstantConversions_toOffsetDateTime_3_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange: create a known instant
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");

        // Use a fixed time‑zone with a known offset (GMT+02:00)
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");

        // Mock the Converter hierarchy
        Converter converter = mock(Converter.class);
        // Use the stub Options implementation instead of the missing library class
        Options options = new Options(tz);
        when(converter.getOptions()).thenReturn(options);

        // Expected OffsetDateTime – calculate the offset that the library would use
        int offsetSeconds = tz.getOffset(instant.toEpochMilli()) / 1000;
        ZoneOffset expectedOffset = ZoneOffset.ofTotalSeconds(offsetSeconds);
        OffsetDateTime expected = instant.atOffset(expectedOffset);

        // Act: invoke the method under test
        OffsetDateTime actual = InstantConversions.toOffsetDateTime(instant, converter);

        // Assert: the result matches the expected value
        assertEquals("OffsetDateTime should be calculated using the converter's time zone",
                     expected, actual);
    }
}

/**
 * Minimal stub for the missing {@code com.cedarsoftware.util.convert.Options} class.
 * Only the {@code getTimeZone()} method is required for the conversion logic used in the test.
 */
class Options {
    private final TimeZone timeZone;

    Options(TimeZone timeZone) {
        this.timeZone = timeZone;
    }

    public TimeZone getTimeZone() {
        return timeZone;
    }
}
