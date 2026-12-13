package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#containsValue(Object)}.
 */
public class AbstractConcurrentNullSafeMap_containsValue_8_SBTest {

    /**
     * Simple concrete implementation of the abstract map for testing purposes.
     */
    @SuppressWarnings("unchecked")
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {
        public TestMap() {
            // The abstract class requires a ConcurrentMap<Object,Object> in its constructor.
            // We provide a ConcurrentHashMap<String,String> and cast it to the required type.
            super((ConcurrentMap) new ConcurrentHashMap<String, String>());
        }
    }

    @Test
    public void testContainsValue() {
        TestMap map = new TestMap();

        // 1. Verify that a null value is stored as a sentinel and can be found via containsValue(null)
        map.put("key1", null);
        assertTrue("Map should report containing a null value (sentinel) via containsValue(null)",
                map.containsValue(null));

        // 2. A non‑existent value must not be reported as present
        assertFalse("Map should not contain a value that was never added",
                map.containsValue("nonexistent"));

        // 3. Add a regular (non‑null) value and verify detection
        map.put("key2", "value2");
        assertTrue("Map should report containing the added non‑null value",
                map.containsValue("value2"));

        // 4. Ensure that containsValue(null) does not mistakenly match a non‑null entry
        TestMap onlyNonNull = new TestMap() {{
            put("only", "nonNull");
        }};
        assertFalse("Map should not report containing null when only non‑null values are present",
                onlyNonNull.containsValue(null));
    }
}
