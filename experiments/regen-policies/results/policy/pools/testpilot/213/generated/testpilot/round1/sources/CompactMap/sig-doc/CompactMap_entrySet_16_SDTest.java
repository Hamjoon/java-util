package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Set;
import java.util.Iterator;

public class CompactMap_entrySet_16_SDTest {

    @Test
    public void testEntrySet() {
        // 1. Populate a CompactMap
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);

        // 2. Obtain the entry set and verify its initial size and contents
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();
        assertEquals("Initial entrySet size should match map size", 2, entrySet.size());

        boolean foundA = false, foundB = false;
        for (Map.Entry<String, Integer> e : entrySet) {
            if ("a".equals(e.getKey())) {
                assertEquals(Integer.valueOf(1), e.getValue());
                foundA = true;
            } else if ("b".equals(e.getKey())) {
                assertEquals(Integer.valueOf(2), e.getValue());
                foundB = true;
            }
        }
        assertTrue("Entry for key 'a' must be present", foundA);
        assertTrue("Entry for key 'b' must be present", foundB);

        // 3. Modify the map after the entry set has been obtained and verify the set reflects the change
        map.put("c", 3);
        assertEquals("EntrySet must reflect new entry added to map", 3, entrySet.size());
        assertTrue("EntrySet must contain the newly added entry",
                entrySet.stream().anyMatch(e -> "c".equals(e.getKey()) && Integer.valueOf(3).equals(e.getValue())));

        // 4. Remove an entry via the entrySet iterator and verify both map and set are updated
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            if ("a".equals(e.getKey())) {
                it.remove(); // removes the mapping from the backing map
                break;
            }
        }
        assertFalse("Map must no longer contain key 'a' after removal via entrySet", map.containsKey("a"));
        assertEquals("EntrySet size must decrease after removal", 2, entrySet.size());

        // 5. Change a value through a Map.Entry and verify the map reflects the new value
        for (Map.Entry<String, Integer> e : entrySet) {
            if ("b".equals(e.getKey())) {
                e.setValue(20);
                break;
            }
        }
        assertEquals("Map must reflect the updated value set via entry", Integer.valueOf(20), map.get("b"));
        assertTrue("EntrySet must contain the entry with the updated value",
                entrySet.stream().anyMatch(e -> "b".equals(e.getKey()) && Integer.valueOf(20).equals(e.getValue())));
    }
}
