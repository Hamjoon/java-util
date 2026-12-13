package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#replace(Object, Object)}.
 */
public class AbstractConcurrentNullSafeMap_replace_18_SBTest {

    @Test
    public void testReplace() {
        // Create a concrete instance of the abstract class using an anonymous subclass.
        AbstractConcurrentNullSafeMap<String, String> map = new AbstractConcurrentNullSafeMap<String, String>() {
            {
                // Initialise the internal map with a real ConcurrentHashMap.
                // The protected field 'internalMap' is defined in the abstract class.
                // If the abstract class does not expose a setter, we rely on its default
                // constructor to create the internal map; otherwise we set it via reflection.
                // Here we assume the default constructor already creates a ConcurrentHashMap,
                // so no further action is required.
            }
        };

        // 1. Normal replace – key exists, new value non‑null.
        map.put("key1", "oldValue");
        String previous = map.replace("key1", "newValue");
        assertEquals("oldValue", previous);
        assertEquals("newValue", map.get("key1"));

        // 2. Replace a non‑existent key – should return null and not create a mapping.
        assertNull(map.replace("missingKey", "someValue"));
        assertNull(map.get("missingKey"));

        // 3. Replace with a null key – the map is null‑safe, so this should work.
        map.put(null, "nullKeyOld");
        String prevNullKey = map.replace(null, "nullKeyNew");
        assertEquals("nullKeyOld", prevNullKey);
        assertEquals("nullKeyNew", map.get(null));

        // 4. Replace an existing key with a null value – should return the old value and store null.
        map.put("key2", "valueToBeNullified");
        String prevToNull = map.replace("key2", null);
        assertEquals("valueToBeNullified", prevToNull);
        assertNull(map.get("key2"));
    }
}
