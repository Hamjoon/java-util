package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_put_2_SBDUTest {

    @Test
    public void testPut() {
        // Explicitly specify the generic types for the constructor
        TrackingMap<String, Integer> map = new TrackingMap<String, Integer>();

        // First insertion – should return null because the key was not present
        Integer previous = map.put("key1", 10);
        assertNull("First put should return null for a new key", previous);
        assertEquals("Map should contain the newly added value", Integer.valueOf(10), map.get("key1"));
        assertEquals("Map size should be 1 after first insertion", 1, map.size());

        // Second insertion with the same key – should return the previous value
        previous = map.put("key1", 20);
        assertEquals("Second put should return the previous value associated with the key", Integer.valueOf(10), previous);
        assertEquals("Map should now contain the updated value", Integer.valueOf(20), map.get("key1"));
        assertEquals("Map size should remain 1 when updating an existing key", 1, map.size());

        // Insertion of a different key – should again return null
        previous = map.put("key2", 30);
        assertNull("Put with a new key should return null", previous);
        assertEquals("Map should contain the value for the new key", Integer.valueOf(30), map.get("key2"));
        assertEquals("Map size should be 2 after adding a second distinct key", 2, map.size());
    }
}
