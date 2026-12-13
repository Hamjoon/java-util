package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimeZoneConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZoneId;
import java.util.TimeZone;
import org.mockito.Mockito;

public class TimeZoneConversions_toZoneId_2_SBTest {

    @Test
    public void testToZoneId() {
        // Arrange: a real TimeZone instance
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        // A mock Converter – the method does not use it, but the signature requires it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the TimeZone to a ZoneId
        ZoneId result = TimeZoneConversions.toZoneId(tz, mockConverter);

        // Assert: the ZoneId matches the expected ID
        assertEquals(ZoneId.of("America/New_York"), result);

        // Additional check: passing a non‑TimeZone should result in a ClassCastException
        try {
            TimeZoneConversions.toZoneId("not a timezone", mockConverter);
            fail("Expected ClassCastException when passing a non‑TimeZone object");
        } catch (ClassCastException expected) {
            // expected path – test passes
        }
    }
}
