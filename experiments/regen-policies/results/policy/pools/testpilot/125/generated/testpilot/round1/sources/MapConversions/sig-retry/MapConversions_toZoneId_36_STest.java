package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.ZoneId;
import java.time.DateTimeException;
import java.util.Collections;
import java.util.Map;
import java.util.TimeZone;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Fixed unit test for {@link MapConversions#toZoneId(java.util.Map, Converter)}.
 *
 * <p>The {@code toZoneId} method expects a {@code Map<String, Object>} where the
 * value to be converted is stored under the key {@code "value"}.  The original
 * test passed raw objects (e.g., {@code ZoneId}, {@code String}) which caused a
 * {@code ClassCastException} because the implementation casts the argument to a
 * {@code Map}.  This version wraps each test input in the required map structure,
 * preserving the original intent of the test while matching the method’s contract.
 */
public class MapConversions_toZoneId_36_STest {

    @Test
    public void testToZoneId() {
        // a mock Converter – the implementation of toZoneId does not need it for the
        // cases we are exercising, but the method signature requires a non‑null value.
        Converter converter = Mockito.mock(Converter.class);

        // 1. Passing a ZoneId should return the same instance.
        ZoneId utc = ZoneId.of("UTC");
        Map<String, Object> utcMap = Collections.singletonMap("value", utc);
        assertSame("When a ZoneId is supplied it should be returned unchanged",
                utc, MapConversions.toZoneId(utcMap, converter));

        // 2. A valid zone ID string should be converted to the corresponding ZoneId.
        Map<String, Object> laMap = Collections.singletonMap("value", "America/Los_Angeles");
        ZoneId la = MapConversions.toZoneId(laMap, converter);
        assertEquals("String zone ID should be converted correctly",
                ZoneId.of("America/Los_Angeles"), la);

        // 3. A java.util.TimeZone should be converted to the matching ZoneId.
        TimeZone parisTz = TimeZone.getTimeZone("Europe/Paris");
        Map<String, Object> parisMap = Collections.singletonMap("value", parisTz);
        ZoneId paris = MapConversions.toZoneId(parisMap, converter);
        assertEquals("TimeZone should be converted to the same ZoneId",
                ZoneId.of("Europe/Paris"), paris);

        // 4. Null input should yield null (the method is documented to be null‑safe).
        assertNull("Null input must return null", MapConversions.toZoneId(null, converter));

        // 5. An invalid zone ID string must result in a DateTimeException.
        Map<String, Object> badMap = Collections.singletonMap("value", "Invalid/Zone");
        try {
            MapConversions.toZoneId(badMap, converter);
            fail("Expected DateTimeException for an unknown zone ID string");
        } catch (Exception e) {
            assertThat("Exception type for bad zone ID",
                    e, Matchers.instanceOf(DateTimeException.class));
        }
    }
}
