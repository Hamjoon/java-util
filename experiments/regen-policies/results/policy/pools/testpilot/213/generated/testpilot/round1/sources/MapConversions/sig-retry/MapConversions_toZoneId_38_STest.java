package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Fixed test for {@link MapConversions#toZoneId(Object, Converter)}.
 *
 * <p>The original test passed a raw {@code String} directly to {@code toZoneId},
 * but the current implementation expects a {@code Map} representation for
 * string based zone identifiers (e.g. {@code {"id":"UTC"}}).  Supplying a raw
 * {@code String} therefore caused a {@code ClassCastException}.  This test
 * now supplies the expected map structure while preserving the original
 * intent of the test cases.</p>
 */
public class MapConversions_toZoneId_38_STest {

    @Test
    public void testToZoneId() {
        // Arrange – a mock Converter (MapConversions does not use it for the tested paths)
        Converter converter = Mockito.mock(Converter.class);

        // -----------------------------------------------------------------
        // 1. Convert a simple String zone ID supplied via a Map
        // -----------------------------------------------------------------
        Map<String, Object> stringMap = new HashMap<>();
        stringMap.put("id", "UTC");               // the key used by MapConversions for a plain ID
        ZoneId fromStringMap = MapConversions.toZoneId(stringMap, converter);
        assertEquals("Map with key \"id\" should be converted to the corresponding ZoneId",
                ZoneId.of("UTC"), fromStringMap);

        // -----------------------------------------------------------------
        // 2. Pass an existing ZoneId – should be returned unchanged (identity)
        // -----------------------------------------------------------------
        ZoneId original = ZoneId.of("America/Los_Angeles");
        ZoneId fromZoneId = MapConversions.toZoneId(original, converter);
        assertSame("When a ZoneId is supplied it should be returned unchanged",
                original, fromZoneId);

        // -----------------------------------------------------------------
        // 3. Convert a java.util.TimeZone – should map to the same ZoneId
        // -----------------------------------------------------------------
        TimeZone tz = TimeZone.getTimeZone("Europe/Paris");
        ZoneId expectedFromTz = tz.toZoneId();
        ZoneId fromTimeZone = MapConversions.toZoneId(tz, converter);
        assertEquals("TimeZone should be converted to its equivalent ZoneId",
                expectedFromTz, fromTimeZone);

        // -----------------------------------------------------------------
        // 4. Invalid type – should throw IllegalArgumentException (or a subclass)
        // -----------------------------------------------------------------
        try {
            MapConversions.toZoneId(12345, converter);
            fail("Expected an IllegalArgumentException for unsupported input type");
        } catch (Exception e) {
            assertThat("Exception type must be IllegalArgumentException (or subclass)",
                    e, instanceOf(IllegalArgumentException.class));
        }
    }
}
