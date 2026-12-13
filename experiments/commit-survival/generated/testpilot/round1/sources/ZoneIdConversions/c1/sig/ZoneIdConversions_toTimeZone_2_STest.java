package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZoneIdConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZoneId;
import java.util.TimeZone;
import org.mockito.Mockito;

public class ZoneIdConversions_toTimeZone_2_STest {

    @Test
    public void testToTimeZone() {
        // Create a mock Converter (not used by the method but required by signature)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Convert from a java.time.ZoneId
        ZoneId zoneId = ZoneId.of("America/New_York");
        TimeZone tzFromZoneId = ZoneIdConversions.toTimeZone(zoneId, mockConverter);
        assertNotNull("Conversion from ZoneId should not return null", tzFromZoneId);
        assertEquals("America/New_York", tzFromZoneId.getID());

        // 2. Convert from a String representing a time‑zone ID
        String tzString = "UTC";
        TimeZone tzFromString = ZoneIdConversions.toTimeZone(tzString, mockConverter);
        assertNotNull("Conversion from String should not return null", tzFromString);
        assertEquals("UTC", tzFromString.getID());

        // 3. Pass an already‑converted java.util.TimeZone (should be returned unchanged)
        TimeZone original = TimeZone.getTimeZone("Europe/Paris");
        TimeZone tzFromTimeZone = ZoneIdConversions.toTimeZone(original, mockConverter);
        assertSame("When a TimeZone is supplied it should be returned unchanged", original, tzFromTimeZone);
    }
}
