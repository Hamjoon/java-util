package com.cedarsoftware.util;

import org.junit.Test;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import static org.junit.Assert.*;

/**
 * Fixed test for {@link AbstractConcurrentNullSafeMap#replace(Object, Object)}.
 * <p>
 * The original test failed because {@code AbstractConcurrentNullSafeMap}
 * requires a {@link ConcurrentMap} delegate in its constructor and the
 * overridden method signatures did not match the actual abstract methods.
 * This version supplies the required delegate and uses signatures that
 * exactly match the abstract definitions.
 */
public class AbstractConcurrentNullSafeMap_replace_18_STest {

    /**
     * Minimal concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that forwards keys and values unchanged and treats {@code null} as a
     * normal value. This is sufficient for exercising the {@code replace(K,V)}
     * logic.
     */
    private static final class SimpleMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        // Sentinel objects – never actually used because we treat null as a normal value.
        private static final Object NULL_KEY   = new Object();
        private static final Object NULL_VALUE = new Object();

        /** Construct the map with a fresh {@link ConcurrentHashMap} delegate. */
        SimpleMap() {
            super(new ConcurrentHashMap<>());
        }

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
        protected Object wrapKey(Object key) {
            return key;
        }

        @Override
        protected Object wrapValue(Object value) {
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
