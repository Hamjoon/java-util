package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#toString()}.
 */
public class AbstractConcurrentNullSafeMap_toString_27_SBTest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that delegates all operations to an internal {@link HashMap}.
     */
    private static class SimpleMap extends AbstractConcurrentNullSafeMap<Object, Object> {
        private final Map<Object, Object> delegate = new HashMap<>();

        /**
         * Calls the protected constructor of {@link AbstractConcurrentNullSafeMap}
         * with a dummy {@link java.util.concurrent.ConcurrentMap}. The actual
         * concurrency handling is not needed for these tests, so a plain
         * {@link ConcurrentHashMap} is sufficient.
         */
        SimpleMap() {
            super(new ConcurrentHashMap<>());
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
        public Object get(Object key) {
            return delegate.get(key);
        }

        @Override
        public Object put(Object key, Object value) {
            return delegate.put(key, value);
        }

        @Override
        public Object remove(Object key) {
            return delegate.remove(key);
        }

        @Override
        public void putAll(Map<? extends Object, ? extends Object> m) {
            delegate.putAll(m);
        }

        @Override
        public void clear() {
            delegate.clear();
        }

        @Override
        public Set<Object> keySet() {
            return delegate.keySet();
        }

        @Override
        public Collection<Object> values() {
            return delegate.values();
        }

        @Override
        public Set<Entry<Object, Object>> entrySet() {
            return delegate.entrySet();
        }
    }

    @Test
    public void testToString() {
        // Empty map should produce "{}"
        AbstractConcurrentNullSafeMap<Object, Object> map = new SimpleMap();
        assertEquals("{}", map.toString());

        // Populate with two entries and verify format (order is not guaranteed)
        map.put("a", "1");
        map.put("b", "2");
        String s = map.toString();
        assertTrue("String should start with '{' and end with '}'", s.startsWith("{") && s.endsWith("}"));
        assertThat(s, Matchers.allOf(
                Matchers.containsString("a=1"),
                Matchers.containsString("b=2")
        ));

        // Add a self‑reference as a value; it should be rendered as "(this Map)"
        map.put("self", map);
        String sSelf = map.toString();
        assertThat(sSelf, Matchers.containsString("self=(this Map)"));

        // Clear and add a self‑reference as a key; it should be rendered as "(this Map)=value"
        map.clear();
        map.put(map, "value");
        String sKeySelf = map.toString();
        assertThat(sKeySelf, Matchers.containsString("(this Map)=value"));
    }
}
