package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests for {@link CompactMap#putAll(Map)}.
 */
public class CompactMap_putAll_9_SDTest {

    @Test
    public void testPutAll() {
        // Create a CompactMap with a very small compact size so that adding several entries forces a transition.
        CompactMap<String, Integer> cm = new CompactMap<String, Integer>(2);

        // Add a single entry first – still within the compact threshold.
        cm.put("a", 1);
        assertEquals(1, cm.size());
        assertEquals(Integer.valueOf(1), cm.get("a"));

        // Prepare a source map with more entries than the compact threshold.
        Map<String, Integer> src = new HashMap<>();
        src.put("b", 2);
        src.put("c", 3);
        src.put("d", 4); // total entries after putAll will be 4 (> compactSize)

        // Perform the putAll operation.
        cm.putAll(src);

        // Verify that all entries are present and the size is correct.
        assertEquals(4, cm.size());
        assertEquals(Integer.valueOf(1), cm.get("a"));
        assertEquals(Integer.valueOf(2), cm.get("b"));
        assertEquals(Integer.valueOf(3), cm.get("c"));
        assertEquals(Integer.valueOf(4), cm.get("d"));

        // Attempt to verify that the internal storage has transitioned to a regular Map.
        // CompactMap uses a private field named "map" for its fallback storage; we check it via reflection.
        try {
            Field internalMapField = CompactMap.class.getDeclaredField("map");
            internalMapField.setAccessible(true);
            Object internalMap = internalMapField.get(cm);
            assertNotNull("Internal map should not be null after transition", internalMap);
            assertTrue("Internal storage should be a Map after transition", internalMap instanceof Map);
        } catch (NoSuchFieldException ignored) {
            // If the implementation does not expose a field named "map", fall back to a behavioural check:
            // Adding another entry should succeed and be retrievable.
            cm.put("e", 5);
            assertEquals(Integer.valueOf(5), cm.get("e"));
            assertEquals(5, cm.size());
        } catch (IllegalAccessException e) {
            fail("Unable to access internal map field: " + e);
        }

        // Verify that passing a null argument throws NullPointerException as documented.
        try {
            cm.putAll(null);
            fail("Expected NullPointerException when putAll is called with null");
        } catch (NullPointerException expected) {
            // Expected exception.
        }
    }
}
