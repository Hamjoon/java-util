package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZoneId;
import java.util.TimeZone;

public class StringConversions_toZoneId_34_SBTest {

    @Test
    public void testToZoneId() {
        // 1. Empty or null string should return null
        assertNull(StringConversions.toZoneId("", null));
        assertNull(StringConversions.toZoneId(null, null));

        // 2. Valid IANA zone ID should be returned unchanged
        ZoneId utc = StringConversions.toZoneId("UTC", null);
        assertEquals(ZoneId.of("UTC"), utc);

        ZoneId ny = StringConversions.toZoneId("America/New_York", null);
        assertEquals(ZoneId.of("America/New_York"), ny);

        // 3. Legacy time‑zone IDs that are not IANA IDs but are known to TimeZone
        //    should be converted via TimeZone.toZoneId()
        ZoneId estFromString = StringConversions.toZoneId("EST", null);
        ZoneId estFromTZ = TimeZone.getTimeZone("EST").toZoneId();
        assertEquals(estFromTZ, estFromString);

        // 4. Unknown zone ID should cause IllegalArgumentException
        try {
            StringConversions.toZoneId("THIS_IS_NOT_A_ZONE", null);
            fail("Expected IllegalArgumentException for unknown zone ID");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Unknown time-zone ID"));
        }
    }
}
