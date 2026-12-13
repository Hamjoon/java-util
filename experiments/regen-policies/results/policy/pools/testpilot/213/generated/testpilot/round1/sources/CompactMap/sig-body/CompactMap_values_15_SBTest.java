package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CompactMap_values_15_SBTest {

    @Test
    public void testValues() {
        // Create a CompactMap and populate it
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Obtain the values collection
        Collection<Integer> values = map.values();

        // Basic size and content checks
        assertEquals("Initial size should be 3", 3, values.size());
        assertTrue("Values should contain 1", values.contains(1));
        assertTrue("Values should contain 2", values.contains(2));
        assertTrue("Values should contain 3", values.contains(3));

        // Verify iterator yields exactly the map values
        Set<Integer> iterated = new HashSet<>();
        for (Integer v : values) {
            iterated.add(v);
        }
        assertEquals("Iterator should return all map values",
                new HashSet<>(Arrays.asList(1, 2, 3)), iterated);

        // Adding a new entry to the map should be reflected in the values collection
        map.put("d", 4);
        assertEquals("Size should reflect added entry", 4, values.size());
        assertTrue("Values should now contain 4", values.contains(4));

        // Removing an entry from the map should be reflected in the values collection
        map.remove("a");
        assertEquals("Size should reflect removed entry", 3, values.size());
        assertFalse("Values should no longer contain 1", values.contains(1));

        // Clearing the collection should clear the underlying map
        values.clear();
        assertTrue("Map should be empty after clearing values collection", map.isEmpty());
        assertTrue("Values collection should be empty after clear()", values.isEmpty());
    }
}
