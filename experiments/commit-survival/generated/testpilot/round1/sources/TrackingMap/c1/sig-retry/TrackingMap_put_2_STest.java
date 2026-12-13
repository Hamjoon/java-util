package com.cedarsoftware.util;

import java.util.HashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_put_2_STest {

    @Test
    public void testPut() {
        // Create an empty TrackingMap using a backing HashMap (the only public constructor requires a Map)
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        // 1. Inserting a new key should return null and increase the size
        assertEquals("Map should start empty", 0, map.size());
        Integer previous = map.put("alpha", 10);
        assertNull("First insertion of a key must return null", previous);
        assertEquals("Size must be 1 after first insertion", 1, map.size());
        assertEquals("Value associated with 'alpha' must be 10", Integer.valueOf(10), map.get("alpha"));

        // 2. Updating an existing key should return the old value and keep the size unchanged
        previous = map.put("alpha", 20);
        assertEquals("Updating an existing key must return the previous value", Integer.valueOf(10), previous);
        assertEquals("Size must stay 1 after updating an existing key", 1, map.size());
        assertEquals("Value associated with 'alpha' must be updated to 20", Integer.valueOf(20), map.get("alpha"));

        // 3. Adding a second distinct key behaves like a normal map
        previous = map.put("beta", 30);
        assertNull("Inserting a new distinct key must return null", previous);
        assertEquals("Size must be 2 after adding a second key", 2, map.size());
        assertEquals("Value associated with 'beta' must be 30", Integer.valueOf(30), map.get("beta"));
    }
}
