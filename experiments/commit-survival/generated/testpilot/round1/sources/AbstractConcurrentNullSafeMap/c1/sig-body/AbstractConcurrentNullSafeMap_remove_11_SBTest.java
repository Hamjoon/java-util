package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@code remove(Object)} implementation of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_remove_11_SBTest {

    @Test
    public void testRemove() {
        // Create a concrete instance of the abstract class using an underlying ConcurrentHashMap.
        AbstractConcurrentNullSafeMap<String, String> map = new AbstractConcurrentNullSafeMap<String, String>(new ConcurrentHashMap<>()) {
            // No additional behaviour required for the test.
        };

        // Populate the map with normal, null‑key and null‑value entries.
        map.put("a", "valueA");
        map.put(null, "nullKeyValue");
        map.put("b", null);

        // 1. Remove a normal key – should return the associated value and the key disappears.
        assertEquals("valueA", map.remove("a"));
        assertFalse("Key 'a' should have been removed", map.containsKey("a"));

        // 2. Remove a null key – should return the associated value and the null key disappears.
        assertEquals("nullKeyValue", map.remove(null));
        assertFalse("Null key should have been removed", map.containsKey(null));

        // 3. Remove a key whose value is null – should return null but still remove the entry.
        assertNull("Removing key with null value should return null", map.remove("b"));
        assertFalse("Key 'b' should have been removed", map.containsKey("b"));

        // 4. Removing a non‑existent key should also return null.
        assertNull("Removing a non‑existent key should return null", map.remove("nonexistent"));
    }
}
