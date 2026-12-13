package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.util.TimeZone;

/**
 * Tests for {@link StringConversions#toZoneId(Object, Converter)}.
 */
public class StringConversions_toZoneId_34_STest {

    @Test
    public void testToZoneId() {
        // Create a mock Converter – it should never be invoked for the cases we test.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Convert a simple String representing a ZoneId.
        String zoneString = "UTC";
        ZoneId resultFromString = StringConversions.toZoneId(zoneString, mockConverter);
        assertEquals(ZoneId.of("UTC"), resultFromString);

        // 2. Pass an existing ZoneId – should be returned unchanged.
        ZoneId originalZoneId = ZoneId.of("America/New_York");
        ZoneId resultFromZoneId = StringConversions.toZoneId(originalZoneId, mockConverter);
        assertSame(originalZoneId, resultFromZoneId);

        // 3. Convert a java.util.TimeZone instance.
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");
        ZoneId resultFromTimeZone = StringConversions.toZoneId(tz, mockConverter);
        // TimeZone#getID returns "GMT+02:00", which is a valid ZoneId string.
        assertEquals(ZoneId.of("GMT+02:00"), resultFromTimeZone);

        // 4. Convert a null value – should return null.
        ZoneId resultFromNull = StringConversions.toZoneId(null, mockConverter);
        assertNull(resultFromNull);

        // Verify that the mock Converter was never used.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
