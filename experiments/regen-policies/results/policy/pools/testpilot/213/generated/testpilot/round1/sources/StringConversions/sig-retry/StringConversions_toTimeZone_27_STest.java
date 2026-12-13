package com.cedarsoftware.util.convert;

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
        // Arrange – a mock Converter (the implementation under test does not rely on it for the cases below)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Null input should return null
        assertNull("Null source should produce null TimeZone",
                StringConversions.toTimeZone(null, mockConverter));

        // 2. Converting a valid zone ID string (e.g., UTC)
        String utcId = "UTC";
        TimeZone expectedUtc = TimeZone.getTimeZone(utcId);
        TimeZone actualUtc = StringConversions.toTimeZone(utcId, mockConverter);
        assertNotNull("Conversion of a valid zone ID should not be null", actualUtc);
        assertEquals("Converted TimeZone ID should match expected (UTC)", expectedUtc.getID(), actualUtc.getID());

        // 3. Converting another valid zone ID string
        String zoneId = "America/New_York";
        TimeZone expected = TimeZone.getTimeZone(zoneId);
        TimeZone actual = StringConversions.toTimeZone(zoneId, mockConverter);
        assertNotNull("Conversion of a valid zone ID should not be null", actual);
        assertEquals("Converted TimeZone ID should match expected", expected.getID(), actual.getID());

        // 4. Converting a GMT offset string (e.g., GMT+02:00)
        String offset = "GMT+02:00";
        TimeZone expectedOffset = TimeZone.getTimeZone(offset);
        TimeZone actualOffset = StringConversions.toTimeZone(offset, mockConverter);
        assertNotNull("Conversion of a GMT offset string should not be null", actualOffset);
        assertEquals("Converted GMT offset TimeZone ID should match expected",
                expectedOffset.getID(), actualOffset.getID());

        // 5. Verify that the mock Converter is never invoked for the above simple cases
        Mockito.verifyNoInteractions(mockConverter);
    }
}
