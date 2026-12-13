package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;

import java.util.AbstractMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_entrySet_24_SBTest {

    /**
     * Concrete subclass that simply delegates to a ConcurrentHashMap.
     * The AbstractConcurrentNullSafeMap implementation already provides
     * all required map operations (put, get, etc.) using its internal
     * map, so no additional methods are needed.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {
        public TestMap() {
            // The protected field `internalMap` is defined in the abstract class.
            // Initialise it with a thread‑safe map.
            this.internalMap = new ConcurrentHashMap<>();
        }
    }

    @Test
    public void testEntrySet() {
        // -----------------------------------------------------------------
        // 1. Populate the map with normal, null‑key and null‑value entries.
        // -----------------------------------------------------------------
        TestMap map = new TestMap();
        map.put("k1", "v1");
        map.put(null, "nullKey");
        map.put("nullValue", null);

        // -----------------------------------------------------------------
        // 2. Verify entrySet size and iteration yields the expected entries.
        // -----------------------------------------------------------------
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        assertEquals("Entry set size should be 3", 3, entrySet.size());

        boolean foundK1 = false, foundNullKey = false, foundNullValue = false;
        for (Map.Entry<String, String> e : entrySet) {
            if ("k1".equals(e.getKey())) {
                foundK1 = true;
                assertEquals("v1", e.getValue());
                // test setValue updates the underlying map
                String old = e.setValue("v1-modified");
                assertEquals("v1", old);
                assertEquals("v1-modified", map.get("k1"));
            } else if (e.getKey() == null) {
                foundNullKey = true;
                assertEquals("nullKey", e.getValue());
            } else if ("nullValue".equals(e.getKey())) {
                foundNullValue = true;
                assertNull(e.getValue());
            } else {
                fail("Unexpected entry: " + e);
            }
        }
        assertTrue("Should have found entry for k1", foundK1);
        assertTrue("Should have found entry for null key", foundNullKey);
        assertTrue("Should have found entry for null value", foundNullValue);

        // -----------------------------------------------------------------
        // 3. contains() should recognise an equivalent entry (including nulls).
        // -----------------------------------------------------------------
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>(null, "nullKey")));
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>("nullValue", null)));
        assertFalse(entrySet.contains(new AbstractMap.SimpleEntry<>("missing", "value")));

        // -----------------------------------------------------------------
        // 4. remove() via the entrySet should delete the mapping from the map.
        // -----------------------------------------------------------------
        Map.Entry<String, String> toRemove = new AbstractMap.SimpleEntry<>(null, "nullKey");
        assertTrue("Entry set should remove the null‑key mapping", entrySet.remove(toRemove));
        assertNull("Map must no longer contain the null key", map.get(null));
        assertEquals("Size must shrink after removal", 2, entrySet.size());

        // -----------------------------------------------------------------
        // 5. iterator().remove() must also delete the underlying entry.
        // -----------------------------------------------------------------
        Iterator<Map.Entry<String, String>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<String, String> e = it.next();
            if ("nullValue".equals(e.getKey())) {
                it.remove(); // remove the entry with a null value
                break;
            }
        }
        assertNull("Mapping with null value must be gone", map.get("nullValue"));
        assertEquals("Size must be 1 after iterator removal", 1, entrySet.size());

        // -----------------------------------------------------------------
        // 6. clear() must empty the map and the entry set.
        // -----------------------------------------------------------------
        entrySet.clear();
        assertTrue("Map should be empty after clear()", map.isEmpty());
        assertTrue("Entry set should be empty after clear()", entrySet.isEmpty());
    }
}
