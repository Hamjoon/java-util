package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;

import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_getOrDefault_14_SBTest {

    @Test
    public void testGetOrDefault() {
        // Create a concrete instance of the abstract class using an anonymous subclass.
        // The abstract class requires a backing ConcurrentMap, so we provide one.
        AbstractConcurrentNullSafeMap<String, String> map = new AbstractConcurrentNullSafeMap<String, String>(new ConcurrentHashMap<String, String>()) {
            // No additional implementation needed; all required behavior is inherited.
        };

        // Normal key/value
        map.put("key1", "value1");
        assertEquals("value1", map.getOrDefault("key1", "default1"));
        assertEquals("default1", map.getOrDefault("missingKey", "default1"));

        // Null key handling
        map.put(null, "nullKeyValue");
        assertEquals("nullKeyValue", map.getOrDefault(null, "defaultNullKey"));
        assertEquals("defaultNullKey", map.getOrDefault("anotherMissing", "defaultNullKey"));

        // Null value handling – the map should store a sentinel and return the actual null,
        // not the supplied default.
        map.put("keyWithNullValue", null);
        assertNull("Expected stored null value to be returned, not the default",
                map.getOrDefault("keyWithNullValue", "defaultForNull"));
        // When the key is absent and the default is null, the result should be null.
        assertNull(map.getOrDefault("absentKey", null));
    }
}
