package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

public class StringConversions_toOffsetDateTime_36_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // 1. Convert an ISO‑8601 offset date‑time string
        String isoString = "2023-03-25T10:15:30+01:00";
        OffsetDateTime fromString = StringConversions.toOffsetDateTime(isoString, null);
        assertNotNull("Conversion from ISO string should not be null", fromString);
        OffsetDateTime expectedFromString = OffsetDateTime.of(2023, 3, 25, 10, 15, 30, 0, ZoneOffset.ofHours(1));
        assertEquals("OffsetDateTime parsed from string does not match expected value", expectedFromString, fromString);

        // 2. Convert a ZonedDateTime (Europe/Paris on 2023‑03‑25 is UTC+01:00)
        ZonedDateTime zoned = ZonedDateTime.of(2023, 3, 25, 10, 15, 30, 0, ZoneId.of("Europe/Paris"));
        OffsetDateTime fromZoned = StringConversions.toOffsetDateTime(zoned, null);
        assertNotNull("Conversion from ZonedDateTime should not be null", fromZoned);
        assertEquals("OffsetDateTime derived from ZonedDateTime does not match expected value",
                     zoned.toOffsetDateTime(), fromZoned);

        // 3. Null input should yield null result
        assertNull("Conversion of null should return null", StringConversions.toOffsetDateTime(null, null));
    }
}
