package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Iterator;
import java.util.Arrays;

public class CompactMap_keySet_14_STest {

    @Test
    public void testKeySet() {
        // Create a CompactMap and populate it
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Obtain the key set
        Set<String> keys = map.keySet();

        // Basic non‑null and size checks
        assertNotNull("keySet should not be null", keys);
        assertEquals("keySet size should match map size", 3, keys.size());

        // Verify that all expected keys are present
        assertTrue("keySet should contain all inserted keys",
                keys.containsAll(Arrays.asList("a", "b", "c")));

        // Remove a key via the iterator and ensure the map reflects the change
        Iterator<String> it = keys.iterator();
        while (it.hasNext()) {
            if ("b".equals(it.next())) {
                it.remove();
                break;
            }
        }
        assertFalse("Map should no longer contain key 'b' after iterator removal", map.containsKey("b"));
        assertEquals("keySet size should decrease after removal", 2, keys.size());

        // Add a new entry to the map after keySet was obtained and verify the keySet sees it
        map.put("d", 4);
        assertTrue("keySet should reflect newly added key 'd'", keys.contains("d"));
        assertEquals("keySet size should reflect new entry", 3, keys.size());

        // Remove a key directly via keySet.remove and verify map updates
        boolean removed = keys.remove("a");
        assertTrue("keySet.remove should return true for existing key", removed);
        assertFalse("Map should no longer contain key 'a' after keySet.remove", map.containsKey("a"));
        assertEquals("keySet size should reflect removal via remove()", 2, keys.size());
    }
}
