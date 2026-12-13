package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@code putAll(Map<? extends K, ? extends V>)} method of
 * {@link AbstractConcurrentNullSafeMap}. The concrete map is created via an
 * anonymous subclass because {@code AbstractConcurrentNullSafeMap} is abstract.
 */
public class AbstractConcurrentNullSafeMap_putAll_12_STest {

    @Test
    public void testPutAll() {
        // Create a concrete instance of the abstract class, supplying an underlying
        // ConcurrentMap as required by the protected constructor.
        AbstractConcurrentNullSafeMap<String, Integer> map = new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<String, Integer>()) {
            // No additional behaviour required for the test.
        };

        // Populate the map with a couple of entries first.
        map.put("initial", 0);
        map.put(null, -1);               // null key is allowed
        map.put("nullValue", null);      // null value is allowed

        // Build a source map that contains normal entries, a null key and a null value.
        Map<String, Integer> source = new HashMap<>();
        source.put("a", 1);
        source.put(null, 2);             // null key
        source.put("b", null);          // null value
        source.put("c", 3);
        source.put("initial", 99);      // duplicate key – should overwrite the existing entry

        // Execute the method under test.
        map.putAll(source);

        // Verify that all entries from the source map are now present in the target map.
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get(null));
        assertNull(map.get("b"));                     // null value should be stored as null
        assertEquals(Integer.valueOf(3), map.get("c"));
        // The duplicate key should have been overwritten.
        assertEquals(Integer.valueOf(99), map.get("initial"));
        // The original entries that were not overridden must still be present.
        assertEquals(Integer.valueOf(-1), map.get(null)); // still the same null‑key entry
        assertNull(map.get("nullValue"));                 // still the same null‑value entry

        // The map should contain exactly the keys from the source plus the untouched ones.
        // Expected keys: null, "a", "b", "c", "initial", "nullValue"
        assertEquals(6, map.size());
        assertTrue(map.containsKey(null));
        assertTrue(map.containsKey("a"));
        assertTrue(map.containsKey("b"));
        assertTrue(map.containsKey("c"));
        assertTrue(map.containsKey("initial"));
        assertTrue(map.containsKey("nullValue"));
    }
}
