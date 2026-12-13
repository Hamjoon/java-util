package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;

import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@code put(K,V)} method of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_put_10_SBUTest {

    /**
     * Verifies that {@code put} correctly returns the previous value,
     * handles null keys and values, and updates the map state as expected.
     */
    @Test
    public void testPut() {
        // Create a concrete instance of the abstract class using an anonymous subclass.
        // The abstract class requires a backing ConcurrentMap, so we provide one.
        AbstractConcurrentNullSafeMap<String, String> map =
                new AbstractConcurrentNullSafeMap<String, String>(new ConcurrentHashMap<>()) {
                    // No additional behaviour required for this test.
                };

        // 1. Insert a non‑null key/value pair; expect no previous value (null).
        assertNull("First insertion should return null", map.put("key1", "value1"));
        assertEquals("Value should be stored", "value1", map.get("key1"));
        assertEquals("Map size should be 1", 1, map.size());

        // 2. Insert another value for the same key; expect the previous value.
        assertEquals("Second insertion should return previous value", "value1", map.put("key1", "value2"));
        assertEquals("Value should be updated", "value2", map.get("key1"));
        assertEquals("Map size should remain 1", 1, map.size());

        // 3. Insert a null key with a non‑null value; expect no previous value.
        assertNull("Inserting null key first time should return null", map.put(null, "nullKeyValue"));
        assertTrue("Map should contain the null key", map.containsKey(null));
        assertEquals("Null key should map to the provided value", "nullKeyValue", map.get(null));
        assertEquals("Map size should be 2", 2, map.size());

        // 4. Insert a null key with a null value; expect the previous non‑null value.
        assertEquals("Inserting null key with null value should return previous value",
                "nullKeyValue", map.put(null, null));
        assertTrue("Map should still contain the null key", map.containsKey(null));
        assertNull("Null key should now map to null", map.get(null));
        assertEquals("Map size should remain 2", 2, map.size());

        // 5. Insert a non‑null key with a null value; expect no previous value.
        assertNull("Inserting non‑null key with null value should return null", map.put("key2", null));
        assertTrue("Map should contain key2", map.containsKey("key2"));
        assertNull("key2 should map to null", map.get("key2"));
        assertEquals("Map size should be 3", 3, map.size());

        // 6. Verify the overall map content via entry set.
        Map<String, String> expected = new HashMap<>();
        expected.put("key1", "value2");
        expected.put(null, null);
        expected.put("key2", null);
        assertEquals("Final map content should match expected", expected, map);
    }
}
