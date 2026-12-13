package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.time.ZoneOffset;

public class OffsetDateTimeConversions_toZonedDateTime_13_STest {

    @Test
    public void testToZonedDateTime() {
        // Create an OffsetDateTime with a non‑UTC offset and a specific instant
        OffsetDateTime offsetDateTime = OffsetDateTime.of(
                2023, 5, 10,               // year, month, day
                12, 34, 56, 123_456_789,   // hour, minute, second, nano
                ZoneOffset.ofHoursMinutes(2, 30)); // +02:30 offset

        // Convert using the method under test
        ZonedDateTime zonedDateTime = OffsetDateTimeConversions.toZonedDateTime(offsetDateTime, null);

        // Verify the conversion preserved the instant and the offset as the zone
        assertNotNull("Resulting ZonedDateTime should not be null", zonedDateTime);
        assertEquals("Instant should be preserved",
                offsetDateTime.toInstant(),
                zonedDateTime.toInstant());
        assertEquals("Zone offset should be preserved as the zone",
                offsetDateTime.getOffset(),
                zonedDateTime.getOffset());

        // Verify that a null source returns null (graceful handling)
        assertNull("Null input should yield null output",
                OffsetDateTimeConversions.toZonedDateTime(null, null));
    }
}
