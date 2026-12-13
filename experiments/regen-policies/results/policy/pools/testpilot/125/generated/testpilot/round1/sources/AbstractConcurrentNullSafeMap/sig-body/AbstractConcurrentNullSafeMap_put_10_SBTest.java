package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#put(Object, Object)}.
 */
public class AbstractConcurrentNullSafeMap_put_10_SBTest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that uses a {@link ConcurrentHashMap} as the backing store.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {
        public TestMap() {
            // The abstract class likely expects a concrete map; we provide one.
            super(new ConcurrentHashMap<>());
        }
    }

    @Test
    public void testPut() {
        TestMap map = new TestMap();

        // 1. Put a new non‑null key/value pair – should return null (no previous value)
        String prev = map.put("a", "1");
        assertNull("First insertion should return null", prev);
        assertEquals("Value should be stored", "1", map.get("a"));

        // 2. Replace the value for an existing key – should return the old value
        prev = map.put("a", "2");
        assertEquals("Previous value should be returned", "1", prev);
        assertEquals("New value should replace the old one", "2", map.get("a"));

        // 3. Put a null key with a non‑null value – should be accepted and return null
        prev = map.put(null, "nullKey");
        assertNull("First insertion of null key should return null", prev);
        assertEquals("Value for null key should be stored", "nullKey", map.get(null));

        // 4. Replace the value for the null key – should return the previous value
        prev = map.put(null, "newNullKey");
        assertEquals("Previous value for null key should be returned", "nullKey", prev);
        assertEquals("New value for null key should replace the old one", "newNullKey", map.get(null));

        // 5. Put a non‑null key with a null value – should be accepted and return null
        prev = map.put("b", null);
        assertNull("First insertion of null value should return null", prev);
        assertNull("Value for key 'b' should be null", map.get("b"));

        // 6. Replace the null value with a non‑null value – should return null (previous value was null)
        prev = map.put("b", "value");
        assertNull("Previous null value should be returned as null", prev);
        assertEquals("New non‑null value should be stored", "value", map.get("b"));
    }
}
