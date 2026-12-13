package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZoneIdConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZoneId;
import java.util.TimeZone;
import org.mockito.Mockito;

public class ZoneIdConversions_toTimeZone_2_SBTest {

    @Test
    public void testToTimeZone() {
        // Arrange: a valid ZoneId and a mock Converter (the converter is not used by the method)
        ZoneId zoneId = ZoneId.of("America/New_York");
        Converter converter = Mockito.mock(Converter.class);

        // Act: convert the ZoneId to a TimeZone
        TimeZone tz = ZoneIdConversions.toTimeZone(zoneId, converter);

        // Assert: the returned TimeZone is not null and has the same ID as the original ZoneId
        assertNotNull("TimeZone should not be null", tz);
        assertEquals("TimeZone ID should match ZoneId ID", zoneId.getId(), tz.getID());

        // Additional check: passing a non‑ZoneId object should result in a ClassCastException
        try {
            ZoneIdConversions.toTimeZone("not a ZoneId", converter);
            fail("Expected ClassCastException when passing a non‑ZoneId object");
        } catch (ClassCastException expected) {
            // Expected path – test passes
        }
    }
}
