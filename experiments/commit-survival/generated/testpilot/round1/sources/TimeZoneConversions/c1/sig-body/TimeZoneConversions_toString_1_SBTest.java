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
        // Arrange: a known TimeZone and a mock Converter (not used by the method)
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        Converter converter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        String result = TimeZoneConversions.toString(tz, converter);

        // Assert: the returned string should be the ID of the TimeZone
        assertEquals("America/New_York", result);

        // Additional check: passing null should result in a NullPointerException
        try {
            TimeZoneConversions.toString(null, converter);
            fail("Expected NullPointerException when 'from' argument is null");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}
