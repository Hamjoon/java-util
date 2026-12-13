package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link ZonedDateTimeConversions#toLong(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toLong_1_SBTest {

    @Test
    public void testToLong() {
        // Arrange: create a ZonedDateTime in UTC and another in a non‑UTC zone.
        ZonedDateTime utcDateTime = ZonedDateTime.of(2023, 5, 10, 12, 34, 56, 0, ZoneId.of("UTC"));
        ZonedDateTime nyDateTime  = ZonedDateTime.of(2023, 5, 10, 8, 34, 56, 0, ZoneId.of("America/New_York"));

        // Expected epoch milliseconds are derived from the instant, which is zone‑independent.
        long expectedUtc = utcDateTime.toInstant().toEpochMilli();
        long expectedNy  = nyDateTime.toInstant().toEpochMilli();

        // Act: invoke the conversion method. The Converter argument is not used, so null is acceptable.
        long actualUtc = ZonedDateTimeConversions.toLong(utcDateTime, null);
        long actualNy  = ZonedDateTimeConversions.toLong(nyDateTime, null);

        // Assert: the returned values must match the instant‑based epoch milliseconds.
        assertEquals("UTC ZonedDateTime should convert to correct epoch millis", expectedUtc, actualUtc);
        assertEquals("New York ZonedDateTime should convert to correct epoch millis", expectedNy, actualNy);
    }
}
