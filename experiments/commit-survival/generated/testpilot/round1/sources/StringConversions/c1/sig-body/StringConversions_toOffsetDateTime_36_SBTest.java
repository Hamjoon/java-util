package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

public class StringConversions_toOffsetDateTime_36_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // 1. Convert an ISO‑8601 string with an explicit offset
        String isoString = "2023-08-15T12:34:56+02:00";
        OffsetDateTime fromString = StringConversions.toOffsetDateTime(isoString, null);
        assertNotNull("Conversion from String should not be null", fromString);
        assertEquals(2023, fromString.getYear());
        assertEquals(8, fromString.getMonthValue());
        assertEquals(15, fromString.getDayOfMonth());
        assertEquals(12, fromString.getHour());
        assertEquals(34, fromString.getMinute());
        assertEquals(56, fromString.getSecond());
        assertEquals(ZoneOffset.ofHours(2), fromString.getOffset());

        // 2. Pass an OffsetDateTime directly – the method should return an equal value
        OffsetDateTime original = OffsetDateTime.of(2021, 5, 10, 9, 30, 0, 0,
                                                    ZoneOffset.ofHoursMinutes(-5, 0));
        OffsetDateTime fromOffset = StringConversions.toOffsetDateTime(original, null);
        assertNotNull("Conversion from OffsetDateTime should not be null", fromOffset);
        assertEquals("Result should be equal to the original OffsetDateTime", original, fromOffset);

        // 3. Null input should yield null output
        assertNull("Null input must produce null output",
                   StringConversions.toOffsetDateTime(null, null));
    }
}
