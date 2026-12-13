package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimeZoneConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.TimeZone;

public class TimeZoneConversions_toString_1_SBTest {

    @Test
    public void testToString() {
        // Arrange: a valid TimeZone and a mock Converter (not used by the method)
        TimeZone utc = TimeZone.getTimeZone("UTC");
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the TimeZone to its string representation
        String result = TimeZoneConversions.toString(utc, mockConverter);

        // Assert: the ID of the TimeZone is returned
        assertEquals("UTC", result);

        // Act & Assert: passing a non‑TimeZone object should throw a ClassCastException
        try {
            TimeZoneConversions.toString("not a timezone", mockConverter);
            fail("Expected ClassCastException when passing a non‑TimeZone object");
        } catch (ClassCastException e) {
            // Expected exception – test passes
        }
    }
}
