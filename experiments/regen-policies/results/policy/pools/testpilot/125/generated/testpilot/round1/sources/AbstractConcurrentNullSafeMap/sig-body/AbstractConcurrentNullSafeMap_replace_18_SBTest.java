package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#replace(Object, Object)}.
 */
public class AbstractConcurrentNullSafeMap_replace_18_SBTest {

    /**
     * Simple concrete implementation of the abstract map that uses a
     * {@link ConcurrentHashMap} as its backing store.
     */
    private static class SimpleMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        public SimpleMap() {
            super(new ConcurrentHashMap<>());
        }
    }

    @Test
    public void testReplace() {
        SimpleMap<String, Integer> map = new SimpleMap<>();

        // 1. Normal replace – key present
        map.put("a", 1);
        Integer previous = map.replace("a", 2);
        assertEquals("replace should return the previous value when key exists", Integer.valueOf(1), previous);
        assertEquals("value should be replaced", Integer.valueOf(2), map.get("a"));

        // 2. Replace when key absent – should return null and not add the entry
        Integer absentPrev = map.replace("b", 3);
        assertNull("replace should return null when key is absent", absentPrev);
        assertFalse("map must not contain the absent key after replace", map.containsKey("b"));

        // 3. Replace with a null key – the map is null‑safe, so this should work
        map.put(null, 10);
        Integer nullKeyPrev = map.replace(null, 5);
        assertEquals("replace should handle null keys and return previous value", Integer.valueOf(10), nullKeyPrev);
        assertEquals("null key should now map to the new value", Integer.valueOf(5), map.get(null));

        // 4. Replace with a null value – the map is null‑safe, so this should work
        map.put("c", 20);
        Integer nullValuePrev = map.replace("c", null);
        assertEquals("replace should return previous non‑null value", Integer.valueOf(20), nullValuePrev);
        assertTrue("key should still be present after replacing with null", map.containsKey("c"));
        assertNull("value associated with key should now be null", map.get("c"));
    }
}
