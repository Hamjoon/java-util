package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#get(Object)}.
 */
public class AbstractConcurrentNullSafeMap_get_9_SBTest {

    /**
     * Concrete implementation of the abstract map used for testing.
     */
    private static class ConcreteMap extends AbstractConcurrentNullSafeMap<String, String> {
        public ConcreteMap() {
            // The abstract class requires a backing ConcurrentMap instance.
            super(new ConcurrentHashMap<Object, Object>());
        }
    }

    @Test
    public void testGet() {
        ConcreteMap map = new ConcreteMap();

        // ordinary key/value
        map.put("a", "alpha");
        assertEquals("alpha", map.get("a"));

        // missing key returns null
        assertNull(map.get("missing"));

        // null key handling
        map.put(null, "nullKey");
        assertEquals("nullKey", map.get(null));

        // null value handling
        map.put("nullVal", null);
        assertNull(map.get("nullVal"));

        // Verify that the internal map never stores a real null key or value.
        try {
            Field internalField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
            internalField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<Object, Object> internal = (Map<Object, Object>) internalField.get(map);

            // The internal map should not contain a literal null key.
            assertFalse("Internal map must not contain a literal null key", internal.containsKey(null));

            // The internal map should not contain a literal null value.
            assertFalse("Internal map must not contain a literal null value",
                    internal.containsValue(null));

            // We have inserted three logical entries, so the internal map size should be three
            // (the null key/value are stored using sentinel objects).
            assertEquals("Internal map size should match logical entry count", 3, internal.size());
        } catch (Exception e) {
            fail("Reflection on internalMap failed: " + e);
        }
    }
}
