package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_replace_18_STest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that performs no special null‑handling – it just forwards keys and values
     * unchanged. This is sufficient for exercising the {@code replace(K,V)} logic.
     */
    private static final class SimpleMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        // Sentinel objects – never actually used because we treat null as a normal value.
        private static final Object NULL_KEY   = new Object();
        private static final Object NULL_VALUE = new Object();

        @Override
        protected Object nullKey() {
            return NULL_KEY;
        }

        @Override
        protected Object nullValue() {
            return NULL_VALUE;
        }

        @Override
        protected boolean isNullKey(Object key) {
            return false;
        }

        @Override
        protected boolean isNullValue(Object value) {
            return false;
        }

        @SuppressWarnings("unchecked")
        @Override
        protected K unwrapKey(Object key) {
            return (K) key;
        }

        @SuppressWarnings("unchecked")
        @Override
        protected V unwrapValue(Object value) {
            return (V) value;
        }

        @Override
        protected Object wrapKey(K key) {
            return key;
        }

        @Override
        protected Object wrapValue(V value) {
            return value;
        }
    }

    @Test
    public void testReplace() {
        // Arrange – create a map with a known entry
        AbstractConcurrentNullSafeMap<String, String> map = new SimpleMap<>();
        map.put("alpha", "first");

        // Act – replace the existing key
        String previous = map.replace("alpha", "second");

        // Assert – replace should return the old value and the map should contain the new value
        assertEquals("first", previous);
        assertEquals("second", map.get("alpha"));

        // Act – attempt to replace a non‑existent key
        String missingPrev = map.replace("beta", "new");

        // Assert – replace should return null and the map must remain unchanged for that key
        assertNull(missingPrev);
        assertNull(map.get("beta"));
    }
}
