package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.sql.Timestamp;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.LocalDateTime;

/**
 * Tests for {@link ZonedDateTimeConversions#toTimestamp(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toTimestamp_9_STest {

    @Test
    public void testToTimestamp() {
        // Arrange – a known ZonedDateTime in UTC
        ZonedDateTime zdt = ZonedDateTime.of(
                2023, 5, 10,               // year, month, day
                15, 30, 45, 123_000_000,   // hour, minute, second, nano‑of‑second
                ZoneId.of("UTC"));         // zone

        // Act – convert using the static method (no custom Converter needed)
        Timestamp ts = ZonedDateTimeConversions.toTimestamp(zdt, null);

        // Assert – the Timestamp should represent the same instant as the ZonedDateTime
        // Build the expected Timestamp from the equivalent LocalDateTime (UTC)
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 10, 15, 30, 45, 123_000_000);
        Timestamp expected = Timestamp.valueOf(ldt);
        assertEquals("Timestamp value should match the ZonedDateTime instant", expected, ts);
        assertEquals("Nanosecond part should be preserved", expected.getNanos(), ts.getNanos());
    }
}
