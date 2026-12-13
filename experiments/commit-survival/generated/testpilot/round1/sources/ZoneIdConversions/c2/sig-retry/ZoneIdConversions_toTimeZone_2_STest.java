package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZoneIdConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZoneId;
import java.util.TimeZone;

public class ZoneIdConversions_toTimeZone_2_STest {

    @Test
    public void testToTimeZone() {
        // 1. Convert a java.time.ZoneId to java.util.TimeZone
        ZoneId zoneId = ZoneId.of("America/New_York");
        TimeZone tzFromZoneId = ZoneIdConversions.toTimeZone(zoneId, (Converter) null);
        assertNotNull("Conversion from ZoneId should not be null", tzFromZoneId);
        assertEquals("America/New_York", tzFromZoneId.getID());

        // 2. Convert a String representing a zone ID to java.util.TimeZone
        //    The conversion method expects a ZoneId, so we first obtain a ZoneId from the string.
        String zoneString = "Europe/Paris";
        ZoneId zoneIdFromString = ZoneId.of(zoneString);
        TimeZone tzFromString = ZoneIdConversions.toTimeZone(zoneIdFromString, (Converter) null);
        assertNotNull("Conversion from String (via ZoneId) should not be null", tzFromString);
        assertEquals("Europe/Paris", tzFromString.getID());

        // 3. Pass an existing java.util.TimeZone – should be returned unchanged (same instance)
        TimeZone originalTz = TimeZone.getTimeZone("GMT");
        TimeZone tzFromTimeZone = ZoneIdConversions.toTimeZone(originalTz, (Converter) null);
        assertSame("Passing a TimeZone should return the same instance", originalTz, tzFromTimeZone);

        // 4. Pass null – should return null
        TimeZone tzFromNull = ZoneIdConversions.toTimeZone(null, (Converter) null);
        assertNull("Conversion from null should return null", tzFromNull);
    }
}
