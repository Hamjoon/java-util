package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;

import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_getOrDefault_14_SBTest {

    @Test
    public void testGetOrDefault() {
        // Create a concrete instance of the abstract map via an anonymous subclass,
        // supplying a backing ConcurrentMap as required by the constructor.
        AbstractConcurrentNullSafeMap<String, String> map =
                new AbstractConcurrentNullSafeMap<String, String>(new ConcurrentHashMap<>()) {};

        // 1. Normal key/value – should return the stored value
        map.put("key1", "value1");
        assertEquals("value1", map.getOrDefault("key1", "default"));

        // 2. Missing key – should return the supplied default
        assertEquals("default", map.getOrDefault("missing", "default"));

        // 3. Null key – the map is null‑safe, so a null key is allowed
        map.put(null, "nullKeyValue");
        assertEquals("nullKeyValue", map.getOrDefault(null, "default"));

        // 4. Null value – the map stores a sentinel for null values, so getOrDefault
        //    should return the actual null (not the default) when the key exists
        map.put("nullVal", null);
        assertNull(map.getOrDefault("nullVal", "default"));

        // 5. Verify default is still used for a different missing key
        assertEquals("default", map.getOrDefault("anotherMissing", "default"));
    }
}
