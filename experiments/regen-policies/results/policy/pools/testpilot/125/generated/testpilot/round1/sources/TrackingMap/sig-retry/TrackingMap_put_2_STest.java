package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import java.util.HashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_put_2_STest {

    @Test
    public void testPut() {
        // Create an empty TrackingMap using a backing HashMap (TrackingMap has no no‑arg constructor)
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        // Verify initial state
        assertEquals(0, map.size());

        // First insertion – should return null (no previous value)
        Integer previous = map.put("key1", 10);
        assertNull("First put should return null", previous);
        assertEquals("Map should contain the new value", Integer.valueOf(10), map.get("key1"));
        assertEquals("Size should be 1 after first insertion", 1, map.size());

        // Second insertion with the same key – should return the old value
        previous = map.put("key1", 20);
        assertEquals("Second put should return the previous value", Integer.valueOf(10), previous);
        assertEquals("Value should be updated to the new one", Integer.valueOf(20), map.get("key1"));
        assertEquals("Size should remain 1 when updating an existing key", 1, map.size());

        // Insert a new key with a null value – should behave like a normal map
        previous = map.put("key2", null);
        assertNull("Putting a new key with null value should return null", previous);
        assertTrue("Map should contain the new key", map.containsKey("key2"));
        assertNull("The value associated with the new key should be null", map.get("key2"));
        assertEquals("Size should be 2 after adding a second key", 2, map.size());
    }
}
