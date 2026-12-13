package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#containsValue(Object)}.
 */
public class AbstractConcurrentNullSafeMap_containsValue_8_SBTest {

    @Test
    public void testContainsValue() throws Exception {
        // Create a minimal concrete instance of the abstract class,
        // supplying a backing ConcurrentMap as required by the constructor.
        ConcurrentMap<Object, Object> backing = new ConcurrentHashMap<>();
        AbstractConcurrentNullSafeMap<String, String> map = new AbstractConcurrentNullSafeMap<String, String>(backing) {
            // No additional behaviour required for this test.
        };

        // Normal (non‑null) value handling
        map.put("key1", "value1");
        assertTrue("Map should contain the inserted non‑null value", map.containsValue("value1"));
        assertFalse("Map should not contain a value that was never added", map.containsValue("missing"));

        // Null value handling – the map stores a sentinel internally.
        map.put("key2", null);
        assertTrue("Map should report that it contains a null value", map.containsValue(null));

        // Verify that the internal map really stores the sentinel object.
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Object> internalMap = (Map<Object, Object>) internalMapField.get(map);

        // Obtain the sentinel instance via reflection (avoid direct compile‑time dependency).
        Class<?> sentinelClass = Class.forName("com.cedarsoftware.util.AbstractConcurrentNullSafeMap$NullSentinel");
        Object sentinel = sentinelClass.getField("NULL_VALUE").get(null);

        assertTrue("Internal map must contain the NullSentinel for the null entry",
                internalMap.containsValue(sentinel));
    }
}
