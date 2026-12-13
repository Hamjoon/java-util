package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;

public class TrackingMap_put_2_SBTest {

    @Test
    public void testPut() {
        // Arrange: create an empty TrackingMap backed by a regular HashMap
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        // Act & Assert: first insertion should return null (no previous value)
        Integer previous = map.put("key1", 10);
        assertNull("First put should return null", previous);
        assertEquals("Map should contain the new value", Integer.valueOf(10), map.get("key1"));
        assertEquals("Map size should be 1 after first put", 1, map.size());

        // Act & Assert: second insertion with a different key
        previous = map.put("key2", 20);
        assertNull("Second put with a new key should return null", previous);
        assertEquals("Map should contain the second value", Integer.valueOf(20), map.get("key2"));
        assertEquals("Map size should be 2 after second put", 2, map.size());

        // Act & Assert: updating an existing key should return the old value
        previous = map.put("key1", 30);
        assertEquals("Updating an existing key should return the old value", Integer.valueOf(10), previous);
        assertEquals("Map should contain the updated value", Integer.valueOf(30), map.get("key1"));
        assertEquals("Map size should remain 2 after updating an existing key", 2, map.size());
    }
}
