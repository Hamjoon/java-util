package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.sql.Timestamp;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link OffsetDateTimeConversions#toTimestamp(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toTimestamp_7_STest {

    @Test
    public void testToTimestamp() {
        // Create an OffsetDateTime with a known instant and nanosecond fraction
        OffsetDateTime odt = OffsetDateTime.of(
                2023, 5, 10,               // year, month, day
                15, 30, 45,                // hour, minute, second
                123_456_789,               // nanosecond fraction
                ZoneOffset.UTC);          // UTC offset

        // Convert using the method under test
        Timestamp ts = OffsetDateTimeConversions.toTimestamp(odt, null);

        // Verify the result is not null
        assertNotNull("Timestamp should not be null", ts);

        // The millisecond part of the Timestamp must match the epoch milli of the OffsetDateTime
        assertEquals("Millisecond value mismatch",
                odt.toInstant().toEpochMilli(),
                ts.getTime());

        // The nanosecond part of the Timestamp must match the nanosecond part of the OffsetDateTime
        assertEquals("Nanosecond value mismatch",
                odt.getNano(),
                ts.getNanos());
    }
}
