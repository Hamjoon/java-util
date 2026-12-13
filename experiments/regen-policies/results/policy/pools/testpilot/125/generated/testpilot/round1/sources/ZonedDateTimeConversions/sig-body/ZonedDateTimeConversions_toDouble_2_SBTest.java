package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.Instant;

/**
 * Tests for {@link ZonedDateTimeConversions#toDouble(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toDouble_2_SBTest {

    @Test
    public void testToDouble() {
        // Arrange: a known ZonedDateTime with nanosecond precision
        ZonedDateTime zdt = ZonedDateTime.of(
                2023, 5, 10,               // year, month, day
                12, 34, 56,                // hour, minute, second
                123_456_789,               // nanosecond
                ZoneOffset.UTC);          // UTC zone

        // Expected double value: epoch seconds + fractional nanoseconds
        Instant instant = zdt.toInstant();
        double expected = instant.getEpochSecond() + instant.getNano() / 1_000_000_000d;

        // Act: invoke the conversion (converter is not used by the implementation)
        double actual = ZonedDateTimeConversions.toDouble(zdt, (Converter) null);

        // Assert: the conversion matches the expected double value
        assertEquals("Converted double value does not match expected epoch seconds with fraction",
                expected, actual, 1e-12);
    }
}
