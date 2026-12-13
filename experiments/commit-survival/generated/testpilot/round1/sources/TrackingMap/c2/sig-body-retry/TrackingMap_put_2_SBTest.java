package com.cedarsoftware.util;

import java.util.HashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_put_2_SBTest {

    @Test
    public void testPut() {
        // Create an empty TrackingMap backed by a regular HashMap
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<String, Integer>());

        // First insertion: should return null (no previous value)
        Integer previous = map.put("key1", 10);
        assertNull("First put should return null because there was no previous mapping", previous);
        assertEquals("Map should contain the newly inserted value", Integer.valueOf(10), map.get("key1"));

        // Second insertion with the same key: should return the old value (10)
        previous = map.put("key1", 20);
        assertEquals("Second put should return the previous value associated with the key", Integer.valueOf(10), previous);
        assertEquals("Map should now contain the updated value", Integer.valueOf(20), map.get("key1"));

        // Insert a different key with a null value: should return null (no previous mapping)
        previous = map.put("key2", null);
        assertNull("Putting a null value for a new key should return null", previous);
        assertTrue("Map should contain the new key even if its value is null", map.containsKey("key2"));
        assertNull("The value associated with the new key should be null", map.get("key2"));
    }
}
