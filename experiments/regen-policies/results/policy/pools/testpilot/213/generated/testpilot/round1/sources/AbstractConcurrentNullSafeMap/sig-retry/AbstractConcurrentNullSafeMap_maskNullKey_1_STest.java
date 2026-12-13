package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.Collection;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests the protected {@code maskNullKey(K)} method of {@link AbstractConcurrentNullSafeMap}.
 * The test uses a concrete subclass that exposes the method publicly.
 */
public class AbstractConcurrentNullSafeMap_maskNullKey_1_STest {

    /**
     * Minimal concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that simply forwards the protected {@code maskNullKey} method via a public wrapper.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<Object, Object> {
        /** Constructor required by {@link AbstractConcurrentNullSafeMap}. */
        TestMap() {
            super(new ConcurrentHashMap<>()); // delegate map
        }

        /** Exposes the protected method for testing. */
        public Object publicMaskNullKey(Object key) {
            return super.maskNullKey(key);
        }

        // -----------------------------------------------------------------
        // The following methods are required to make the class concrete.
        // They are implemented as no‑ops or empty collections because the
        // test only exercises {@code maskNullKey}.
        // -----------------------------------------------------------------
        @Override public int size() { return 0; }
        @Override public boolean isEmpty() { return true; }
        @Override public boolean containsKey(Object key) { return false; }
        @Override public boolean containsValue(Object value) { return false; }
        @Override public Object get(Object key) { return null; }
        @Override public Object put(Object key, Object value) { return null; }
        @Override public Object remove(Object key) { return null; }
        @Override public void putAll(Map<? extends Object, ? extends Object> m) {}
        @Override public void clear() {}
        @Override public Set<Object> keySet() { return Collections.emptySet(); }
        @Override public Collection<Object> values() { return Collections.emptyList(); }
        @Override public Set<Map.Entry<Object, Object>> entrySet() { return Collections.emptySet(); }
    }

    @Test
    public void testMaskNullKey() {
        TestMap map = new TestMap();

        // Masking a null key should return a non‑null sentinel object.
        Object maskedNull1 = map.publicMaskNullKey(null);
        Object maskedNull2 = map.publicMaskNullKey(null);
        assertNotNull("maskNullKey(null) should not return null", maskedNull1);
        // The sentinel must be the same instance for every null key.
        assertSame("maskNullKey(null) should return the same sentinel instance", maskedNull1, maskedNull2);

        // Masking a non‑null key should return the key itself (identity).
        String key = "nonNullKey";
        Object maskedKey = map.publicMaskNullKey(key);
        assertSame("maskNullKey(non‑null) should return the original key", key, maskedKey);

        // The sentinel must be distinct from any legitimate key.
        assertNotEquals("Sentinel must not be equal to a regular key", maskedNull1, key);
    }
}
