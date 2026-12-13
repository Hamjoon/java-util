package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;

/**
 * Unit tests for {@link TrackingMap#put(Object, Object)}.
 */
public class TrackingMap_put_2_SBDTest {

    @Test
    public void testPut() {
        // Arrange: create a TrackingMap backed by a plain HashMap
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        // Act & Assert: first insertion should return null (no previous mapping)
        Integer previous = map.put("key1", 10);
        assertNull("First put should return null when the key is new", previous);
        assertEquals("Map should contain the newly added value", Integer.valueOf(10), map.get("key1"));
        assertEquals("Map size should be 1 after first insertion", 1, map.size());

        // Act & Assert: second insertion with the same key should return the old value
        previous = map.put("key1", 20);
        assertEquals("Second put should return the previous value associated with the key", Integer.valueOf(10), previous);
        assertEquals("Map should contain the updated value", Integer.valueOf(20), map.get("key1"));
        assertEquals("Map size should remain 1 after updating an existing key", 1, map.size());

        // Act & Assert: inserting a different key should behave like a normal put
        previous = map.put("key2", 30);
        assertNull("Putting a new key should return null", previous);
        assertEquals("Map should contain the new key/value pair", Integer.valueOf(30), map.get("key2"));
        assertEquals("Map size should be 2 after adding a second distinct key", 2, map.size());
    }
}
