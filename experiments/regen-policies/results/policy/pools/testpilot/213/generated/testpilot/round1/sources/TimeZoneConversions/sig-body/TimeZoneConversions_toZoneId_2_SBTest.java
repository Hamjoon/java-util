package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimeZoneConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.util.TimeZone;

public class TimeZoneConversions_toZoneId_2_SBTest {

    @Test
    public void testToZoneId() {
        // Arrange: create a TimeZone and a mock Converter (not used by the method)
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        ZoneId expected = tz.toZoneId();
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        ZoneId result = TimeZoneConversions.toZoneId(tz, mockConverter);

        // Assert: the returned ZoneId matches the expected value
        assertEquals("The ZoneId returned should match the TimeZone's ZoneId", expected, result);

        // Additional check: passing a non‑TimeZone object should result in a ClassCastException
        Object notATimeZone = "not a time zone";
        try {
            TimeZoneConversions.toZoneId(notATimeZone, mockConverter);
            fail("Expected ClassCastException when passing a non‑TimeZone object");
        } catch (ClassCastException e) {
            // Expected exception – test passes
        }
    }
}
