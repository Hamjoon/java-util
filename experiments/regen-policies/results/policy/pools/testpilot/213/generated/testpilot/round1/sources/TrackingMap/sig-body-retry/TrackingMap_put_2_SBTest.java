package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import java.util.HashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_put_2_SBTest {

    @Test
    public void testPut() {
        // Arrange: create a fresh TrackingMap backed by a regular HashMap
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        // Act & Assert: first insertion should return null (no previous value)
        Integer previous = map.put("key1", 10);
        assertNull("First put should return null because the key was absent", previous);
        assertEquals("Map should contain the newly inserted value", Integer.valueOf(10), map.get("key1"));

        // Act & Assert: second insertion with the same key should return the old value
        previous = map.put("key1", 20);
        assertEquals("Second put should return the previous value associated with the key", Integer.valueOf(10), previous);
        assertEquals("Map should now contain the updated value", Integer.valueOf(20), map.get("key1"));

        // Act & Assert: inserting a different key works independently
        previous = map.put("key2", 30);
        assertNull("Putting a new key should return null", previous);
        assertEquals("Map should contain the second key's value", Integer.valueOf(30), map.get("key2"));

        // Verify the map size reflects the number of distinct keys
        assertEquals("Map size should be 2 after inserting two distinct keys", 2, map.size());
    }
}
