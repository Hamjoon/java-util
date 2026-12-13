package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#toString()}.
 */
public class AbstractConcurrentNullSafeMap_toString_27_SBTest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that delegates all operations to an internal {@link ConcurrentHashMap}.
     */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        private final ConcurrentHashMap<K, V> delegate;

        /** Default constructor – creates its own backing map. */
        public TestMap() {
            this(new ConcurrentHashMap<>());
        }

        /** Constructor used by the default one – passes the map to the superclass. */
        private TestMap(ConcurrentHashMap<K, V> map) {
            super(map);
            this.delegate = map;
        }

        @Override public int size() { return delegate.size(); }
        @Override public boolean isEmpty() { return delegate.isEmpty(); }
        @Override public boolean containsKey(Object key) { return delegate.containsKey(key); }
        @Override public boolean containsValue(Object value) { return delegate.containsValue(value); }
        @Override public V get(Object key) { return delegate.get(key); }
        @Override public V put(K key, V value) { return delegate.put(key, value); }
        @Override public V remove(Object key) { return delegate.remove(key); }
        @Override public void putAll(Map<? extends K, ? extends V> m) { delegate.putAll(m); }
        @Override public void clear() { delegate.clear(); }
        @Override public Set<K> keySet() { return delegate.keySet(); }
        @Override public Collection<V> values() { return delegate.values(); }
        @Override public Set<Entry<K, V>> entrySet() { return delegate.entrySet(); }
    }

    @Test
    public void testToString() {
        // 1. Empty map should produce "{}"
        TestMap<String, String> empty = new TestMap<>();
        assertEquals("{}", empty.toString());

        // 2. Map with two entries – order is not guaranteed, accept either ordering
        empty.put("a", "1");
        empty.put("b", "2");
        String twoEntries = empty.toString();
        assertThat(twoEntries,
                anyOf(equalTo("{a=1, b=2}"), equalTo("{b=2, a=1}")));

        // 3. Value that references the map itself should be rendered as "(this Map)"
        // Use a raw map to allow the map itself as a value.
        TestMap raw = new TestMap();
        raw.put("a", "1");
        raw.put("b", "2");
        raw.put("self", raw);
        String withSelfValue = raw.toString();
        assertThat(withSelfValue, containsString("self=(this Map)"));

        // 4. Key that references the map itself should also be rendered as "(this Map)"
        // Use the same raw map – it can also hold the map as a key.
        raw.clear();
        raw.put(raw, "val");
        raw.put("k", raw);
        String withSelfKey = raw.toString();
        assertThat(withSelfKey, containsString("(this Map)=val"));
        assertThat(withSelfKey, containsString("k=(this Map)"));
    }
}
