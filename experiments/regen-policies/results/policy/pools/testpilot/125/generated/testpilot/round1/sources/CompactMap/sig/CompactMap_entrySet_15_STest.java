package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class CompactMap_entrySet_15_STest {

    @Test
    public void testEntrySet() {
        // Create a CompactMap and populate it
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Obtain the entry set
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();

        // The entry set should reflect the map size
        assertEquals("Entry set size should match map size", 3, entrySet.size());

        // Verify that all expected keys and values are present via the entry set
        boolean aFound = false, bFound = false, cFound = false;
        for (Map.Entry<String, Integer> e : entrySet) {
            switch (e.getKey()) {
                case "a":
                    aFound = true;
                    assertEquals(Integer.valueOf(1), e.getValue());
                    break;
                case "b":
                    bFound = true;
                    assertEquals(Integer.valueOf(2), e.getValue());
                    break;
                case "c":
                    cFound = true;
                    assertEquals(Integer.valueOf(3), e.getValue());
                    break;
                default:
                    fail("Unexpected key in entry set: " + e.getKey());
            }
        }
        assertTrue("Key 'a' should be present", aFound);
        assertTrue("Key 'b' should be present", bFound);
        assertTrue("Key 'c' should be present", cFound);

        // Modify a value through the entry and verify the map reflects the change
        for (Map.Entry<String, Integer> e : entrySet) {
            if ("b".equals(e.getKey())) {
                e.setValue(20);
                break;
            }
        }
        assertEquals(Integer.valueOf(20), map.get("b"));
        assertEquals(3, map.size());

        // Remove an entry via the iterator and verify the map updates
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            if ("c".equals(e.getKey())) {
                it.remove(); // should remove the mapping from the map as well
                break;
            }
        }
        assertNull("Key 'c' should have been removed from the map", map.get("c"));
        assertEquals(2, map.size());
        assertEquals(2, entrySet.size());

        // Add a new entry directly to the map and ensure the entry set reflects it
        map.put("d", 4);
        assertEquals(3, map.size());
        assertEquals(3, entrySet.size());
        assertTrue("Entry set should contain newly added key 'd'",
                entrySet.stream().anyMatch(e -> "d".equals(e.getKey()) && Integer.valueOf(4).equals(e.getValue())));
    }
}
