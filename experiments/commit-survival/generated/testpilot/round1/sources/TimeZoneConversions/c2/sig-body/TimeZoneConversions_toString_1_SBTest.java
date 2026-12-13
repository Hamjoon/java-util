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
        // Arrange: create a known TimeZone instance and a mock Converter (not used by the method)
        TimeZone tz = TimeZone.getTimeZone("Europe/Paris");
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static toString method
        String result = TimeZoneConversions.toString(tz, mockConverter);

        // Assert: the result should be the ID of the supplied TimeZone
        assertEquals("Europe/Paris", result);
    }
}
