package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Set;
import java.util.Iterator;
import java.util.AbstractMap;

public class CompactMap_entrySet_15_STest {

    @Test
    public void testEntrySet() {
        // Create a CompactMap and populate it
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Retrieve the entry set
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();

        // Verify size matches the map size
        assertEquals(3, entrySet.size());

        // Verify that the entry set contains a known entry
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>("b", 2)));

        // Remove an entry via the iterator and verify the map reflects the change
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            if ("a".equals(e.getKey())) {
                it.remove();
            }
        }
        assertFalse(map.containsKey("a"));
        assertEquals(2, map.size());
        assertEquals(2, entrySet.size());

        // Modify a value through the entry and verify the map updates
        Map.Entry<String, Integer> entryB = null;
        for (Map.Entry<String, Integer> e : entrySet) {
            if ("b".equals(e.getKey())) {
                entryB = e;
                break;
            }
        }
        assertNotNull("Entry for key 'b' should exist", entryB);
        entryB.setValue(20);
        assertEquals(Integer.valueOf(20), map.get("b"));
        assertEquals(Integer.valueOf(20), entryB.getValue());

        // Verify that adding a new entry to the entry set is not supported
        try {
            entrySet.add(new AbstractMap.SimpleEntry<>("d", 4));
            fail("Adding to entrySet should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }
    }
}
