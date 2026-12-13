package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_remove_11_SBTest {

    /**
     * Concrete implementation of AbstractConcurrentNullSafeMap used for testing.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {
        public TestMap() {
            // The AbstractConcurrentNullSafeMap constructor expects a ConcurrentMap<Object,Object>.
            // We provide a ConcurrentHashMap<String,String> and cast it to the required raw type.
            super((ConcurrentMap) new ConcurrentHashMap<String, String>());
        }
    }

    @Test
    public void testRemove() {
        // Arrange – create map and populate with normal, null‑key and null‑value entries
        TestMap map = new TestMap();
        map.put("a", "alpha");
        map.put(null, "nullValue");
        map.put("b", null);

        // Act & Assert – remove a normal entry
        String removedA = map.remove("a");
        assertEquals("alpha", removedA);
        assertFalse("Key 'a' should no longer be present", map.containsKey("a"));

        // Act & Assert – remove a null key entry
        String removedNullKey = map.remove(null);
        assertEquals("nullValue", removedNullKey);
        assertFalse("Null key should no longer be present", map.containsKey(null));

        // Act & Assert – remove an entry whose value is null
        String removedB = map.remove("b");
        assertNull("Removing a key whose associated value is null should return null", removedB);
        assertFalse("Key 'b' should no longer be present", map.containsKey("b"));

        // Act & Assert – remove a non‑existent key
        String removedMissing = map.remove("missing");
        assertNull("Removing a non‑existent key should return null", removedMissing);
    }
}
