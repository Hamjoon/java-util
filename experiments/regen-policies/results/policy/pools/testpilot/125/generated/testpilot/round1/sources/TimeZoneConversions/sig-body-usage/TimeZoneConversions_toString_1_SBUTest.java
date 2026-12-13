package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimeZoneConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.TimeZone;

public class TimeZoneConversions_toString_1_SBUTest {

    @Test
    public void testToString() {
        // Arrange: create a mock Converter (the method does not use it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: verify that a known TimeZone returns its ID
        TimeZone utc = TimeZone.getTimeZone("UTC");
        String utcResult = TimeZoneConversions.toString(utc, mockConverter);
        assertEquals("UTC", utcResult);

        // Act & Assert: another zone
        TimeZone ny = TimeZone.getTimeZone("America/New_York");
        String nyResult = TimeZoneConversions.toString(ny, mockConverter);
        assertEquals("America/New_York", nyResult);

        // Act & Assert: passing a non‑TimeZone object should throw ClassCastException
        try {
            TimeZoneConversions.toString(new Object(), mockConverter);
            fail("Expected ClassCastException when passing non‑TimeZone object");
        } catch (ClassCastException e) {
            // Expected exception – test passes
            assertTrue(e.getMessage().contains("java.util.TimeZone"));
        }
    }
}
