package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Test for {@link AbstractConcurrentNullSafeMap#remove(Object, Object)}.
 * <p>
 * The original test failed because {@code AbstractConcurrentNullSafeMap} does not have a
 * no‑arg constructor – it requires a backing {@link java.util.concurrent.ConcurrentMap}
 * instance.  The fix supplies a {@link ConcurrentHashMap} to the protected constructor
 * via an anonymous subclass.
 */
public class AbstractConcurrentNullSafeMap_remove_16_SBUTest {

    @Test
    public void testRemove() {
        // Create a concrete instance of the abstract class using an anonymous subclass,
        // providing a backing ConcurrentHashMap as required by the constructor.
        AbstractConcurrentNullSafeMap<String, String> map =
                new AbstractConcurrentNullSafeMap<String, String>(new ConcurrentHashMap<>()) {};

        // Populate the map with a normal entry and a null‑key/null‑value entry.
        map.put("key1", "value1");
        map.put(null, null);

        // 1. Successful conditional remove – matching key and value.
        assertTrue("remove should return true when key and value match", map.remove("key1", "value1"));
        assertNull("the entry should be removed after a successful conditional remove", map.get("key1"));

        // 2. Unsuccessful conditional remove – key matches but value does not.
        assertFalse("remove should return false when the value does not match", map.remove(null, "different"));
        // The null‑key entry must still be present.
        assertTrue("null key should still be present after a failed conditional remove", map.containsKey(null));
        assertNull("the value associated with the null key should still be null", map.get(null));

        // 3. Successful conditional remove for a null key/value pair.
        assertTrue("remove should handle null key/value and return true when they match", map.remove(null, null));
        assertFalse("the null key should be gone after a successful conditional remove", map.containsKey(null));
    }
}
