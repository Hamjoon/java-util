package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.convert.TimeZoneConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Map;
import java.util.TimeZone;

/**
 * Tests for {@link TimeZoneConversions#toMap(Object, Converter)}.
 */
public class TimeZoneConversions_toMap_3_SBTest {

    @Test
    public void testToMap() {
        // Arrange: a known TimeZone and a dummy Converter (not used by the method)
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        Converter converter = Mockito.mock(Converter.class);

        // Act: invoke the static conversion method
        Map<String, Object> result = TimeZoneConversions.toMap(tz, converter);

        // Assert: result is a non‑null map containing exactly one entry with the correct key/value
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());

        // The key is defined as a constant in TimeZoneConversions
        String expectedKey = TimeZoneConversions.ZONE;
        String expectedValue = tz.getID();

        // Verify the map contains the expected entry
        assertThat("Map should contain the expected zone entry",
                result, Matchers.hasEntry(expectedKey, expectedValue));

        // Additional direct checks
        assertTrue("Map should contain the key " + expectedKey, result.containsKey(expectedKey));
        assertEquals("Value for key " + expectedKey + " should match the TimeZone ID",
                expectedValue, result.get(expectedKey));

        // Verify that the map implementation is a CompactMap (optional, but confirms insertion order behavior)
        assertTrue("Result should be an instance of CompactMap",
                result instanceof CompactMap);
    }
}
