package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#putAll(Map)}.
 */
public class AbstractConcurrentNullSafeMap_putAll_12_STest {

    @Test
    public void testPutAll() {
        // -----------------------------------------------------------------
        // 1) Normal operation – all entries are copied into the map.
        // -----------------------------------------------------------------
        AbstractConcurrentNullSafeMap<String, Integer> map =
                new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<>()) {};

        Map<String, Integer> source = new HashMap<>();
        source.put("one", 1);
        source.put("two", 2);
        source.put("three", 3);

        map.putAll(source);

        assertEquals("Map should contain three entries after putAll", 3, map.size());
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertEquals(Integer.valueOf(3), map.get("three"));

        // -----------------------------------------------------------------
        // 2) putAll with a null key – should throw NullPointerException.
        // -----------------------------------------------------------------
        Map<String, Integer> withNullKey = new HashMap<>();
        withNullKey.put(null, 99);
        try {
            map.putAll(withNullKey);
            fail("Expected NullPointerException when source map contains a null key");
        } catch (NullPointerException expected) {
            // expected – map must remain unchanged
        }
        assertEquals("Map size must stay unchanged after failed putAll with null key", 3, map.size());

        // -----------------------------------------------------------------
        // 3) putAll with a null value – should also throw NullPointerException.
        // -----------------------------------------------------------------
        Map<String, Integer> withNullValue = new HashMap<>();
        withNullValue.put("four", null);
        try {
            map.putAll(withNullValue);
            fail("Expected NullPointerException when source map contains a null value");
        } catch (NullPointerException expected) {
            // expected – map must remain unchanged
        }
        assertEquals("Map size must stay unchanged after failed putAll with null value", 3, map.size());
    }
}
