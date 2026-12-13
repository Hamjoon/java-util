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
     * A minimal concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that delegates all storage to a {@link ConcurrentHashMap}. Only the
     * methods required for the {@code equals} test are overridden.
     */
    private static class SimpleMap extends AbstractConcurrentNullSafeMap<String, Integer> {
        private final ConcurrentHashMap<String, Integer> delegate;

        /** Public no‑arg constructor required by the test. */
        public SimpleMap() {
            this(new ConcurrentHashMap<>());
        }

        /** Private constructor that supplies the backing map to the superclass. */
        private SimpleMap(ConcurrentHashMap<String, Integer> delegate) {
            super(delegate);               // AbstractConcurrentNullSafeMap expects a ConcurrentMap
            this.delegate = delegate;      // keep a reference for the overridden methods
        }

        @Override
        public Integer get(Object key) {
            return delegate.get(key);
        }

        @Override
        public Integer put(String key, Integer value) {
            return delegate.put(key, value);
        }

        @Override
        public Set<Entry<String, Integer>> entrySet() {
            return delegate.entrySet();
        }

        @Override
        public int size() {
            return delegate.size();
        }
    }

    @Test
    public void testEquals() {
        // ---- equal maps (including a null value) ----
        SimpleMap map1 = new SimpleMap();
        map1.put("a", 1);
        map1.put("b", null);

        Map<String, Integer> map2 = new HashMap<>();
        map2.put("a", 1);
        map2.put("b", null);

        assertTrue("Map should be equal to another map with same entries (including null)", map1.equals(map2));
        assertTrue("Equality should be symmetric", map2.equals(map1));

        // ---- different size ----
        Map<String, Integer> map3 = new HashMap<>(map2);
        map3.put("c", 3); // now size is 3
        assertFalse("Maps with different sizes must not be equal", map1.equals(map3));

        // ---- same size, different value for a key ----
        Map<String, Integer> map4 = new HashMap<>();
        map4.put("a", 99);   // different value
        map4.put("b", null);
        assertFalse("Maps with same size but different values must not be equal", map1.equals(map4));

        // ---- compare with non‑Map object ----
        Object notAMap = "I am not a map";
        assertFalse("Map should not be equal to an object of a different type", map1.equals(notAMap));

        // ---- compare with itself ----
        assertTrue("Map must be equal to itself", map1.equals(map1));
    }
}
