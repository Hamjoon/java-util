package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#replace(Object, Object)}.
 */
public class AbstractConcurrentNullSafeMap_replace_18_SBTest {

    /**
     * A minimal concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that uses a {@link ConcurrentHashMap} as the backing store.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        public TestMap() {
            super(new ConcurrentHashMap<>());
        }
    }

    @Test
    public void testReplace() {
        // create a map instance
        TestMap<String, String> map = new TestMap<>();

        // 1. replace an existing key
        map.put("a", "old");
        String prev = map.replace("a", "new");
        assertEquals("old", prev);
        assertEquals("new", map.get("a"));

        // 2. replace a non‑existent key – should return null and not add the entry
        String absentPrev = map.replace("b", "value");
        assertNull(absentPrev);
        assertNull(map.get("b"));

        // 3. replace when the key is null (null‑safe map should support this)
        map.put(null, "nullKeyOld");
        String prevNullKey = map.replace(null, "nullKeyNew");
        assertEquals("nullKeyOld", prevNullKey);
        assertEquals("nullKeyNew", map.get(null));

        // 4. replace when the current value is null
        map.put("c", null);
        String prevNullVal = map.replace("c", "notNull");
        assertNull(prevNullVal);               // previous value was null
        assertEquals("notNull", map.get("c"));
    }
}
