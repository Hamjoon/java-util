package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#hashCode()}.
 */
public class AbstractConcurrentNullSafeMap_hashCode_26_SUTest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that delegates to a {@link ConcurrentHashMap}. This is sufficient for
     * exercising the {@code hashCode()} implementation defined in the abstract
     * base class.
     */
    private static class SimpleConcurrentNullSafeMap<K, V>
            extends AbstractConcurrentNullSafeMap<K, V> {

        private final ConcurrentHashMap<K, V> delegate = new ConcurrentHashMap<>();

        /** 
         * The abstract base class requires a {@link ConcurrentMap} to be supplied.
         * We forward the internal {@code delegate} map, casting it to the raw type
         * expected by the constructor.
         */
        SimpleConcurrentNullSafeMap() {
            super((ConcurrentMap<Object, Object>) (ConcurrentMap<?, ?>) delegate);
        }

        @Override
        public V get(Object key) {
            return delegate.get(key);
        }

        @Override
        public V put(K key, V value) {
            return delegate.put(key, value);
        }

        @Override
        public V remove(Object key) {
            return delegate.remove(key);
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return delegate.entrySet();
        }

        @Override
        public void clear() {
            delegate.clear();
        }
    }

    @Test
    public void testHashCode() {
        // Create the map under test and a reference HashMap with identical contents.
        SimpleConcurrentNullSafeMap<String, Integer> map = new SimpleConcurrentNullSafeMap<>();
        Map<String, Integer> reference = new HashMap<>();

        // Populate both maps with the same entries.
        map.put("alpha", 1);
        map.put("beta", 2);
        reference.put("alpha", 1);
        reference.put("beta", 2);

        // The hash codes must be equal according to the Map contract.
        assertEquals("Hash code should match after initial population",
                reference.hashCode(), map.hashCode());

        // Add another entry and verify hash codes stay in sync.
        map.put("gamma", 3);
        reference.put("gamma", 3);
        assertEquals("Hash code should reflect added entry",
                reference.hashCode(), map.hashCode());

        // Remove an entry and verify hash codes stay in sync.
        map.remove("alpha");
        reference.remove("alpha");
        assertEquals("Hash code should reflect removed entry",
                reference.hashCode(), map.hashCode());

        // Finally, clear both maps and verify hash codes are equal (both should be 0).
        map.clear();
        reference.clear();
        assertEquals("Hash code of two empty maps should be equal",
                reference.hashCode(), map.hashCode());
    }
}
