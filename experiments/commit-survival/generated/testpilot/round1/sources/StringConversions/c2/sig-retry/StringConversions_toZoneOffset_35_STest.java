package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.ZoneOffset;

import static org.junit.Assert.*;

public class StringConversions_toZoneOffset_35_STest {

    @Test
    public void testToZoneOffset() {
        // Arrange – a mock Converter (the implementation under test does not use it for the cases below)
        Converter converter = Mockito.mock(Converter.class);

        // Act & Assert – null input should return null
        assertNull(StringConversions.toZoneOffset(null, converter));

        // Act & Assert – the literal "Z" should map to UTC
        assertEquals(ZoneOffset.UTC, StringConversions.toZoneOffset("Z", converter));

        // Act & Assert – positive offset with hour and minute
        assertEquals(ZoneOffset.ofHoursMinutes(2, 0), StringConversions.toZoneOffset("+02:00", converter));

        // Act & Assert – negative offset with hour and minute
        assertEquals(ZoneOffset.ofHoursMinutes(-5, -30), StringConversions.toZoneOffset("-05:30", converter));

        // Act & Assert – passing a string that represents an existing ZoneOffset should return an equal instance
        // (the implementation creates a new ZoneOffset, so we check equality rather than identity)
        assertEquals(ZoneOffset.ofHours(3), StringConversions.toZoneOffset("+03:00", converter));

        // Act & Assert – an invalid string should cause an IllegalArgumentException
        try {
            StringConversions.toZoneOffset("invalid-format", converter);
            fail("Expected IllegalArgumentException for an invalid zone offset string");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
