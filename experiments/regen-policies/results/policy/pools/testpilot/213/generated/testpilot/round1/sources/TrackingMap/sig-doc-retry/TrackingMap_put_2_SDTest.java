package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import java.util.HashMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code put(K,V)} method of {@link TrackingMap}.
 */
public class TrackingMap_put_2_SDTest {

    @Test
    public void testPut() {
        // Create a fresh TrackingMap instance backed by a regular HashMap
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        // 1. Inserting a new key should return null and store the value
        Integer previous = map.put("alpha", 1);
        assertNull("First insertion of a key must return null", previous);
        assertEquals("Map must contain the newly inserted value", Integer.valueOf(1), map.get("alpha"));
        assertEquals("Map size must be 1 after first insertion", 1, map.size());

        // 2. Updating an existing key must return the old value and replace it
        previous = map.put("alpha", 42);
        assertEquals("Updating an existing key must return the previous value", Integer.valueOf(1), previous);
        assertEquals("Map must contain the updated value", Integer.valueOf(42), map.get("alpha"));
        assertEquals("Map size must remain unchanged after updating an existing key", 1, map.size());

        // 3. Adding a second distinct key behaves like a normal map
        previous = map.put("beta", 7);
        assertNull("Inserting a new distinct key must return null", previous);
        assertThat("Map must now contain both keys", map.keySet(), Matchers.containsInAnyOrder("alpha", "beta"));
        assertEquals("Map size must be 2 after adding a second key", 2, map.size());

        // 4. Verify that the map still reports the correct values for all keys
        assertEquals("Value for 'alpha' must be the last one set", Integer.valueOf(42), map.get("alpha"));
        assertEquals("Value for 'beta' must be as inserted", Integer.valueOf(7), map.get("beta"));
    }
}
