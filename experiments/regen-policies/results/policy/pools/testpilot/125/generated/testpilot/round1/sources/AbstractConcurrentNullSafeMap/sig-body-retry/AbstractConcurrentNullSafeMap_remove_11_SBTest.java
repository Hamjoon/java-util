package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Fixed test for {@link AbstractConcurrentNullSafeMap#remove(Object)}.
 * The abstract class requires a backing {@link ConcurrentMap} to be supplied via its constructor,
 * so we provide a {@link ConcurrentHashMap} instance.
 */
public class AbstractConcurrentNullSafeMap_remove_11_SBTest {

    @Test
    public void testRemove() {
        // Create a concrete instance of the abstract class using an anonymous subclass,
        // supplying a backing ConcurrentMap as required by the constructor.
        ConcurrentMap<Object, Object> backingMap = new ConcurrentHashMap<>();
        AbstractConcurrentNullSafeMap<String, String> map = new AbstractConcurrentNullSafeMap<String, String>(backingMap) {};

        // Populate the map with a normal entry, a null‑key entry and a null‑value entry.
        map.put("key1", "value1");
        map.put(null, "nullKeyValue");
        map.put("key2", null);

        // 1. Remove an existing non‑null key and verify the returned value and that the key is gone.
        String removed1 = map.remove("key1");
        assertEquals("value1", removed1);
        assertFalse(map.containsKey("key1"));

        // 2. Remove the null key and verify the returned value and that the null key is gone.
        String removedNullKey = map.remove(null);
        assertEquals("nullKeyValue", removedNullKey);
        assertFalse(map.containsKey(null));

        // 3. Remove a key whose associated value is null and verify that null is returned.
        String removedNullValue = map.remove("key2");
        assertNull(removedNullValue);
        assertFalse(map.containsKey("key2"));

        // 4. Attempt to remove a key that is not present; should return null.
        assertNull(map.remove("nonexistent"));
    }
}
