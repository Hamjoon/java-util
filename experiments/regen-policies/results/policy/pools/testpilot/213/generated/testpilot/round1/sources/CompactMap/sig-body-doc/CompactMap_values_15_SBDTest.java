package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.Iterator;
import java.util.Arrays;

public class CompactMap_values_15_SBDTest {

    @Test
    public void testValues() {
        // Create a CompactMap and populate it
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Obtain the values collection view
        Collection<Integer> values = map.values();

        // Initial size and contents
        assertEquals("Initial size should be 3", 3, values.size());
        assertTrue("Values should contain 1,2,3", values.containsAll(Arrays.asList(1, 2, 3)));

        // Changes to the map must be reflected in the collection view
        map.put("d", 4);
        assertEquals("Size should reflect added entry", 4, values.size());
        assertTrue("Values should now contain 4", values.contains(4));

        // Removing an element via the collection's iterator must remove the mapping from the map
        Iterator<Integer> it = values.iterator();
        while (it.hasNext()) {
            Integer v = it.next();
            if (v.equals(2)) {
                it.remove(); // should remove key "b"
            }
        }
        assertFalse("Map should no longer contain key 'b'", map.containsKey("b"));
        assertEquals("Map size after iterator removal", 3, map.size());
        assertEquals("Values size after iterator removal", 3, values.size());
        assertFalse("Values should no longer contain 2", values.contains(2));

        // Clearing the collection view must clear the underlying map
        values.clear();
        assertTrue("Map should be empty after clearing values view", map.isEmpty());
        assertTrue("Values collection should be empty after clear", values.isEmpty());
    }
}
