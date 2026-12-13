package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.TimeZone;

/**
 * Tests for {@link StringConversions#toTimeZone(Object, Converter)}.
 */
public class StringConversions_toTimeZone_27_STest {

    @Test
    public void testToTimeZone() {
        // Arrange – a mock Converter that should never be used for the cases below
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Input is already a TimeZone – should be returned unchanged
        TimeZone ny = TimeZone.getTimeZone("America/New_York");
        assertSame("When the source object is a TimeZone it must be returned unchanged",
                ny, StringConversions.toTimeZone(ny, mockConverter));

        // 2. Input is a valid zone ID string – should be converted to the matching TimeZone
        TimeZone paris = StringConversions.toTimeZone("Europe/Paris", mockConverter);
        assertNotNull("Conversion from a valid zone ID string must not return null", paris);
        assertEquals("Europe/Paris", paris.getID());

        // 3. Input is a GMT offset string – should be parsed correctly
        TimeZone gmtPlusTwo = StringConversions.toTimeZone("GMT+02:00", mockConverter);
        assertNotNull("Conversion from a GMT offset string must not return null", gmtPlusTwo);
        // GMT+02:00 corresponds to a raw offset of 2 hours in milliseconds
        assertEquals("Raw offset for GMT+02:00 should be 2 hours in ms",
                2 * 60 * 60 * 1000, gmtPlusTwo.getRawOffset());

        // 4. Null input – should return null
        assertNull("Null input must result in null output", StringConversions.toTimeZone(null, mockConverter));

        // Verify that the mock Converter was never invoked – the method should handle all cases itself
        Mockito.verifyNoInteractions(mockConverter);
    }
}
