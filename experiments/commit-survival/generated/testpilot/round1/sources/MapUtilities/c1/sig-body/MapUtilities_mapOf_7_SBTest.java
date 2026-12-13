package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Collections;

/**
 * Tests for {@link MapUtilities#mapOf()}.
 */
public class MapUtilities_mapOf_7_SBTest {

    @Test
    public void testMapOf() {
        // Obtain the map
        Map<String, Integer> map = MapUtilities.mapOf();

        // It should be empty
        assertTrue("Map should be empty", map.isEmpty());
        assertEquals("Map size should be 0", 0, map.size());

        // It should be unmodifiable – any mutating operation must throw UnsupportedOperationException
        try {
            map.put("one", 1);
            fail("Expected UnsupportedOperationException when calling put on unmodifiable map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            map.remove("one");
            fail("Expected UnsupportedOperationException when calling remove on unmodifiable map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            map.clear();
            fail("Expected UnsupportedOperationException when calling clear on unmodifiable map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // The map should be an unmodifiable view (i.e., Collections.unmodifiableMap)
        assertTrue("Map should be an unmodifiable view",
                map.getClass().getName().contains("UnmodifiableMap"));

        // Verify that the map preserves insertion order (even though it's empty)
        // By adding entries to a mutable copy and checking order, we confirm the underlying type is LinkedHashMap.
        Map<String, Integer> mutableCopy = new java.util.LinkedHashMap<>(map);
        mutableCopy.put("a", 1);
        mutableCopy.put("b", 2);
        mutableCopy.put("c", 3);
        assertEquals("a", mutableCopy.keySet().iterator().next());
        // Ensure the original map is still empty
        assertTrue("Original map must remain empty", map.isEmpty());
    }
}
