package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#getOrDefault(Object, Object)}.
 */
public class AbstractConcurrentNullSafeMap_getOrDefault_14_STest {

    @Test
    public void testGetOrDefault() {
        // Create a minimal concrete implementation of the abstract class.
        // The abstract class requires a delegate ConcurrentMap to be supplied via its constructor.
        AbstractConcurrentNullSafeMap<String, Integer> map =
                new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<String, Integer>()) {
                    private final ConcurrentHashMap<String, Integer> delegate = (ConcurrentHashMap<String, Integer>) super.delegate();

                    @Override
                    public Integer get(Object key) {
                        // The abstract class already guards against null keys, so we delegate directly.
                        return delegate.get(key);
                    }

                    @Override
                    public Integer put(String key, Integer value) {
                        return delegate.put(key, value);
                    }

                    @Override
                    public Set<Map.Entry<String, Integer>> entrySet() {
                        return delegate.entrySet();
                    }
                };

        // Populate the map with a known entry.
        map.put("present", 42);

        // 1. When the key exists, getOrDefault must return the associated value, ignoring the default.
        Integer resultExisting = map.getOrDefault("present", 99);
        assertEquals("Existing key should return its value, not the default",
                Integer.valueOf(42), resultExisting);

        // 2. When the key does not exist, getOrDefault must return the supplied default value.
        Integer resultMissing = map.getOrDefault("missing", 99);
        assertEquals("Missing key should return the default value",
                Integer.valueOf(99), resultMissing);

        // 3. The method must correctly handle a null default value.
        Integer resultNullDefault = map.getOrDefault("anotherMissing", null);
        assertNull("Missing key with null default should return null", resultNullDefault);
    }
}
