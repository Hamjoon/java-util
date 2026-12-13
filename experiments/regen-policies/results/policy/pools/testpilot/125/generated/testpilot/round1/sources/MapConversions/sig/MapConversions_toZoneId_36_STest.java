package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.ZoneId;
import java.time.DateTimeException;
import java.util.TimeZone;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class MapConversions_toZoneId_36_STest {

    @Test
    public void testToZoneId() {
        // a mock Converter – the implementation of toZoneId does not need it for the
        // cases we are exercising, but the method signature requires a non‑null value.
        Converter converter = Mockito.mock(Converter.class);

        // 1. Passing a ZoneId should return the same instance.
        ZoneId utc = ZoneId.of("UTC");
        assertSame("When a ZoneId is supplied it should be returned unchanged",
                utc, MapConversions.toZoneId(utc, converter));

        // 2. A valid zone ID string should be converted to the corresponding ZoneId.
        ZoneId la = MapConversions.toZoneId("America/Los_Angeles", converter);
        assertEquals("String zone ID should be converted correctly",
                ZoneId.of("America/Los_Angeles"), la);

        // 3. A java.util.TimeZone should be converted to the matching ZoneId.
        TimeZone parisTz = TimeZone.getTimeZone("Europe/Paris");
        ZoneId paris = MapConversions.toZoneId(parisTz, converter);
        assertEquals("TimeZone should be converted to the same ZoneId",
                ZoneId.of("Europe/Paris"), paris);

        // 4. Null input should yield null (the method is documented to be null‑safe).
        assertNull("Null input must return null", MapConversions.toZoneId(null, converter));

        // 5. An invalid zone ID string must result in a DateTimeException.
        try {
            MapConversions.toZoneId("Invalid/Zone", converter);
            fail("Expected DateTimeException for an unknown zone ID string");
        } catch (Exception e) {
            assertThat("Exception type for bad zone ID",
                    e, Matchers.instanceOf(DateTimeException.class));
        }
    }
}
