package com.cedarsoftware.util;

import org.junit.Test;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import static org.junit.Assert.*;

/**
 * Unit test for the {@code hashCode()} implementation defined in
 * {@link AbstractConcurrentNullSafeMap}.  The original test used the concrete
 * {@code ConcurrentNullSafeHashMap} class which is not available on the
 * compilation class‑path.  To keep the test focused on the abstract class we
 * provide a minimal concrete subclass that delegates to a standard
 * {@link ConcurrentHashMap}.  This subclass supplies the required
 * {@code getDelegate()} method and therefore inherits the null‑safe behaviour
 * (including the {@code hashCode()} contract) from {@code AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_hashCode_26_SBDUTest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that uses a {@link ConcurrentHashMap} as its backing store.  Only the
     * abstract {@code getDelegate()} method is required for the test.
     */
    private static class SimpleConcurrentNullSafeHashMap<K, V>
            extends AbstractConcurrentNullSafeMap<K, V>
    {
        private final ConcurrentMap<Object, Object> delegate = new ConcurrentHashMap<>();

        @SuppressWarnings("unchecked")
        @Override
        protected ConcurrentMap<K, V> getDelegate() {
            // The cast is safe because this map only stores entries of type K‑V.
            return (ConcurrentMap<K, V>) delegate;
        }
    }

    @Test
    public void testHashCode() {
        // Create a map and populate it with a mix of normal, null‑key and null‑value entries
        SimpleConcurrentNullSafeHashMap<String, Integer> map = new SimpleConcurrentNullSafeHashMap<>();
        map.put("a", 1);
        map.put(null, 2);
        map.put("b", null);

        // Manually compute the expected hash code according to the contract in AbstractConcurrentNullSafeMap
        int expected = 0;
        expected += ("a".hashCode() ^ Integer.valueOf(1).hashCode()); // regular entry
        expected += (0 ^ Integer.valueOf(2).hashCode());              // null key
        expected += ("b".hashCode() ^ 0);                             // null value

        // Verify that the map's hashCode matches the expected value
        assertEquals("Hash code should be the sum of keyHash ^ valueHash for each entry",
                     expected, map.hashCode());

        // Verify that insertion order does not affect the hash code
        SimpleConcurrentNullSafeHashMap<String, Integer> map2 = new SimpleConcurrentNullSafeHashMap<>();
        map2.put("b", null);
        map2.put(null, 2);
        map2.put("a", 1);

        assertEquals("Hash code must be independent of entry order",
                     map.hashCode(), map2.hashCode());
    }
}
