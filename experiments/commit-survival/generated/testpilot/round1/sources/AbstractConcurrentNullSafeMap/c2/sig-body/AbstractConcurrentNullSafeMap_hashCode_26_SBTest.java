package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.Collection;

/**
 * Test for {@link AbstractConcurrentNullSafeMap#hashCode()}.
 */
public class AbstractConcurrentNullSafeMap_hashCode_26_SBTest {

    /**
     * Simple concrete implementation of AbstractConcurrentNullSafeMap that delegates to a HashMap.
     * This allows null keys and values, which are needed to fully exercise the hashCode logic.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<Object, Object> {
        private final HashMap<Object, Object> delegate = new HashMap<>();

        @Override public int size() { return delegate.size(); }
        @Override public boolean isEmpty() { return delegate.isEmpty(); }
        @Override public boolean containsKey(Object key) { return delegate.containsKey(key); }
        @Override public boolean containsValue(Object value) { return delegate.containsValue(value); }
        @Override public Object get(Object key) { return delegate.get(key); }
        @Override public Object put(Object key, Object value) { return delegate.put(key, value); }
        @Override public Object remove(Object key) { return delegate.remove(key); }
        @Override public void putAll(Map<? extends Object, ? extends Object> m) { delegate.putAll(m); }
        @Override public void clear() { delegate.clear(); }
        @Override public Set<Object> keySet() { return delegate.keySet(); }
        @Override public Collection<Object> values() { return delegate.values(); }
        @Override public Set<Map.Entry<Object, Object>> entrySet() { return delegate.entrySet(); }
    }

    @Test
    public void testHashCode() {
        TestMap map = new TestMap();

        // Populate the map with a mixture of null and non‑null keys/values.
        map.put("a", "alpha");
        map.put(null, "beta");
        map.put("c", null);
        map.put(null, null);

        // Compute the expected hash code according to the implementation contract.
        int expected = 0;
        expected += ("a".hashCode()) ^ ("alpha".hashCode());   // both non‑null
        expected += 0 ^ ("beta".hashCode());                  // null key
        expected += ("c".hashCode()) ^ 0;                      // null value
        expected += 0 ^ 0;                                    // both null

        assertEquals("Hash code should match the summed XOR of key/value hashes", expected, map.hashCode());

        // Add another entry and verify that the hash code updates accordingly.
        map.put("d", "delta");
        expected += ("d".hashCode()) ^ ("delta".hashCode());

        assertEquals("Hash code should reflect the added entry", expected, map.hashCode());
    }
}
