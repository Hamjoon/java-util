package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#containsValue(Object)}.
 */
public class AbstractConcurrentNullSafeMap_containsValue_8_STest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that delegates to a {@link ConcurrentHashMap}.  This is sufficient for
     * exercising the {@code containsValue} logic.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {
        private final ConcurrentMap<String, String> delegate = new ConcurrentHashMap<>();

        @Override
        protected ConcurrentMap<String, String> getDelegate() {
            return delegate;
        }
    }

    @Test
    public void testContainsValue() {
        TestMap map = new TestMap();

        // Empty map – should not contain any value
        assertFalse("Empty map must not contain any value", map.containsValue("any"));

        // Populate the map with distinct values
        map.put("k1", "v1");
        map.put("k2", "v2");
        map.put("k3", "v3");

        // Positive matches
        assertTrue("Map should contain value 'v1'", map.containsValue("v1"));
        assertTrue("Map should contain value 'v2'", map.containsValue("v2"));
        assertTrue("Map should contain value 'v3'", map.containsValue("v3"));

        // Negative match
        assertFalse("Map should not contain value 'vX'", map.containsValue("vX"));

        // Verify that null is never reported as present.
        // AbstractConcurrentNullSafeMap is null‑safe; it should either reject null
        // entries or simply treat them as absent.
        try {
            map.put("kNull", null);
        } catch (NullPointerException ignored) {
            // Some implementations throw NPE for null values – that's acceptable.
        }
        assertFalse("Map must not report containing a null value", map.containsValue(null));

        // Remove a key and ensure its value is no longer reported
        map.remove("k2");
        assertFalse("After removal, map must not contain value 'v2'", map.containsValue("v2"));
        // The other values should still be present
        assertTrue("Value 'v1' should still be present", map.containsValue("v1"));
        assertTrue("Value 'v3' should still be present", map.containsValue("v3"));
    }
}
