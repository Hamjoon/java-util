package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.BiFunction;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_compute_20_STest {

    // Simple concrete implementation delegating to a ConcurrentHashMap.
    // The superclass requires a ConcurrentMap to be supplied via its constructor.
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, Integer> {
        private final ConcurrentHashMap<String, Integer> delegate = new ConcurrentHashMap<>();

        public TestMap() {
            super((ConcurrentMap<String, Integer>) delegate);
        }

        @Override public int size() { return delegate.size(); }
        @Override public boolean isEmpty() { return delegate.isEmpty(); }
        @Override public boolean containsKey(Object key) { return delegate.containsKey(key); }
        @Override public boolean containsValue(Object value) { return delegate.containsValue(value); }
        @Override public Integer get(Object key) { return delegate.get(key); }
        @Override public Integer put(String key, Integer value) { return delegate.put(key, value); }
        @Override public Integer remove(Object key) { return delegate.remove(key); }
        @Override public void putAll(Map<? extends String, ? extends Integer> m) { delegate.putAll(m); }
        @Override public void clear() { delegate.clear(); }
        @Override public Set<String> keySet() { return delegate.keySet(); }
        @Override public Collection<Integer> values() { return delegate.values(); }
        @Override public Set<Map.Entry<String, Integer>> entrySet() { return delegate.entrySet(); }
    }

    @Test
    public void testCompute() {
        TestMap map = new TestMap();

        // 1. compute on absent key – function receives null value and returns a non‑null result
        Integer result1 = map.compute("alpha", (k, v) -> {
            assertEquals("alpha", k);
            assertNull(v);
            return k.length();               // 5
        });
        assertEquals(Integer.valueOf(5), result1);
        assertEquals(Integer.valueOf(5), map.get("alpha"));

        // 2. compute on present key – function receives current value and returns a new value
        Integer result2 = map.compute("alpha", (k, v) -> {
            assertEquals("alpha", k);
            assertEquals(Integer.valueOf(5), v);
            return v + 10;                    // 15
        });
        assertEquals(Integer.valueOf(15), result2);
        assertEquals(Integer.valueOf(15), map.get("alpha"));

        // 3. compute that returns null – entry must be removed
        Integer result3 = map.compute("alpha", (k, v) -> {
            assertEquals("alpha", k);
            assertEquals(Integer.valueOf(15), v);
            return null;                       // signal removal
        });
        assertNull(result3);
        assertFalse(map.containsKey("alpha"));

        // 4. compute with null key must throw NullPointerException
        try {
            map.compute(null, (k, v) -> 1);
            fail("Expected NullPointerException for null key");
        } catch (NullPointerException expected) {
            // expected
        }

        // 5. verify that the remapping function is invoked exactly once per compute call
        final int[] invocationCount = {0};
        map.compute("beta", (k, v) -> {
            invocationCount[0]++;
            return 42;
        });
        assertEquals(1, invocationCount[0]);
        assertEquals(Integer.valueOf(42), map.get("beta"));
    }
}
