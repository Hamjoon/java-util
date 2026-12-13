package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.TimeZoneConversions;
import com.cedarsoftware.util.convert.MapConversions;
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

        // The key used by the conversion is the private static constant ZONE.
        // Access it via reflection so the test does not depend on the literal value.
        java.lang.reflect.Field zoneField = TimeZoneConversions.class.getDeclaredField("ZONE");
        zoneField.setAccessible(true);
        String zoneKey = (String) zoneField.get(null);

        // Verify the map contains exactly one entry with the correct key/value
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertTrue("Map should contain the ZONE key", result.containsKey(zoneKey));
        assertEquals("Map value should be the TimeZone ID",
                tz.getID(), result.get(zoneKey));
    }
}
