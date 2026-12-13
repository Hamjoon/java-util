package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.mockito.Mockito;

/**
 * Tests the {@code size()} method of {@link AbstractConcurrentNullSafeMap}.
 * The test creates a mock of the abstract class that delegates to a real
 * {@link ConcurrentHashMap}.  All other map operations (put, remove, etc.)
 * are exercised through the real implementation provided by the abstract
 * base class, allowing us to verify that {@code size()} correctly reflects
 * the underlying map state, including the null‑safety guarantees.
 */
public class AbstractConcurrentNullSafeMap_size_5_STest {

    @Test
    public void testSize() {
        // Create a real delegate map.
        ConcurrentMap<String, String> delegate = new ConcurrentHashMap<>();

        // Create a mock of the abstract class that calls real methods.
        @SuppressWarnings("unchecked")
        AbstractConcurrentNullSafeMap<String, String> map =
                (AbstractConcurrentNullSafeMap<String, String>) Mockito.mock(
                        AbstractConcurrentNullSafeMap.class,
                        Mockito.CALLS_REAL_METHODS);

        // Stub the abstract getDelegate() method to return our real map.
        Mockito.when(map.getDelegate()).thenReturn(delegate);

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
