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
 * Tests for the protected {@code unmaskNullValue(Object)} method of
 * {@link AbstractConcurrentNullSafeMap}.  A concrete subclass is created
 * solely for the purpose of exposing the protected methods as public.
 */
public class AbstractConcurrentNullSafeMap_unmaskNullValue_4_STest {

    /** Simple concrete implementation exposing the protected methods. */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {
        // Provide a constructor that satisfies the superclass requirement.
        TestMap() {
            super(new ConcurrentHashMap<Object, Object>());
        }

        // Minimal required abstract method implementations.
        @Override public int size() { return 0; }
        @Override public boolean isEmpty() { return true; }
        @Override public boolean containsKey(Object key) { return false; }
        @Override public boolean containsValue(Object value) { return false; }
        @Override public String get(Object key) { return null; }
        @Override public String put(String key, String value) { return null; }
        @Override public String remove(Object key) { return null; }
        @Override public void putAll(Map<? extends String, ? extends String> m) {}
        @Override public void clear() {}
        @Override public Set<String> keySet() { return Collections.emptySet(); }
        @Override public Collection<String> values() { return Collections.emptyList(); }
        @Override public Set<Map.Entry<String, String>> entrySet() { return Collections.emptySet(); }

        // Expose the protected methods for testing.
        public Object publicMaskNullValue(String v) {
            return maskNullValue(v);
        }

        @SuppressWarnings("unchecked")
        public String publicUnmaskNullValue(Object v) {
            return (String) unmaskNullValue(v);
        }
    }

    @Test
    public void testUnmaskNullValue() {
        TestMap map = new TestMap();

        // 1. Normal (non‑null) value should be returned unchanged.
        String normal = "hello";
        assertEquals("Unmasking a regular value should return the same value",
                     normal, map.publicUnmaskNullValue(normal));

        // 2. The sentinel object used to represent a null value is produced by maskNullValue(null).
        Object maskedNull = map.publicMaskNullValue(null);
        assertNotNull("Masking a null should produce a non‑null sentinel", maskedNull);
        assertNotSame("Sentinel must be a distinct object, not the literal null", null, maskedNull);

        // 3. Unmasking the sentinel must yield null.
        assertNull("Unmasking the sentinel should return null", map.publicUnmaskNullValue(maskedNull));

        // 4. Directly passing null to unmaskNullValue should also return null (null is not the sentinel).
        assertNull("Unmasking a literal null should return null", map.publicUnmaskNullValue(null));
    }
}
