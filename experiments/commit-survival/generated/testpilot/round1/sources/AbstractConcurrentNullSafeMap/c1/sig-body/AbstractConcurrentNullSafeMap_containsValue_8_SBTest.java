package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#containsValue(Object)}.
 */
public class AbstractConcurrentNullSafeMap_containsValue_8_SBTest {

    @Test
    public void testContainsValue() throws Exception {
        // Create a minimal concrete instance of the abstract class.
        AbstractConcurrentNullSafeMap<String, String> map = new AbstractConcurrentNullSafeMap<String, String>() {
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
        assertTrue("Internal map must contain the NullSentinel for the null entry",
                internalMap.containsValue(NullSentinel.NULL_VALUE));
    }
}
