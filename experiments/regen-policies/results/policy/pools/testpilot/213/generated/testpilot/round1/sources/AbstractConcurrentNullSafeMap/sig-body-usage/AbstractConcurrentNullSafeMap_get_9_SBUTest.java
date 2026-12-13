package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentMap;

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
            super();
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

        // The key for the original null key is present (masked) – size should be 2:
        //   "A" and "B" (null key is masked to a distinct object)
        // After the second put(null, null) the entry for the null key is still present,
        // so the total size is 2 (A and B) plus the masked null‑key entry = 3.
        assertEquals("unexpected internal map size", 3, internal.size());

        // The value stored for key "B" must be a non‑null placeholder (masked null).
        Object maskedValueForB = internal.get("B");
        assertNotNull("value for key \"B\" should be masked, not null", maskedValueForB);
        // The value stored for the masked null key must also be a placeholder after the last put.
        Object maskedKey = null;
        for (Object k : internal.keySet()) {
            if (!k.equals("A") && !k.equals("B")) {
                maskedKey = k;
                break;
            }
        }
        assertNotNull("masked null key should be present", maskedKey);
        Object maskedValueForNullKey = internal.get(maskedKey);
        assertNull("after put(null, null) the external view is null", map.get(null));
        // The internal representation must still be a non‑null placeholder.
        assertNotNull("masked value for null key must be non‑null", maskedValueForNullKey);
    }
}
