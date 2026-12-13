package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#getOrDefault(Object, Object)}.
 */
public class AbstractConcurrentNullSafeMap_getOrDefault_14_SBTest {

    /**
     * A minimal concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that supplies a backing {@link ConcurrentHashMap} to the abstract class.
     */
    private static final class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        public TestMap() {
            super(new ConcurrentHashMap<>());
        }
    }

    @Test
    public void testGetOrDefault() {
        // Arrange: create a map and populate it with a regular key, a null key and a null value.
        TestMap<String, String> map = new TestMap<>();

        // regular entry
        map.put("key1", "value1");
        // null key entry
        map.put(null, "nullKeyValue");
        // entry with a null value (the map stores a sentinel internally)
        map.put("nullValueKey", null);

        // Act & Assert:

        // 1. Existing non‑null key returns its associated value.
        assertEquals("value1", map.getOrDefault("key1", "default"));

        // 2. Missing key returns the supplied default.
        assertEquals("default", map.getOrDefault("missingKey", "default"));

        // 3. Null key that was put into the map returns its associated value.
        assertEquals("nullKeyValue", map.getOrDefault(null, "default"));

        // 4. Null key that was never put returns the default.
        TestMap<String, String> emptyMap = new TestMap<>();
        assertEquals("defaultForNull", emptyMap.getOrDefault(null, "defaultForNull"));

        // 5. Key associated with a null value returns the default (because the map stores a sentinel for null values).
        assertEquals("defaultForNullValue", map.getOrDefault("nullValueKey", "defaultForNullValue"));
    }
}
