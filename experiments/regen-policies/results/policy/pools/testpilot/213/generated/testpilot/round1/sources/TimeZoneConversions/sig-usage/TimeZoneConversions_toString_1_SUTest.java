package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimeZoneConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.TimeZone;

/**
 * Tests for {@link TimeZoneConversions#toString(Object, Converter)}.
 */
public class TimeZoneConversions_toString_1_SUTest {

    @Test
    public void testToString() {
        // Arrange: a known TimeZone and a mock Converter (the method should not need it for a TimeZone)
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        String result = TimeZoneConversions.toString(tz, mockConverter);

        // Assert: the string representation should be the TimeZone ID
        assertEquals("America/New_York", result);

        // Verify that the Converter was not used (the conversion is purely based on the TimeZone instance)
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
