package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_put_2_SBUTest {

    @Test
    public void testPut() {
        // Create an empty TrackingMap
        TrackingMap<String, Integer> map = new TrackingMap<String, Integer>();

        // 1. Inserting a new key should return null and increase the size
        Integer previous = map.put("alpha", 1);
        assertNull("First insertion should return null", previous);
        assertEquals("Map should contain the new entry", Integer.valueOf(1), map.get("alpha"));
        assertEquals("Size should be 1 after first insertion", 1, map.size());

        // 2. Updating an existing key should return the old value and keep size unchanged
        previous = map.put("alpha", 42);
        assertEquals("Updating existing key should return previous value", Integer.valueOf(1), previous);
        assertEquals("Value should be updated to the new one", Integer.valueOf(42), map.get("alpha"));
        assertEquals("Size should remain 1 after update", 1, map.size());

        // 3. Adding a second distinct key
        previous = map.put("beta", 2);
        assertNull("Inserting a new distinct key should return null", previous);
        assertEquals("Second key should be stored correctly", Integer.valueOf(2), map.get("beta"));
        assertEquals("Size should be 2 after adding second key", 2, map.size());

        // 4. Null key handling (if supported) – ensure it behaves like a normal map
        // Some map implementations reject null keys; we guard the test with a try/catch.
        try {
            previous = map.put(null, 99);
            // If no exception, the map should store the null key
            assertNull("First insertion of null key should return null", previous);
            assertEquals("Null key should map to the inserted value", Integer.valueOf(99), map.get(null));
            assertEquals("Size should increase after inserting null key", 3, map.size());
        } catch (NullPointerException | IllegalArgumentException e) {
            // If the implementation disallows null keys, verify that the map size is unchanged
            assertEquals("Size should remain unchanged when null key is rejected", 2, map.size());
        }

        // 5. Null value handling – map should accept null values and return previous value (if any)
        previous = map.put("gamma", null);
        assertNull("First insertion of null value should return null", previous);
        assertTrue("Map should contain the key with a null value", map.containsKey("gamma"));
        assertNull("Value associated with key should be null", map.get("gamma"));
        assertEquals("Size should increase after inserting null value", map.containsKey(null) ? 4 : 3, map.size());
    }
}
