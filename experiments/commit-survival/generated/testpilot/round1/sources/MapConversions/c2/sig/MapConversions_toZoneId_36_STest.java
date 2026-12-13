package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.DateTimeException;
import java.util.TimeZone;

/**
 * Tests for {@link MapConversions#toZoneId(Object, Converter)}.
 */
public class MapConversions_toZoneId_36_STest {

    @Test
    public void testToZoneId() {
        // Arrange – a mock Converter (the implementation under test does not use it for the cases below)
        Converter converter = Mockito.mock(Converter.class);

        // 1. Convert a valid zone ID string
        String zoneString = "America/New_York";
        ZoneId fromString = MapConversions.toZoneId(zoneString, converter);
        assertEquals("String should be converted to the same ZoneId", ZoneId.of(zoneString), fromString);

        // 2. Convert a java.util.TimeZone instance
        TimeZone timeZone = TimeZone.getTimeZone("Europe/Paris");
        ZoneId fromTimeZone = MapConversions.toZoneId(timeZone, converter);
        assertEquals("TimeZone should be converted to a ZoneId with the same ID",
                ZoneId.of(timeZone.getID()), fromTimeZone);

        // 3. Pass an already‑converted ZoneId (should be returned unchanged)
        ZoneId original = ZoneId.of("Asia/Tokyo");
        ZoneId fromZoneId = MapConversions.toZoneId(original, converter);
        assertSame("If the object is already a ZoneId it should be returned as‑is", original, fromZoneId);

        // 4. Null input should yield null (the method is documented to behave this way)
        ZoneId fromNull = MapConversions.toZoneId(null, converter);
        assertNull("Null input should result in null output", fromNull);

        // 5. Invalid zone ID string should cause a DateTimeException (or a subclass)
        try {
            MapConversions.toZoneId("Invalid/Zone", converter);
            fail("Expected a DateTimeException for an invalid zone ID string");
        } catch (Exception e) {
            // The exact exception type may vary (DateTimeException, IllegalArgumentException, etc.)
            assertThat("Exception should be a DateTimeException or its subclass",
                    e, Matchers.instanceOf(DateTimeException.class));
        }
    }
}
