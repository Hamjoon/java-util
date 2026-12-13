package com.cedarsoftware.util;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import static org.junit.Assert.*;

/**
 * Tests the {@code get(Object)} implementation of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_get_9_SBUTest {

    /**
     * Simple concrete subclass of {@link AbstractConcurrentNullSafeMap} that uses the default
     * constructor and does not add any extra behaviour.  This allows us to exercise the
     * null‑masking logic directly.
     */
    private static class SimpleMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        public SimpleMap() {
            // The abstract class requires a backing {@link ConcurrentMap} to be supplied.
            // A plain {@link ConcurrentHashMap} works for the tests.
            super(new ConcurrentHashMap<Object, Object>());
        }
    }

    @Test
    public void testGet() throws Exception {
        SimpleMap<String, String> map = new SimpleMap<>();

        // 1. ordinary key/value
        map.put("A", "alpha");
        assertEquals("alpha", map.get("A"));

        // 2. null key with non‑null value
        map.put(null, "nullKey");
        assertEquals("nullKey", map.get(null));

        // 3. non‑null key with null value
        map.put("B", null);
        assertNull(map.get("B"));

        // 4. null key with null value (overwrites previous null‑key entry)
        map.put(null, null);
        assertNull(map.get(null));

        // 5. missing key returns null
        assertNull(map.get("missing"));

        // -----------------------------------------------------------------
        // Verify that the internal map stores masked keys/values rather than
        // raw nulls.  The field name used by the library is "internalMap".
        // -----------------------------------------------------------------
        Field internalField = AbstractConcurrentNullSafeMap.class
                .getDeclaredField("internalMap");
        internalField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentMap<Object, Object> internal = (ConcurrentMap<Object, Object>) internalField.get(map);

        // The internal map must never contain a literal null key.
        assertFalse("internal map must not contain a null key", internal.containsKey(null));

        // The key for the original null key is present (masked) – size should be 3:
        //   "A", "B" and the masked null‑key entry.
        assertEquals("unexpected internal map size", 3, internal.size());

        // The value stored for key "B" must be a non‑null placeholder (masked null).
        Object maskedValueForB = internal.get("B");
        assertNotNull("value for key \"B\" should be masked, not null", maskedValueForB);

        // Locate the masked null key (the one that is neither "A" nor "B").
        Object maskedKey = null;
        for (Object k : internal.keySet()) {
            if (!"A".equals(k) && !"B".equals(k)) {
                maskedKey = k;
                break;
            }
        }
        assertNotNull("masked null key should be present", maskedKey);

        Object maskedValueForNullKey = internal.get(maskedKey);
        // External view for null key is null after the last put.
        assertNull("after put(null, null) the external view is null", map.get(null));
        // Internally it must still be a non‑null placeholder.
        assertNotNull("masked value for null key must be non‑null", maskedValueForNullKey);
    }
}
