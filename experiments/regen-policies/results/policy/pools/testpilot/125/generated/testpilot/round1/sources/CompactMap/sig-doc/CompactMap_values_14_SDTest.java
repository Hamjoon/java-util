package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Collection;
import java.util.Iterator;

public class CompactMap_values_14_SDTest {

    @Test
    public void testValues() {
        // Arrange: create a CompactMap and populate it
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Act: obtain the values collection view
        Collection<Integer> values = map.values();

        // Assert: collection reflects the map contents
        assertEquals("Initial size of values collection", 3, values.size());
        assertThat("Values collection contains all map values",
                values, Matchers.containsInAnyOrder(1, 2, 3));

        // Remove an element via the collection's iterator and verify map updates
        Iterator<Integer> it = values.iterator();
        while (it.hasNext()) {
            if (it.next().equals(2)) {
                it.remove(); // should remove the entry "b" -> 2 from the map
                break;
            }
        }
        assertEquals("Map size after removal via values iterator", 2, map.size());
        assertFalse("Map no longer contains removed value", map.containsValue(2));
        assertEquals("Values collection size after removal", 2, values.size());

        // Verify that the collection does not support add operations
        try {
            values.add(4);
            fail("Adding to the values collection should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected behavior
        }

        // Modify the map directly and ensure the collection view reflects the change
        map.put("d", 4);
        assertEquals("Values collection size after adding new entry to map", 3, values.size());
        assertTrue("Values collection reflects newly added value", values.contains(4));
    }
}
