package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#replace(Object, Object, Object)}.
 */
public class AbstractConcurrentNullSafeMap_replace_17_SBTest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that uses a {@link ConcurrentHashMap} as the backing store.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {
        public TestMap() {
            // The AbstractConcurrentNullSafeMap constructor expects a raw ConcurrentMap,
            // so we need an unchecked cast here.
            super((ConcurrentMap) new ConcurrentHashMap<String, String>());
        }
    }

    @Test
    public void testReplace() {
        TestMap map = new TestMap();

        // ----- successful replace when old value matches -----
        map.put("k1", "v1");
        boolean replaced = map.replace("k1", "v1", "v2");
        assertTrue("replace should return true when old value matches", replaced);
        assertEquals("v2", map.get("k1"));

        // ----- replace should fail when old value does NOT match -----
        boolean notReplaced = map.replace("k1", "v1", "v3");
        assertFalse("replace should return false when old value does not match", notReplaced);
        assertEquals("v2", map.get("k1")); // value unchanged

        // ----- null key and null value handling (null‑safe map) -----
        map.put(null, null);
        boolean nullKeyReplaced = map.replace(null, null, "new");
        assertTrue("replace should succeed for null key with matching null old value", nullKeyReplaced);
        assertEquals("new", map.get(null));

        // ----- replace should fail for null key when old value does not match -----
        boolean nullKeyNotReplaced = map.replace(null, null, "another");
        assertFalse("replace should fail for null key when old value does not match", nullKeyNotReplaced);
        assertEquals("new", map.get(null)); // still the previous value
    }
}
