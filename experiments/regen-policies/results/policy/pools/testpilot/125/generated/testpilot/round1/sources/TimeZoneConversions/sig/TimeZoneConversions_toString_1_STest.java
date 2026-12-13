package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimeZoneConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.TimeZone;

public class TimeZoneConversions_toString_1_STest {

    @Test
    public void testToString() {
        // Create a mock Converter – the implementation of toString does not use it,
        // but the method signature requires it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1️⃣ Convert a java.util.TimeZone instance to its ID string.
        TimeZone utc = TimeZone.getTimeZone("UTC");
        String utcString = TimeZoneConversions.toString(utc, mockConverter);
        assertEquals("UTC", utcString);

        // 2️⃣ Pass a plain String – the conversion should return the same value unchanged.
        String zoneId = "America/New_York";
        String resultFromString = TimeZoneConversions.toString(zoneId, mockConverter);
        assertEquals(zoneId, resultFromString);

        // 3️⃣ Verify that a null input yields null (no NPE should be thrown).
        assertNull(TimeZoneConversions.toString(null, mockConverter));
    }
}
