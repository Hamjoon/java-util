package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#replace(Object, Object)}.
 */
public class AbstractConcurrentNullSafeMap_replace_18_SBTest {

    @Test
    public void testReplace() {
        // Create a concrete instance of the abstract class using an anonymous subclass.
        // The abstract class requires a ConcurrentMap to be supplied to its constructor.
        AbstractConcurrentNullSafeMap<String, String> map =
                new AbstractConcurrentNullSafeMap<String, String>(new ConcurrentHashMap<>()) {
                    // No additional implementation needed – the abstract class already
                    // provides all required behaviour.
                };

        // 1. Replacing a non‑existent key should return null and leave the map unchanged.
        assertNull("replace on missing key must return null", map.replace("missing", "newValue"));
        assertFalse("map must not contain the missing key after replace", map.containsKey("missing"));

        // 2. Replacing an existing key should return the previous value and store the new one.
        map.put("key", "oldValue");
        String previous = map.replace("key", "newValue");
        assertEquals("replace must return the previous value", "oldValue", previous);
        assertEquals("new value must be stored after replace", "newValue", map.get("key"));

        // 3. Null key handling – the map should treat null keys safely.
        map.put(null, "nullOld");
        String prevNullKey = map.replace(null, "nullNew");
        assertEquals("replace must return the previous value for a null key", "nullOld", prevNullKey);
        assertEquals("new value must be stored for a null key", "nullNew", map.get(null));

        // 4. Null value handling – the map should allow null values via replace.
        map.put("anotherKey", "someValue");
        String prevValue = map.replace("anotherKey", null);
        assertEquals("replace must return the previous non‑null value", "someValue", prevValue);
        assertNull("value must become null after replace with null", map.get("anotherKey"));
    }
}
