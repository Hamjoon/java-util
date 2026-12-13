package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Iterator;
import java.util.Arrays;

public class CompactMap_keySet_13_STest {

    @Test
    public void testKeySet() {
        // Create a CompactMap and populate it
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Obtain the key set view
        Set<String> keySet = map.keySet();

        // Verify size and contents
        assertEquals(3, keySet.size());
        assertTrue(keySet.contains("a"));
        assertTrue(keySet.containsAll(Arrays.asList("a", "b", "c")));

        // Remove a key via the set and verify the map reflects the change
        assertTrue(keySet.remove("b"));
        assertFalse(map.containsKey("b"));
        assertEquals(2, keySet.size());

        // Add a new entry via the map and verify the set reflects the change
        map.put("d", 4);
        assertTrue(keySet.contains("d"));
        assertEquals(3, keySet.size());

        // Remove a key using the iterator's remove method
        Iterator<String> it = keySet.iterator();
        while (it.hasNext()) {
            String k = it.next();
            if ("a".equals(k)) {
                it.remove();
            }
        }
        assertFalse(map.containsKey("a"));
        assertEquals(2, keySet.size());

        // Clear the set and verify the map is empty
        keySet.clear();
        assertTrue(map.isEmpty());
        assertTrue(keySet.isEmpty());
    }
}
