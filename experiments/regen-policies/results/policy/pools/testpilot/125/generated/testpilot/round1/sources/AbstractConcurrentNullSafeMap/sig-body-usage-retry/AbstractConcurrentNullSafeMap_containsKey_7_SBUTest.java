package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#containsKey(Object)}.
 */
public class AbstractConcurrentNullSafeMap_containsKey_7_SBUTest {

    /**
     * Simple concrete implementation of the abstract class that uses a
     * {@link ConcurrentHashMap} as the backing store.
     */
    private static class SimpleMap extends AbstractConcurrentNullSafeMap<String, Integer> {
        private final ConcurrentMap<Object, Object> delegate = new ConcurrentHashMap<>();

        SimpleMap() {
            super(delegate);
        }

        @Override
        protected ConcurrentMap<Object, Object> internalMap() {
            return delegate;
        }
    }

    @Test
    public void testContainsKey() {
        SimpleMap map = new SimpleMap();

        // ordinary key present
        map.put("alpha", 10);
        assertTrue("containsKey should return true for an existing key", map.containsKey("alpha"));

        // ordinary key absent
        assertFalse("containsKey should return false for a missing key", map.containsKey("beta"));

        // null key handling – the map is null‑safe, so a null key is allowed
        map.put(null, 99);
        assertTrue("containsKey should return true for a previously stored null key", map.containsKey(null));

        // ensure that a non‑null key that was never added is still reported as absent
        assertFalse("containsKey should return false for a non‑null key that was never added", map.containsKey("gamma"));

        // key of an unexpected type should simply be reported as absent, not throw
        assertFalse("containsKey should return false for a key of the wrong type", map.containsKey(123));
    }
}
