package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import java.util.HashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_put_2_SBDTest {

    @Test
    public void testPut() {
        // Create an empty TrackingMap – the constructor requires a backing map
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        // First insertion – should return null because the key was not present
        Integer previous = map.put("key1", 10);
        assertNull("First put should return null for a new key", previous);
        assertEquals("Map should contain the newly inserted value", Integer.valueOf(10), map.get("key1"));

        // Second insertion with the same key – should return the old value
        previous = map.put("key1", 20);
        assertEquals("Second put should return the previous value associated with the key", Integer.valueOf(10), previous);
        assertEquals("Map should now contain the updated value", Integer.valueOf(20), map.get("key1"));

        // Insert a different key – again should return null
        previous = map.put("key2", 30);
        assertNull("Put with a new key should return null", previous);
        assertEquals("Map should contain the value for the second key", Integer.valueOf(30), map.get("key2"));

        // Verify the map size reflects the two distinct keys
        assertEquals("Map size should be 2 after inserting two distinct keys", 2, map.size());
    }
}
