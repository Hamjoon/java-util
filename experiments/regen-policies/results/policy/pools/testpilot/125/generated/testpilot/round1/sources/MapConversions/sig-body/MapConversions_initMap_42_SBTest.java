package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_initMap_42_SBTest {

    @Test
    public void testInitMap() throws Exception {
        // Arrange
        Object from = "sampleValue";
        // The Converter interface is part of the same package; we can mock it even if it is not used.
        Converter converter = Mockito.mock(Converter.class);

        // Act
        Map<String, ?> result = MapConversions.initMap(from, converter);

        // Assert that a map is returned
        assertNotNull("Resulting map should not be null", result);
        // The implementation creates a CompactMap with insertion order – it should contain exactly one entry
        assertEquals("Map should contain exactly one entry", 1, result.size());

        // The key used by initMap is a private static constant named V in MapConversions.
        // Retrieve it via reflection to avoid hard‑coding the literal.
        Field vField = MapConversions.class.getDeclaredField("V");
        vField.setAccessible(true);
        String expectedKey = (String) vField.get(null);

        // Verify that the map contains the expected key and that the value is the original object.
        assertTrue("Map should contain the expected key", result.containsKey(expectedKey));
        assertSame("Map value should be the original 'from' object", from, result.get(expectedKey));

        // Additionally, verify that the map implementation is a CompactMap (optional sanity check)
        assertTrue("Map should be an instance of CompactMap", result instanceof CompactMap);
    }
}
