package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZoneIdConversions;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.util.TimeZone;

/**
 * Tests for {@link ZoneIdConversions#toTimeZone(Object, Converter)}.
 */
public class ZoneIdConversions_toTimeZone_2_SBTest {

    @Test
    public void testToTimeZone() {
        // Arrange: a valid ZoneId and a mock Converter (the converter is not used by the method)
        ZoneId zoneId = ZoneId.of("America/New_York");
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the ZoneId to a TimeZone
        TimeZone tz = ZoneIdConversions.toTimeZone(zoneId, mockConverter);

        // Assert: the resulting TimeZone should have the same ID as the original ZoneId
        assertNotNull("TimeZone should not be null", tz);
        assertEquals("TimeZone ID should match ZoneId ID", zoneId.getId(), tz.getID());

        // Additional check: passing a non‑ZoneId should result in a ClassCastException
        Object notAZoneId = "not-a-zone-id";
        try {
            ZoneIdConversions.toTimeZone(notAZoneId, mockConverter);
            fail("Expected ClassCastException when passing a non‑ZoneId object");
        } catch (ClassCastException expected) {
            // Expected path – optionally verify the message contains the offending class name
            assertThat(expected.getMessage(), Matchers.containsString("java.lang.String"));
        }
    }
}
