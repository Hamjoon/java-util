package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_put_2_SBDUTest {

    @Test
    public void testPut() {
        // Create an empty TrackingMap
        TrackingMap<String, Integer> map = new TrackingMap<String, Integer>();

        // 1️⃣ First insertion – no previous value should exist
        Integer previous = map.put("alpha", 10);
        assertNull("First put should return null because the key was absent", previous);
        assertEquals("Map should contain the newly inserted value", Integer.valueOf(10), map.get("alpha"));
        assertEquals("Map size should be 1 after first insertion", 1, map.size());

        // 2️⃣ Second insertion with the same key – should return the old value
        previous = map.put("alpha", 20);
        assertEquals("Second put should return the previous value associated with the key", Integer.valueOf(10), previous);
        assertEquals("Map should now contain the updated value", Integer.valueOf(20), map.get("alpha"));
        assertEquals("Map size should remain 1 because the key was replaced", 1, map.size());

        // 3️⃣ Insertion of a new key – again no previous value
        previous = map.put("beta", 30);
        assertNull("Putting a new key should return null", previous);
        assertEquals("Map should contain the new key/value pair", Integer.valueOf(30), map.get("beta"));
        assertEquals("Map size should be 2 after adding a second distinct key", 2, map.size());
    }
}
