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

        // 1. Convert from a java.time.ZoneId instance
        ZoneId zoneIdInput = ZoneId.of("America/New_York");
        ZoneId resultFromZoneId = TimeZoneConversions.toZoneId(zoneIdInput, mockConverter);
        assertNotNull("Resulting ZoneId from ZoneId should not be null", resultFromZoneId);
        assertEquals("ZoneId from ZoneId should match expected", zoneIdInput, resultFromZoneId);

        // 2. Convert from a java.util.TimeZone instance
        TimeZone tz = TimeZone.getTimeZone("UTC");
        ZoneId resultFromTimeZone = TimeZoneConversions.toZoneId(tz, mockConverter);
        assertNotNull("Resulting ZoneId from TimeZone should not be null", resultFromTimeZone);
        assertEquals("ZoneId from TimeZone should match expected", ZoneId.of("UTC"), resultFromTimeZone);
    }
}
