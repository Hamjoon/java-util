package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Collection;
import java.util.Iterator;

public class CompactMap_values_15_SDTest {

    @Test
    public void testValues() {
        // Create a CompactMap and populate it
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Obtain the values collection view
        Collection<Integer> values = map.values();

        // The collection should contain exactly the inserted values
        assertThat(values, Matchers.containsInAnyOrder(1, 2, 3));
        assertEquals(3, values.size());

        // Adding a new entry to the map must be reflected in the values collection
        map.put("d", 4);
        assertTrue(values.contains(4));
        assertEquals(4, values.size());

        // Removing an entry from the map must be reflected in the values collection
        map.remove("b");
        assertFalse(values.contains(2));
        assertEquals(3, values.size());

        // Removing a value via the collection's iterator must remove the corresponding map entry
        Iterator<Integer> it = values.iterator();
        while (it.hasNext()) {
            Integer v = it.next();
            if (v.equals(3)) {
                it.remove(); // should remove key "c"
                break;
            }
        }
        assertFalse(map.containsKey("c"));
        assertEquals(2, map.size());
        assertFalse(values.contains(3));
        assertEquals(2, values.size());

        // The values collection must be unmodifiable for add operations
        try {
            values.add(5);
            fail("Expected UnsupportedOperationException when adding to values collection");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }
}
