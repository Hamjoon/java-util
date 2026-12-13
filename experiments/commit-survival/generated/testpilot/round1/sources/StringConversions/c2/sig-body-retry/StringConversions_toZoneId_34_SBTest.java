package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZoneId;
import java.util.TimeZone;

public class StringConversions_toZoneId_34_SBTest {

    @Test
    public void testToZoneId() {
        // Converter is not used by the method; passing null is fine.
        Converter converter = null;

        // 1. Empty or null string should return null.
        assertNull("Empty string should return null", StringConversions.toZoneId("", converter));
        assertNull("Null string should return null", StringConversions.toZoneId(null, converter));

        // 2. Valid IANA zone ID should be returned unchanged.
        ZoneId utc = StringConversions.toZoneId("UTC", converter);
        assertEquals("UTC zone ID should be returned", ZoneId.of("UTC"), utc);

        ZoneId ny = StringConversions.toZoneId("America/New_York", converter);
        assertEquals("America/New_York zone ID should be returned", ZoneId.of("America/New_York"), ny);

        // 3. Legacy short ID (e.g., PST) should be resolved via TimeZone and converted.
        ZoneId pstFromString = StringConversions.toZoneId("PST", converter);
        ZoneId pstFromTimeZone = TimeZone.getTimeZone("PST").toZoneId();
        assertEquals("Legacy PST should be resolved via TimeZone", pstFromTimeZone, pstFromString);

        // 4. Unknown zone ID should throw IllegalArgumentException.
        try {
            StringConversions.toZoneId("NoSuchZone_12345", converter);
            fail("Expected IllegalArgumentException for unknown zone ID");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should contain the unknown ID",
                    e.getMessage().contains("Unknown time-zone ID"));
        }
    }
}
