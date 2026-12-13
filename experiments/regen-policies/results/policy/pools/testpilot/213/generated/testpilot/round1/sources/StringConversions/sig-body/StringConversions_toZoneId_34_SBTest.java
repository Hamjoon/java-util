package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.time.ZoneId;
import java.util.TimeZone;

public class StringConversions_toZoneId_34_SBTest {

    @Test
    public void testToZoneId() {
        // Empty string should return null
        assertNull(StringConversions.toZoneId("", null));

        // Null input should also return null (casting null to String yields null)
        assertNull(StringConversions.toZoneId(null, null));

        // Valid ZoneId string should be converted directly
        ZoneId expectedNy = ZoneId.of("America/New_York");
        ZoneId actualNy = StringConversions.toZoneId("America/New_York", null);
        assertEquals(expectedNy, actualNy);

        // Invalid ZoneId but valid TimeZone (e.g., GMT+2) should fall back to TimeZone conversion
        String tzId = "GMT+2";
        ZoneId expectedTz = TimeZone.getTimeZone(tzId).toZoneId();
        ZoneId actualTz = StringConversions.toZoneId(tzId, null);
        assertEquals(expectedTz, actualTz);

        // Completely unknown zone should throw IllegalArgumentException
        try {
            StringConversions.toZoneId("NotARealZone", null);
            fail("Expected IllegalArgumentException for unknown time-zone ID");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Unknown time-zone ID"));
        }
    }
}
