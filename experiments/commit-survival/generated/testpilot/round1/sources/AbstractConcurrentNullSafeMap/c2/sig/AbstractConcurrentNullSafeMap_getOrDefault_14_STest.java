package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#getOrDefault(Object, Object)}.
 */
public class AbstractConcurrentNullSafeMap_getOrDefault_14_STest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that delegates to a {@link ConcurrentHashMap}.
     */
    private static class SimpleMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        private final ConcurrentMap<K, V> delegate = new ConcurrentHashMap<>();

        @Override
        protected ConcurrentMap<K, V> getDelegate() {
            return delegate;
        }
    }

    @Test
    public void testGetOrDefault() {
        SimpleMap<String, Integer> map = new SimpleMap<>();

        // put a known entry
        map.put("present", 10);

        // 1. key present → returns the stored value, ignoring the default
        Integer resultPresent = map.getOrDefault("present", 99);
        assertEquals("When key is present, getOrDefault should return the mapped value", Integer.valueOf(10), resultPresent);

        // 2. key absent → returns the supplied default
        Integer resultAbsent = map.getOrDefault("absent", 99);
        assertEquals("When key is absent, getOrDefault should return the default value", Integer.valueOf(99), resultAbsent);

        // 3. null key → map is null‑safe, should behave as if the key is absent
        Integer resultNullKey = map.getOrDefault(null, 42);
        assertEquals("Null key should be treated as absent and return the default", Integer.valueOf(42), resultNullKey);

        // 4. default value itself is null → should return null when key is missing
        Integer resultNullDefault = map.getOrDefault("missing", null);
        assertNull("When default value is null and key is missing, getOrDefault should return null", resultNullDefault);
    }
}
