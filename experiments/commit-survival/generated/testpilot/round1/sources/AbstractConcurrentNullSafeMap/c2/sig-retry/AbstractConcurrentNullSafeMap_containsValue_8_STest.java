package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the {@link AbstractConcurrentNullSafeMap#containsValue(Object)} implementation.
 * <p>
 * The original test used {@code ConcurrentNullSafeHashMap}, which is not present in the
 * current source tree.  To keep the test self‑contained we provide a minimal concrete
 * subclass of {@link AbstractConcurrentNullSafeMap} that delegates to a standard
 * {@link java.util.concurrent.ConcurrentHashMap}.  This subclass supplies the only
 * abstract method required by the base class.
 */
public class AbstractConcurrentNullSafeMap_containsValue_8_STest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that uses a {@link java.util.concurrent.ConcurrentHashMap} as the backing store.
     *
     * @param <K> key type
     * @param <V> value type
     */
    private static class TestConcurrentNullSafeMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        @Override
        protected java.util.concurrent.ConcurrentMap<K, V> newMap() {
            return new java.util.concurrent.ConcurrentHashMap<>();
        }
    }

    @Test
    public void testContainsValue() {
        // Use the concrete test implementation.
        AbstractConcurrentNullSafeMap<String, Integer> map = new TestConcurrentNullSafeMap<>();

        // Populate the map with a few entries.
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Positive cases – the values that were put in the map should be found.
        assertTrue("Map should contain value 1", map.containsValue(1));
        assertTrue("Map should contain value 2", map.containsValue(2));
        assertTrue("Map should contain value 3", map.containsValue(3));

        // Negative case – a value that was never added must not be reported as present.
        assertFalse("Map should not contain value 99", map.containsValue(99));

        // Null‑safety – the map does not allow null values, and containsValue(null) must return false
        // rather than throwing an exception.
        assertFalse("Map should not contain null value", map.containsValue(null));

        // Remove an entry and verify that its value is no longer reported.
        map.remove("two");
        assertFalse("Map should no longer contain value 2 after removal", map.containsValue(2));
    }
}
