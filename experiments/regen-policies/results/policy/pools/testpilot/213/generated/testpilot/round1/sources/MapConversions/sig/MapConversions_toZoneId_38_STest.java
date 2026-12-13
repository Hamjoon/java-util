package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.util.TimeZone;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.MatcherAssert.assertThat;

public class MapConversions_toZoneId_38_STest {

    @Test
    public void testToZoneId() {
        // Arrange – a mock Converter (MapConversions does not use it for the tested paths)
        Converter converter = Mockito.mock(Converter.class);

        // 1. Convert a simple String zone ID
        ZoneId fromString = MapConversions.toZoneId("UTC", converter);
        assertEquals(ZoneId.of("UTC"), fromString);

        // 2. Pass an existing ZoneId – should be returned unchanged (identity)
        ZoneId original = ZoneId.of("America/Los_Angeles");
        ZoneId fromZoneId = MapConversions.toZoneId(original, converter);
        assertSame("When a ZoneId is supplied it should be returned unchanged", original, fromZoneId);

        // 3. Convert a java.util.TimeZone – should map to the same ZoneId
        TimeZone tz = TimeZone.getTimeZone("Europe/Paris");
        ZoneId expectedFromTz = tz.toZoneId();
        ZoneId fromTimeZone = MapConversions.toZoneId(tz, converter);
        assertEquals("TimeZone should be converted to its equivalent ZoneId", expectedFromTz, fromTimeZone);

        // 4. Invalid type – should throw IllegalArgumentException (or a subclass)
        try {
            MapConversions.toZoneId(12345, converter);
            fail("Expected an IllegalArgumentException for unsupported input type");
        } catch (Exception e) {
            assertThat(e, instanceOf(IllegalArgumentException.class));
        }
    }
}
