package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZoneIdConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.ZoneId;
import java.util.TimeZone;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class ZoneIdConversions_toTimeZone_2_STest {

    @Test
    public void testToTimeZone() {
        // Arrange – a mock Converter (the implementation under test does not use it for the cases below)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Null input should yield null
        assertNull("Null source must return null", ZoneIdConversions.toTimeZone(null, mockConverter));

        // 2. java.time.ZoneId input should be converted to a matching java.util.TimeZone
        ZoneId zoneId = ZoneId.of("UTC");
        TimeZone tzFromZoneId = ZoneIdConversions.toTimeZone(zoneId, mockConverter);
        assertNotNull("Conversion from ZoneId must not be null", tzFromZoneId);
        assertEquals("TimeZone ID must match ZoneId ID", zoneId.getId(), tzFromZoneId.getID());

        // 3. String input representing a zone ID should be converted correctly
        String zoneString = "America/Los_Angeles";
        TimeZone tzFromString = ZoneIdConversions.toTimeZone(zoneString, mockConverter);
        assertNotNull("Conversion from String must not be null", tzFromString);
        assertEquals("TimeZone ID must match the supplied string", zoneString, tzFromString.getID());

        // 4. java.util.TimeZone input should be returned unchanged (or at least equal by ID)
        TimeZone originalTz = TimeZone.getTimeZone("Europe/Paris");
        TimeZone tzFromTimeZone = ZoneIdConversions.toTimeZone(originalTz, mockConverter);
        assertNotNull("Conversion from TimeZone must not be null", tzFromTimeZone);
        // The conversion may return the same instance or an equivalent one; we verify by ID.
        assertEquals("Returned TimeZone must have the same ID as the original", originalTz.getID(), tzFromTimeZone.getID());

        // 5. Verify that the mock Converter was never interacted with (method under test should not delegate)
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
