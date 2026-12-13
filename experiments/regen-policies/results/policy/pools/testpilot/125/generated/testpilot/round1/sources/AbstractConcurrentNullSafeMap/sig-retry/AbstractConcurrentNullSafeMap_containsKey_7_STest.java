package com.cedarsoftware.util;

import org.junit.Test;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ConcurrentHashMap;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_containsKey_7_STest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that delegates all operations to a regular {@link ConcurrentHashMap}.
     * This avoids the missing {@code NullSafeConcurrentHashMap} class while
     * preserving the null‑safe behaviour defined in the abstract base class.
     */
    private static class SimpleNullSafeMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        private final ConcurrentMap<K, V> delegate = new ConcurrentHashMap<>();

        @Override
        protected ConcurrentMap<K, V> getDelegate() {
            return delegate;
        }
    }

    @Test
    public void testContainsKey() {
        // Create a concrete instance of the abstract class.
        AbstractConcurrentNullSafeMap<String, Integer> map = new SimpleNullSafeMap<>();

        // Initially the map is empty – containsKey must return false for any key.
        assertFalse("Empty map should not contain any key", map.containsKey("any"));
        assertFalse("Empty map should not contain null key", map.containsKey(null));

        // Add a key/value pair and verify containsKey reports true for the present key.
        map.put("alpha", 42);
        assertTrue("Map should contain the key that was added", map.containsKey("alpha"));

        // Verify that a different key is still reported as absent.
        assertFalse("Map should not contain a key that was never added", map.containsKey("beta"));

        // Remove the key and ensure containsKey reflects the removal.
        map.remove("alpha");
        assertFalse("Map should no longer contain a key after removal", map.containsKey("alpha"));

        // Null keys are not allowed – the method must safely return false rather than throwing.
        try {
            boolean result = map.containsKey(null);
            assertFalse("containsKey(null) must return false", result);
        } catch (Exception e) {
            fail("containsKey(null) should not throw an exception, but threw: " + e);
        }
    }
}
