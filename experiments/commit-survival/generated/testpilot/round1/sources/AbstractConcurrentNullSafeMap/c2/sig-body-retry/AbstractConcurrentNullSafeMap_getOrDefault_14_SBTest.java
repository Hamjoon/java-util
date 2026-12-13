package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Fixed test for {@link AbstractConcurrentNullSafeMap#getOrDefault(Object, Object)}.
 * The abstract class requires a backing {@link java.util.concurrent.ConcurrentMap}
 * to be supplied via its constructor, so we provide a {@link ConcurrentHashMap}
 * instance when creating the anonymous concrete subclass.
 */
public class AbstractConcurrentNullSafeMap_getOrDefault_14_SBTest {

    @Test
    public void testGetOrDefault() {
        // Create a concrete instance of the abstract class using an anonymous subclass,
        // supplying a backing ConcurrentHashMap as required by the constructor.
        AbstractConcurrentNullSafeMap<String, String> map =
                new AbstractConcurrentNullSafeMap<String, String>(new ConcurrentHashMap<>()) {};

        // 1. When the key is present, getOrDefault should return the associated value.
        map.put("presentKey", "presentValue");
        assertEquals("presentValue", map.getOrDefault("presentKey", "defaultValue"));

        // 2. When the key is absent, getOrDefault should return the supplied default value.
        assertEquals("defaultValue", map.getOrDefault("absentKey", "defaultValue"));

        // 3. The map is null‑safe: a null key can be stored and retrieved correctly.
        map.put(null, "nullKeyValue");
        assertEquals("nullKeyValue", map.getOrDefault(null, "defaultValue"));

        // 4. When a null key is not present, the default value is returned.
        map.remove(null);
        assertEquals("defaultValue", map.getOrDefault(null, "defaultValue"));
    }
}
