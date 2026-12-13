package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZoneOffsetConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZoneOffset;
import java.util.TimeZone;

public class ZoneOffsetConversions_toTimeZone_3_STest {

    @Test
    public void testToTimeZone() {
        // 1. Convert a ZoneOffset instance
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(5, 30); // +05:30
        TimeZone tzFromOffset = ZoneOffsetConversions.toTimeZone(offset, null);
        assertNotNull("TimeZone should not be null when converting a ZoneOffset", tzFromOffset);
        assertEquals("Raw offset should match the ZoneOffset total seconds",
                offset.getTotalSeconds() * 1000L,
                tzFromOffset.getRawOffset());

        // 2. Convert a String representation of a ZoneOffset
        // The conversion method expects a ZoneOffset, so parse the string first.
        String offsetString = "+02:00";
        ZoneOffset parsedOffset = ZoneOffset.of(offsetString);
        TimeZone tzFromString = ZoneOffsetConversions.toTimeZone(parsedOffset, null);
        assertNotNull("TimeZone should not be null when converting a parsed String offset", tzFromString);
        assertEquals("Raw offset should match the parsed String offset",
                parsedOffset.getTotalSeconds() * 1000L,
                tzFromString.getRawOffset());

        // 3. Convert a null value – expected to return null (implementation‑defined, but typical)
        TimeZone tzFromNull = ZoneOffsetConversions.toTimeZone(null, null);
        assertNull("Converting null should return null", tzFromNull);
    }
}
