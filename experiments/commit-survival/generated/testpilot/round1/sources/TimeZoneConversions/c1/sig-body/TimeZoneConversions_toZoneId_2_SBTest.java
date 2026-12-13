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
        // Arrange: a valid TimeZone instance
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        ZoneId expected = tz.toZoneId();
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the TimeZone to a ZoneId
        ZoneId actual = TimeZoneConversions.toZoneId(tz, mockConverter);

        // Assert: the conversion yields the expected ZoneId
        assertEquals("The ZoneId returned should match the TimeZone's ZoneId", expected, actual);

        // Act & Assert: passing a non‑TimeZone object should result in a ClassCastException
        try {
            TimeZoneConversions.toZoneId("not a TimeZone", mockConverter);
            fail("Expected ClassCastException when converting a non‑TimeZone object");
        } catch (ClassCastException e) {
            // Expected exception – test passes
        }
    }
}
