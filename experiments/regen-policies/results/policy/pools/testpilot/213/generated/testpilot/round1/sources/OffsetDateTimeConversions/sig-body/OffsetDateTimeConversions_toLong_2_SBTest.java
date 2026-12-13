package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link OffsetDateTimeConversions#toLong(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toLong_2_SBTest {

    @Test
    public void testToLong() {
        // Test with UTC offset
        OffsetDateTime utcDateTime = OffsetDateTime.of(2023, 1, 1, 12, 34, 56, 0, ZoneOffset.UTC);
        long expectedUtc = utcDateTime.toInstant().toEpochMilli();
        long actualUtc = OffsetDateTimeConversions.toLong(utcDateTime, null);
        assertEquals("Epoch milli for UTC OffsetDateTime should match", expectedUtc, actualUtc);

        // Test with a non‑UTC offset (e.g., +05:30)
        OffsetDateTime offsetDateTime = OffsetDateTime.of(2023, 1, 1, 12, 34, 56, 0, ZoneOffset.ofHoursMinutes(5, 30));
        long expectedOffset = offsetDateTime.toInstant().toEpochMilli();
        long actualOffset = OffsetDateTimeConversions.toLong(offsetDateTime, null);
        assertEquals("Epoch milli for non‑UTC OffsetDateTime should match", expectedOffset, actualOffset);
    }
}
