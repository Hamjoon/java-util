package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests the {@code size()} method of {@link AbstractConcurrentNullSafeMap}.
 * The test creates a concrete subclass of the abstract class that delegates
 * to a real {@link ConcurrentHashMap}. All other map operations (put,
 * remove, etc.) are exercised through the real implementation provided by
 * the abstract base class, allowing us to verify that {@code size()} correctly
 * reflects the underlying map state, including the null‑safety guarantees.
 */
public class AbstractConcurrentNullSafeMap_size_5_STest {

    /**
     * Concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that simply forwards all operations to an internal {@link ConcurrentHashMap}.
     */
    private static class ConcreteConcurrentNullSafeMap<K, V>
            extends AbstractConcurrentNullSafeMap<K, V>
    {
        private final ConcurrentMap<K, V> delegate = new ConcurrentHashMap<>();

        @Override
        protected ConcurrentMap<K, V> getDelegate()
        {
            return delegate;
        }
    }

    @Test
    public void testSize()
    {
        // Create a concrete map that uses a real delegate.
        AbstractConcurrentNullSafeMap<String, String> map = new ConcreteConcurrentNullSafeMap<>();

        // Initially the map should be empty.
        assertEquals("Empty map should have size 0", 0, map.size());

        // Add two entries.
        map.put("key1", "value1");
        map.put("key2", "value2");
        assertEquals("Map should contain two entries", 2, map.size());

        // Adding a null key or null value must be ignored (null‑safe behavior).
        map.put(null, "nullKey");
        map.put("nullValue", null);
        assertEquals("Null insertions must not affect size", 2, map.size());

        // Remove one entry and verify size decrements.
        map.remove("key1");
        assertEquals("After removal size should be 1", 1, map.size());

        // Clear the map and verify size is zero again.
        map.clear();
        assertEquals("After clear size should be 0", 0, map.size());
    }
}
