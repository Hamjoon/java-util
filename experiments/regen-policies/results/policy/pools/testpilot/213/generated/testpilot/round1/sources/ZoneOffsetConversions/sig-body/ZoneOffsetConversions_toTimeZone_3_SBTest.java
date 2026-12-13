package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZoneOffsetConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.ZoneOffset;
import java.util.TimeZone;
import static org.junit.Assert.*;

public class ZoneOffsetConversions_toTimeZone_3_SBTest {

    @Test
    public void testToTimeZone() {
        // Arrange – create a mock Converter (the method does not use it, but we pass it anyway)
        Converter mockConverter = org.mockito.Mockito.mock(Converter.class);

        // 1. UTC should map to the plain "GMT" ID
        ZoneOffset utc = ZoneOffset.UTC;
        TimeZone tzUtc = ZoneOffsetConversions.toTimeZone(utc, mockConverter);
        assertNotNull("TimeZone for UTC must not be null", tzUtc);
        assertEquals("GMT", tzUtc.getID());

        // 2. Positive offset (+02:00) should map to "GMT+02:00"
        ZoneOffset plusTwo = ZoneOffset.ofHours(2);
        TimeZone tzPlusTwo = ZoneOffsetConversions.toTimeZone(plusTwo, mockConverter);
        assertNotNull("TimeZone for +02:00 must not be null", tzPlusTwo);
        assertEquals("GMT+02:00", tzPlusTwo.getID());

        // 3. Negative offset (-05:00) should map to "GMT-05:00"
        ZoneOffset minusFive = ZoneOffset.ofHours(-5);
        TimeZone tzMinusFive = ZoneOffsetConversions.toTimeZone(minusFive, mockConverter);
        assertNotNull("TimeZone for -05:00 must not be null", tzMinusFive);
        assertEquals("GMT-05:00", tzMinusFive.getID());

        // 4. Verify that the mock Converter was never interacted with (method is pure)
        org.mockito.Mockito.verifyZeroInteractions(mockConverter);
    }
}
