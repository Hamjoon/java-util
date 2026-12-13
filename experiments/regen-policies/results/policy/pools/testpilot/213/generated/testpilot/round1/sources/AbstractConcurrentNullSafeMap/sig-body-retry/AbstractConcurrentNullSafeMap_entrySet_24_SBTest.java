package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.ConcurrentNullSafeMap;   // concrete implementation that exists in the library
import org.junit.Test;

import java.util.AbstractMap;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_entrySet_24_SBTest {

    @Test
    public void testEntrySet() {
        // -----------------------------------------------------------------
        // 1. Build a map that contains normal, null‑key and null‑value entries
        // -----------------------------------------------------------------
        ConcurrentNullSafeMap<String, String> map = new ConcurrentNullSafeMap<>();
        map.put(null, "nullKey");          // null key
        map.put("a", null);                // null value
        map.put("b", "valueB");            // regular entry

        // -----------------------------------------------------------------
        // 2. Obtain the entrySet and verify its size
        // -----------------------------------------------------------------
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        assertEquals("entrySet should contain three entries", 3, entrySet.size());

        // -----------------------------------------------------------------
        // 3. Verify that iteration returns correctly un‑masked keys/values
        // -----------------------------------------------------------------
        Map<String, String> collected = new HashMap<>();
        for (Map.Entry<String, String> e : entrySet) {
            collected.put(e.getKey(), e.getValue());
        }
        // the map contains a null key whose value is "nullKey"
        assertEquals("nullKey", collected.get(null));
        assertTrue(collected.containsKey("a"));
        assertNull(collected.get("a"));
        assertEquals("valueB", collected.get("b"));

        // -----------------------------------------------------------------
        // 4. contains() must recognise an equivalent entry (including nulls)
        // -----------------------------------------------------------------
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>(null, "nullKey")));
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>("a", null)));
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>("b", "valueB")));
        assertFalse(entrySet.contains(new AbstractMap.SimpleEntry<>("c", "doesNotExist")));

        // -----------------------------------------------------------------
        // 5. remove() must delete the matching entry from the underlying map
        // -----------------------------------------------------------------
        boolean removed = entrySet.remove(new AbstractMap.SimpleEntry<>("a", null));
        assertTrue("remove should succeed for entry (\"a\",null)", removed);
        assertFalse("Map should no longer contain key \"a\"", map.containsKey("a"));
        assertEquals("Size should shrink after removal", 2, entrySet.size());

        // -----------------------------------------------------------------
        // 6. setValue() on an entry returned by the iterator must update the map
        // -----------------------------------------------------------------
        Iterator<Map.Entry<String, String>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<String, String> e = it.next();
            if ("b".equals(e.getKey())) {
                String old = e.setValue("newB");
                assertEquals("old value should be returned by setValue", "valueB", old);
                break;
            }
        }
        assertEquals("newB", map.get("b"));
        assertEquals("Size must stay unchanged after setValue", 2, entrySet.size());

        // -----------------------------------------------------------------
        // 7. clear() must empty both the entrySet view and the underlying map
        // -----------------------------------------------------------------
        entrySet.clear();
        assertTrue("Map should be empty after clear()", map.isEmpty());
        assertTrue("EntrySet view should be empty after clear()", entrySet.isEmpty());
    }
}
