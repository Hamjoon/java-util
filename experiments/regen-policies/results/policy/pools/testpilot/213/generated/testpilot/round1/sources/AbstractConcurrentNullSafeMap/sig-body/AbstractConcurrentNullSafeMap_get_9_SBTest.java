package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#get(Object)}.
 */
public class AbstractConcurrentNullSafeMap_get_9_SBTest {

    /**
     * Concrete implementation of {@link AbstractConcurrentNullSafeMap} used for testing.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {
        public TestMap() {
            super();
        }

        @Override
        @SuppressWarnings("unchecked")
        protected ConcurrentMap<String, Object> createInternalMap() {
            // The abstract base class stores values as Object to allow a special
            // placeholder for null values, so we keep the raw type here.
            return new ConcurrentHashMap<>();
        }
    }

    @Test
    public void testGet() {
        TestMap map = new TestMap();

        // 1. Normal put/get
        map.put("key1", "value1");
        assertEquals("value1", map.get("key1"));

        // 2. Null key handling – the map should accept a null key and return the associated value.
        map.put(null, "nullKeyValue");
        assertEquals("nullKeyValue", map.get(null));

        // 3. Null value handling – the map should store a null value and return null on get.
        map.put("keyWithNullValue", null);
        assertNull("Expected null value for keyWithNullValue", map.get("keyWithNullValue"));

        // 4. Missing key – should also return null.
        assertNull("Missing key should return null", map.get("nonExistingKey"));
    }
}
