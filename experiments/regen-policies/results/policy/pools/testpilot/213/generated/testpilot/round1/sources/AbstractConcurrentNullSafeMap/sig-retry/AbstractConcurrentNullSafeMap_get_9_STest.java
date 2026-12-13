package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests the {@code get(Object)} method of {@link AbstractConcurrentNullSafeMap}.
 * The test verifies three behaviours:
 * <ul>
 *   <li>Passing {@code null} as a key returns {@code null} (null‑safety).</li>
 *   <li>Retrieving an existing key returns the associated value.</li>
 *   <li>Retrieving a non‑existent key returns {@code null}.</li>
 * </ul>
 */
public class AbstractConcurrentNullSafeMap_get_9_STest {

    /**
     * Concrete implementation of {@link AbstractConcurrentNullSafeMap} used for testing.
     * It simply delegates to a {@link ConcurrentHashMap} supplied to the superclass
     * constructor.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        private final ConcurrentMap<K, V> delegate = new ConcurrentHashMap<>();

        /** Calls the protected constructor of {@link AbstractConcurrentNullSafeMap}. */
        public TestMap() {
            super(new ConcurrentHashMap<>()); // initialise the superclass with an empty map
        }

        /** Exposes the underlying map for any additional checks (not used in this test). */
        public ConcurrentMap<K, V> getDelegate() {
            return delegate;
        }
    }

    @Test
    public void testGet() {
        // Arrange: create a map and populate it with a single entry.
        TestMap<String, Integer> map = new TestMap<>();
        map.put("one", 1);

        // Act & Assert:
        // 1. Null key must be safely handled and return null.
        assertNull("get(null) should return null", map.get(null));

        // 2. Existing key returns the correct value.
        assertEquals("Existing key should return its value", Integer.valueOf(1), map.get("one"));

        // 3. Non‑existent key also returns null.
        assertNull("Non‑existent key should return null", map.get("two"));
    }
}
