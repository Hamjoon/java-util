package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Fixed test for {@link AbstractConcurrentNullSafeMap#toString()}.
 * <p>
 * The original test failed because the concrete implementation
 * {@code ConcurrentNullSafeHashMap} does not exist in the current
 * source tree.  To keep the test self‑contained we provide a minimal
 * concrete subclass of {@link AbstractConcurrentNullSafeMap} that
 * delegates to a {@link ConcurrentHashMap}.  This subclass supplies
 * the required {@code entrySet()} implementation (the only abstract
 * method in {@code AbstractConcurrentNullSafeMap}) and forwards the
 * other {@code Map} operations to the backing map.
 * </p>
 */
public class AbstractConcurrentNullSafeMap_toString_27_SBDTest {

    /** Simple concrete map used only for the purpose of this test. */
    private static class TestConcurrentNullSafeMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        private final ConcurrentHashMap<K, V> delegate = new ConcurrentHashMap<>();

        @Override
        public V put(K key, V value) {
            return delegate.put(key, value);
        }

        @Override
        public V get(Object key) {
            return delegate.get(key);
        }

        @Override
        public void clear() {
            delegate.clear();
        }

        @Override
        public boolean containsKey(Object key) {
            return delegate.containsKey(key);
        }

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return delegate.entrySet();
        }
    }

    @Test
    public void testToString() {
        // 1. Empty map should be "{}"
        AbstractConcurrentNullSafeMap<Object, Object> map = new TestConcurrentNullSafeMap<>();
        assertEquals("{}", map.toString());

        // 2. Single entry – deterministic order
        map.put("key", "value");
        assertEquals("{key=value}", map.toString());

        // 3. Self‑reference handling – both as key and as value
        map.clear();
        map.put(map, "val");
        map.put("k2", map);
        String result = map.toString();

        // The result must start with '{' and end with '}'
        assertThat(result, both(startsWith("{")).and(endsWith("}")));

        // It must contain the two expected mappings, order is not guaranteed
        assertThat(result, both(containsString("(this Map)=val"))
                         .and(containsString("k2=(this Map)")));

        // When both mappings are present they must be separated by ", "
        // Count occurrences of ", " – should be exactly one for two entries
        int commaCount = result.length() - result.replace(", ", "").length();
        assertEquals(1, commaCount);
    }
}
