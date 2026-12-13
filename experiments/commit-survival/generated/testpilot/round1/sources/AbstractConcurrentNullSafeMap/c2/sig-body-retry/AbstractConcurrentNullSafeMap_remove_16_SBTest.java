package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Fixed test for {@link AbstractConcurrentNullSafeMap#remove(Object, Object)}.
 * The abstract class requires a backing {@link java.util.concurrent.ConcurrentMap}
 * to be supplied via its constructor, so we provide a {@link ConcurrentHashMap}
 * instance when creating the anonymous concrete subclass.
 */
public class AbstractConcurrentNullSafeMap_remove_16_SBTest {

    @Test
    public void testRemove() {
        // Create a concrete instance of the abstract class using an anonymous subclass,
        // supplying a backing ConcurrentHashMap as required by the constructor.
        AbstractConcurrentNullSafeMap<String, String> map =
                new AbstractConcurrentNullSafeMap<String, String>(new ConcurrentHashMap<>()) {};

        // Populate the map with a variety of entries, including null keys and values.
        map.put("key1", "value1");
        map.put(null, "nullKeyValue");
        map.put("nullValueKey", null);
        map.put(null, null); // this overwrites the previous null‑key entry

        // 1. Removing an existing entry with matching key and value should succeed.
        assertTrue("Existing entry should be removed", map.remove("key1", "value1"));
        assertFalse("Key should no longer be present after removal", map.containsKey("key1"));

        // 2. Trying to remove the same entry again must fail because it is gone.
        assertFalse("Removing a non‑existent entry must return false", map.remove("key1", "value1"));

        // 3. Removing an entry where both key and value are null must succeed (null‑safe handling).
        assertTrue("Null‑key/null‑value entry should be removed", map.remove(null, null));
        assertFalse("Null key should no longer be present after removal", map.containsKey(null));

        // 4. Removing with a null key but a mismatching value must fail.
        assertFalse("Mismatching value for null key must return false", map.remove(null, "nullKeyValue"));

        // 5. Removing an entry with a non‑null key and a null value must succeed.
        assertTrue("Entry with null value should be removed", map.remove("nullValueKey", null));
        assertFalse("Key with null value should no longer be present", map.containsKey("nullValueKey"));
    }
}
