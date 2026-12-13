package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests the {@code put(K,V)} implementation of {@link AbstractConcurrentNullSafeMap}.
 * The test verifies that null keys and null values are handled correctly and that
 * the previous value is returned as specified by the {@code Map} contract.
 */
public class AbstractConcurrentNullSafeMap_put_10_SBTest {

    @Test
    public void testPut() {
        // Create a concrete instance of the abstract class using an anonymous subclass,
        // providing a backing ConcurrentMap to the required constructor.
        AbstractConcurrentNullSafeMap<String, String> map = new AbstractConcurrentNullSafeMap<String, String>(new ConcurrentHashMap<>()) {
            // No additional implementation needed.
        };

        // 1. Put a null key with a non‑null value.
        assertNull("First insertion of null key should return null", map.put(null, "value1"));
        assertEquals("Value associated with null key should be retrievable", "value1", map.get(null));

        // 2. Put a non‑null key with a null value.
        assertNull("First insertion of key 'k1' with null value should return null", map.put("k1", null));
        // The map must still contain the key even though the value is null.
        assertTrue("Map should contain key 'k1' after inserting null value", map.containsKey("k1"));
        assertNull("Value for key 'k1' should be null", map.get("k1"));

        // 3. Replace the null value with a real value.
        assertNull("Replacing null value for 'k1' should return previous null", map.put("k1", "value2"));
        assertEquals("New value for 'k1' should be stored", "value2", map.get("k1"));

        // 4. Replace the value for the null key and verify the previous value is returned.
        assertEquals("Replacing value for null key should return previous value",
                     "value1", map.put(null, "value3"));
        assertEquals("New value for null key should be stored", "value3", map.get(null));

        // 5. Verify that the map size reflects all distinct keys (null and 'k1').
        assertEquals("Map should contain exactly two distinct keys", 2, map.size());
    }
}
