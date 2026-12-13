package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#replace(Object, Object, Object)}.
 */
public class AbstractConcurrentNullSafeMap_replace_17_SBTest {

    /**
     * Verifies that {@code replace(key, oldValue, newValue)} behaves like the
     * underlying {@link java.util.concurrent.ConcurrentMap#replace(Object, Object, Object)}:
     * <ul>
     *   <li>returns {@code true} and updates the mapping when the current value equals {@code oldValue}</li>
     *   <li>returns {@code false} and leaves the mapping unchanged otherwise</li>
     *   <li>correctly handles {@code null} keys and {@code null} values via the null‑masking logic</li>
     * </ul>
     */
    @Test
    public void testReplace() {
        // concrete subclass that simply forwards to a real ConcurrentHashMap
        class TestMap extends AbstractConcurrentNullSafeMap<String, String> {
            TestMap() {
                super(new ConcurrentHashMap<>());
            }
        }

        TestMap map = new TestMap();

        // 1. Normal replace – matching old value
        map.put("k1", "v1");
        boolean replaced = map.replace("k1", "v1", "v2");
        assertTrue("replace should succeed when old value matches", replaced);
        assertEquals("v2", map.get("k1"));

        // 2. Normal replace – non‑matching old value
        boolean notReplaced = map.replace("k1", "v1", "v3");
        assertFalse("replace should fail when old value does not match", notReplaced);
        assertEquals("v2", map.get("k1")); // unchanged

        // 3. Replace with a null key
        map.put(null, "nullKey");
        boolean nullKeyReplaced = map.replace(null, "nullKey", "newNullKey");
        assertTrue("replace should succeed for a null key when old value matches", nullKeyReplaced);
        assertEquals("newNullKey", map.get(null));

        // 4. Replace with a null value as the old value
        map.put("k2", null);
        boolean nullValueReplaced = map.replace("k2", null, "nowNotNull");
        assertTrue("replace should succeed when old value is null and matches", nullValueReplaced);
        assertEquals("nowNotNull", map.get("k2"));

        // 5. Replace with null new value (i.e., setting the entry back to null)
        boolean setBackToNull = map.replace("k2", "nowNotNull", null);
        assertTrue("replace should succeed when changing a non‑null value back to null", setBackToNull);
        assertNull("value should be null after replace", map.get("k2"));
    }
}
