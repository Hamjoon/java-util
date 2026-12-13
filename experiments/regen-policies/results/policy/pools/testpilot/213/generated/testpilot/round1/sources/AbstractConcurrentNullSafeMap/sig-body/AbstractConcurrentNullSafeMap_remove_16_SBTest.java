package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#remove(Object, Object)}.
 */
public class AbstractConcurrentNullSafeMap_remove_16_SBTest {

    /**
     * Verifies that {@code remove(key, value)} only removes the entry when both the key and
     * the value match, that it returns {@code true} on a successful removal and {@code false}
     * otherwise, and that null keys/values are handled correctly via the null‑safe masking.
     */
    @Test
    public void testRemove() {
        // --------------------------------------------------------------------
        // Create a concrete instance of the abstract class using a simple
        // ConcurrentHashMap as the backing store.
        // --------------------------------------------------------------------
        AbstractConcurrentNullSafeMap<String, String> map = new AbstractConcurrentNullSafeMap<String, String>() {
            {
                // initialise the protected internalMap field (the abstract class
                // creates it via the default constructor, but we make sure it is a
                // ConcurrentHashMap for deterministic behaviour).
                this.internalMap = new ConcurrentHashMap<>();
            }
        };

        // --------------------------------------------------------------------
        // 1. Normal key/value removal
        // --------------------------------------------------------------------
        map.put("key1", "value1");
        assertTrue("remove should succeed when key and value match", map.remove("key1", "value1"));
        assertFalse("key should no longer be present after successful removal", map.containsKey("key1"));
        // trying to remove again must fail
        assertFalse("remove should return false when entry is absent", map.remove("key1", "value1"));

        // --------------------------------------------------------------------
        // 2. Mismatched value – removal must fail and entry stay intact
        // --------------------------------------------------------------------
        map.put("key2", "value2");
        assertFalse("remove must fail when supplied value does not match", map.remove("key2", "different"));
        assertTrue("original entry must remain after failed removal", map.containsKey("key2"));
        assertEquals("original value must be unchanged", "value2", map.get("key2"));

        // --------------------------------------------------------------------
        // 3. Null key and null value handling
        // --------------------------------------------------------------------
        map.put(null, null);
        assertTrue("remove must succeed for a null key/null value pair", map.remove(null, null));
        assertFalse("null key must be absent after successful removal", map.containsKey(null));

        // --------------------------------------------------------------------
        // 4. Null key with non‑null value – removal must fail
        // --------------------------------------------------------------------
        map.put(null, "notNull");
        assertFalse("remove must fail when value does not match for a null key", map.remove(null, null));
        assertTrue("null key must still be present after failed removal", map.containsKey(null));
        assertEquals("value associated with null key must be unchanged", "notNull", map.get(null));
    }
}
