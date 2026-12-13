package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ConcurrentHashMap;
import java.lang.reflect.Field;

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
        AbstractConcurrentNullSafeMap<String, String> map = new AbstractConcurrentNullSafeMap<String, String>() {
            {
                // initialise the internal map used by the abstract class
                internalMap = new ConcurrentHashMap<>();
            }

            @SuppressWarnings("unchecked")
            @Override
            protected Object maskNullKey(Object key) {
                return key == null ? NULL_KEY_SENTINEL : key;
            }

            @SuppressWarnings("unchecked")
            @Override
            protected Object maskNullValue(Object value) {
                return value == null ? NULL_VALUE_SENTINEL : value;
            }

            @SuppressWarnings("unchecked")
            @Override
            protected Object unmaskNullKey(Object key) {
                return key == NULL_KEY_SENTINEL ? null : key;
            }

            @SuppressWarnings("unchecked")
            @Override
            protected Object unmaskNullValue(Object value) {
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
        ConcurrentMap<Object, Object> internal = (ConcurrentMap<Object, Object>) internalField.get(map);

        assertTrue("Internal map must contain the sentinel key for null", internal.containsKey(NULL_KEY_SENTINEL));
        assertTrue("Internal map must contain the sentinel value for null", internal.containsValue(NULL_VALUE_SENTINEL));
        assertEquals("Internal map size should also be 3", 3, internal.size());
    }
}
