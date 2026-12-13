package com.cedarsoftware.util;

import org.junit.Test;

import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_putIfAbsent_15_SBTest {

    /**
     * Provides a minimal concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * for the purpose of testing. The abstract class requires a concrete backing
     * {@link java.util.concurrent.ConcurrentMap}, which we supply via an anonymous
     * subclass that returns a standard {@link ConcurrentHashMap}.
     */
    private static <K, V> AbstractConcurrentNullSafeMap<K, V> createMap() {
        return new AbstractConcurrentNullSafeMap<K, V>() {
            @Override
            protected java.util.concurrent.ConcurrentMap<K, V> newMap() {
                return new ConcurrentHashMap<>();
            }
        };
    }

    @Test
    public void testPutIfAbsent() {
        // Use the concrete implementation provided by the library (via the helper above)
        AbstractConcurrentNullSafeMap<String, String> map = createMap();

        // 1. Normal key/value – first insertion should return null and store the value
        assertNull("First putIfAbsent should return null", map.putIfAbsent("key1", "value1"));
        assertEquals("value1", map.get("key1"));

        // 2. Same key – subsequent putIfAbsent should return the existing value and not replace it
        assertEquals("Existing value should be returned", "value1", map.putIfAbsent("key1", "value2"));
        assertEquals("Value must remain unchanged", "value1", map.get("key1"));

        // 3. Null key – first insertion should behave like a normal key
        assertNull("First putIfAbsent with null key should return null", map.putIfAbsent(null, "nullKeyValue"));
        assertEquals("nullKeyValue", map.get(null));

        // 4. Null key – subsequent insertion should return the existing value
        assertEquals("Existing value for null key should be returned", "nullKeyValue", map.putIfAbsent(null, "newValue"));
        assertEquals("Value for null key must remain unchanged", "nullKeyValue", map.get(null));

        // 5. Null value – first insertion should store a null value and return null
        assertNull("First putIfAbsent with null value should return null", map.putIfAbsent("key2", null));
        assertTrue("Map must contain the key even if the value is null", map.containsKey("key2"));
        assertNull("Value associated with key2 should be null", map.get("key2"));

        // 6. Null value – subsequent insertion should return the existing null (i.e., null) and keep the null
        assertNull("Subsequent putIfAbsent should return the existing null value", map.putIfAbsent("key2", "nonNull"));
        assertNull("Value must still be null after attempted replacement", map.get("key2"));
    }
}
