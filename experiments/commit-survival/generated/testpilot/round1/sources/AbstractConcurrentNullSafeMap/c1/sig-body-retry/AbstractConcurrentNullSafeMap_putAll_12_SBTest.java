package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests the {@code putAll} implementation of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_putAll_12_SBTest {

    // Sentinel objects used by the test implementation to represent null keys/values.
    private static final Object NULL_KEY_SENTINEL   = new Object();
    private static final Object NULL_VALUE_SENTINEL = new Object();

    @Test
    public void testPutAll() throws Exception {
        // Create a concrete instance of the abstract class with simple masking logic.
        AbstractConcurrentNullSafeMap<String, String> map =
                new AbstractConcurrentNullSafeMap<String, String>(new ConcurrentHashMap<>()) {

                    @SuppressWarnings("unchecked")
                    @Override
                    protected String maskNullKey(String key) {
                        // Cast the sentinel to String – it will never be used as a real key,
                        // only as a placeholder inside the internal map.
                        return key == null ? (String) NULL_KEY_SENTINEL : key;
                    }

                    @SuppressWarnings("unchecked")
                    @Override
                    protected String maskNullValue(String value) {
                        return value == null ? (String) NULL_VALUE_SENTINEL : value;
                    }

                    @SuppressWarnings("unchecked")
                    @Override
                    protected String unmaskNullKey(String key) {
                        return key == NULL_KEY_SENTINEL ? null : key;
                    }

                    @SuppressWarnings("unchecked")
                    @Override
                    protected String unmaskNullValue(String value) {
                        return value == NULL_VALUE_SENTINEL ? null : value;
                    }
                };

        // Build a source map containing null keys and null values.
        Map<String, String> source = new HashMap<>();
        source.put(null, "nullKey");
        source.put("k1", null);
        source.put("k2", "v2");

        // Exercise the method under test.
        map.putAll(source);

        // Verify the public view of the map reflects the original (un‑masked) data.
        assertEquals("Map size should match source size", 3, map.size());
        assertEquals("nullKey", map.get(null));
        assertNull(map.get("k1"));
        assertEquals("v2", map.get("k2"));

        // Use reflection to inspect the internal map and ensure the sentinel objects were used.
        Field internalField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentMap<Object, Object> internal =
                (ConcurrentMap<Object, Object>) internalField.get(map);

        assertTrue("Internal map must contain the sentinel key for null",
                internal.containsKey(NULL_KEY_SENTINEL));
        assertTrue("Internal map must contain the sentinel value for null",
                internal.containsValue(NULL_VALUE_SENTINEL));
        assertEquals("Internal map size should also be 3", 3, internal.size());
    }
}
