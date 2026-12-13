package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@code equals(Object)} implementation of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_equals_25_SBTest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that delegates all operations to an internal {@link ConcurrentHashMap}.
     */
    private static final class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        private final ConcurrentHashMap<K, V> delegate;

        /** Public no‑arg constructor required by the test. */
        public TestMap() {
            this(new ConcurrentHashMap<>());
        }

        /** Private constructor that actually wires the delegate to the superclass. */
        private TestMap(ConcurrentHashMap<K, V> map) {
            super(map);
            this.delegate = map;
        }

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean isEmpty() {
            return delegate.isEmpty();
        }

        @Override
        public boolean containsKey(Object key) {
            return delegate.containsKey(key);
        }

        @Override
        public boolean containsValue(Object value) {
            return delegate.containsValue(value);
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
        public void putAll(Map<? extends K, ? extends V> m) {
            delegate.putAll(m);
        }

        @Override
        public void clear() {
            delegate.clear();
        }

        @Override
        public Set<K> keySet() {
            return delegate.keySet();
        }

        @Override
        public Collection<V> values() {
            return delegate.values();
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return delegate.entrySet();
        }
    }

    @Test
    public void testEquals() {
        // ----- equal maps ----------------------------------------------------
        TestMap<String, Integer> map1 = new TestMap<>();
        map1.put("a", 1);
        map1.put("b", null);          // test handling of null values
        map1.put("c", 3);

        Map<String, Integer> map2 = new HashMap<>();
        map2.put("a", 1);
        map2.put("b", null);
        map2.put("c", 3);

        // same content, different concrete types
        assertTrue("Maps with identical entries should be equal", map1.equals(map2));
        // HashMap's equals should also consider map1 equal
        assertTrue("HashMap should consider TestMap equal when entries match", map2.equals(map1));

        // ----- same instance -------------------------------------------------
        assertTrue("Map should be equal to itself", map1.equals(map1));

        // ----- different size ------------------------------------------------
        Map<String, Integer> map3 = new HashMap<>(map2);
        map3.remove("c"); // now size differs
        assertFalse("Maps with different sizes must not be equal", map1.equals(map3));

        // ----- missing key ---------------------------------------------------
        Map<String, Integer> map4 = new HashMap<>(map2);
        map4.remove("b");
        assertFalse("Missing key should cause inequality", map1.equals(map4));

        // ----- different value ------------------------------------------------
        Map<String, Integer> map5 = new HashMap<>(map2);
        map5.put("c", 99); // change a value
        assertFalse("Different value for an existing key must cause inequality", map1.equals(map5));

        // ----- non‑Map object ------------------------------------------------
        String notAMap = "I am not a map";
        assertFalse("Equality with a non‑Map object must be false", map1.equals(notAMap));

        // ----- null argument -------------------------------------------------
        assertFalse("Equality with null must be false", map1.equals(null));
    }
}
