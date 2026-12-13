package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Map;
import java.util.TimeZone;

/**
 * Tests for {@link TimeZoneConversions#toMap(Object, Converter)}.
 */
public class TimeZoneConversions_toMap_3_SBTest {

    @Test
    public void testToMap() throws Exception {
        // Arrange – a known TimeZone and a dummy Converter (the method does not use it)
        TimeZone tz = TimeZone.getTimeZone("America/Los_Angeles");
        Converter converter = Mockito.mock(Converter.class);

        // Act – invoke the method under test
        Map<String, Object> result = TimeZoneConversions.toMap(tz, converter);

        // Assert – result is non‑null and of the expected type
        assertNotNull("Result map must not be null", result);
        assertTrue("Result map should be a CompactLinkedMap",
                result instanceof CompactLinkedMap);

        // Verify the map contains exactly one entry with the expected key/value.
        // The conversion uses the literal key "zone" (see TimeZoneConversions implementation).
        final String expectedKey = "zone";

        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertTrue("Map should contain the expected key", result.containsKey(expectedKey));
        assertEquals("Map value should be the TimeZone ID",
                tz.getID(), result.get(expectedKey));
    }
}
