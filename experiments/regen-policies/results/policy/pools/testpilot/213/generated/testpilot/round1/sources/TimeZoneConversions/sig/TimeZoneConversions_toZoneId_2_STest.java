package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimeZoneConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZoneId;
import java.util.TimeZone;
import org.mockito.Mockito;

/**
 * Tests for {@link TimeZoneConversions#toZoneId(Object, Converter)}.
 */
public class TimeZoneConversions_toZoneId_2_STest {

    @Test
    public void testToZoneId() {
        // Arrange – a mock Converter (not used for the simple inputs we test)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Convert from a String zone ID
        String zoneString = "America/New_York";
        ZoneId resultFromString = TimeZoneConversions.toZoneId(zoneString, mockConverter);
        assertNotNull("Resulting ZoneId from String should not be null", resultFromString);
        assertEquals("ZoneId from String should match expected", ZoneId.of(zoneString), resultFromString);

        // 2. Convert from a java.util.TimeZone instance
        TimeZone tz = TimeZone.getTimeZone("UTC");
        ZoneId resultFromTimeZone = TimeZoneConversions.toZoneId(tz, mockConverter);
        assertNotNull("Resulting ZoneId from TimeZone should not be null", resultFromTimeZone);
        assertEquals("ZoneId from TimeZone should match expected", ZoneId.of("UTC"), resultFromTimeZone);
    }
}
