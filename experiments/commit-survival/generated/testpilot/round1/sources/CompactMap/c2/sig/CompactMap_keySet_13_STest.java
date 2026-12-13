package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Arrays;
import java.util.Iterator;

public class CompactMap_keySet_13_STest {

    @Test
    public void testKeySet() {
        // Create a CompactMap and populate it
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Obtain the key set view
        Set<String> keys = map.keySet();

        // Basic assertions on size and contents
        assertEquals("Key set should contain three elements", 3, keys.size());
        assertTrue("Key set should contain all inserted keys",
                keys.containsAll(Arrays.asList("a", "b", "c")));

        // Removing a key via the key set must remove the entry from the map
        assertTrue("Removal via key set should succeed", keys.remove("b"));
        assertFalse("Map should no longer contain key 'b'", map.containsKey("b"));
        assertEquals("Map size should reflect removal", 2, map.size());

        // Adding a new entry to the map must be reflected in the key set
        map.put("d", 4);
        assertTrue("Key set should reflect newly added key", keys.contains("d"));
        assertEquals("Key set size should be updated", 3, keys.size());

        // Removing via iterator on the key set must affect the map
        Iterator<String> it = keys.iterator();
        while (it.hasNext()) {
            String k = it.next();
            if ("a".equals(k)) {
                it.remove();
            }
        }
        assertFalse("Map should no longer contain key 'a' after iterator removal", map.containsKey("a"));
        assertEquals("Map size should reflect iterator removal", 2, map.size());

        // The key set should be unmodifiable for addition operations
        try {
            keys.add("e");
            fail("Adding to the key set should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected behavior
        }
    }
}
