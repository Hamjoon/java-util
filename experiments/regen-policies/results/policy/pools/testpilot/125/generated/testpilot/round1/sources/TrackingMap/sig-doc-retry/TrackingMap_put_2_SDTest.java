package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import java.util.HashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_put_2_SDTest {

    @Test
    public void testPut() {
        // Create an empty TrackingMap using a backing HashMap
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        // Putting a new key should return null (no previous mapping)
        Integer previous = map.put("alpha", 10);
        assertNull("First insertion should return null", previous);
        assertEquals("Map should contain the newly inserted value", Integer.valueOf(10), map.get("alpha"));
        assertEquals("Map size should be 1 after first insertion", 1, map.size());

        // Putting the same key again should return the old value
        previous = map.put("alpha", 20);
        assertEquals("Second insertion should return the previous value", Integer.valueOf(10), previous);
        assertEquals("Map should contain the updated value", Integer.valueOf(20), map.get("alpha"));
        assertEquals("Map size should remain 1 after updating an existing key", 1, map.size());

        // Adding a second distinct key
        previous = map.put("beta", 30);
        assertNull("Inserting a new distinct key should return null", previous);
        assertEquals("Map should contain the second key's value", Integer.valueOf(30), map.get("beta"));
        assertEquals("Map size should be 2 after adding a second key", 2, map.size());
    }
}
