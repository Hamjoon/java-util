package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests the protected {@code unmaskNullKey(Object)} method of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_unmaskNullKey_2_SBTest {

    /**
     * Minimal concrete subclass that exposes the protected {@code unmaskNullKey} method for testing.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<Object, Object> {
        private final ConcurrentMap<Object, Object> delegate;

        /** Construct the map and pass the delegate to the superclass. */
        TestMap() {
            super(delegate = new ConcurrentHashMap<>());
        }

        // expose the protected method
        Object unmask(Object key) {
            return unmaskNullKey(key);
        }

        // required abstract implementations – delegate to the internal ConcurrentMap
        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean containsKey(Object key) {
            return delegate.containsKey(maskNullKey(key));
        }

        @Override
        public Object get(Object key) {
            return delegate.get(maskNullKey(key));
        }

        @Override
        public Object put(Object key, Object value) {
            return delegate.put(maskNullKey(key), value);
        }

        @Override
        public Object remove(Object key) {
            return delegate.remove(maskNullKey(key));
        }

        @Override
        public Set<Map.Entry<Object, Object>> entrySet() {
            return delegate.entrySet();
        }
    }

    @Test
    public void testUnmaskNullKey() {
        TestMap map = new TestMap();

        // The sentinel that represents a null key internally
        Object sentinel = AbstractConcurrentNullSafeMap.NullSentinel.NULL_KEY;

        // Sentinel should be converted back to null
        assertNull("Sentinel should unmask to null", map.unmask(sentinel));

        // A regular (non‑sentinel) key should be returned unchanged
        String regularKey = "regularKey";
        assertSame("Non‑sentinel key should be returned unchanged", regularKey, map.unmask(regularKey));

        // Passing a literal null should also result in null (no special handling needed)
        assertNull("Null input should remain null", map.unmask(null));
    }
}
