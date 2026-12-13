package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentHashMap;
import java.lang.reflect.Field;

/**
 * Tests the {@code remove(Object)} implementation of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_remove_11_SBUTest {

    /**
     * Simple concrete subclass that injects a {@link ConcurrentHashMap} as the internal storage.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        public TestMap() {
            try {
                Field f = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
                f.setAccessible(true);
                f.set(this, new ConcurrentHashMap<>());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Test
    public void testRemove() {
        TestMap<String, String> map = new TestMap<>();

        // Populate the map with various key/value combinations
        map.put("a", "valueA");
        map.put(null, "nullKeyValue");
        map.put("b", null);
        map.put("c", "valueC");

        // 1. Remove an existing non‑null key
        assertEquals("valueA", map.remove("a"));
        assertFalse("Key 'a' should no longer be present", map.containsKey("a"));
        assertEquals(3, map.size());

        // 2. Remove a key that is not present – should return null and leave map unchanged
        assertNull("Removing a missing key must return null", map.remove("missing"));
        assertEquals(3, map.size());

        // 3. Remove a null key – the map is null‑safe, so this must work
        assertEquals("nullKeyValue", map.remove(null));
        assertFalse("Null key should have been removed", map.containsKey(null));
        assertEquals(2, map.size());

        // 4. Remove a key whose associated value is null – should return null but still remove the entry
        assertNull("Removing a key with a null value must return null", map.remove("b"));
        assertFalse("Key 'b' should have been removed", map.containsKey("b"));
        assertEquals(1, map.size());

        // 5. Finally, remove the last remaining entry
        assertEquals("valueC", map.remove("c"));
        assertTrue("Map should be empty after removing the last entry", map.isEmpty());
    }
}
