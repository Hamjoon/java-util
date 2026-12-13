package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.Iterator;
import java.util.Arrays;
import java.util.UnsupportedOperationException;

public class CompactMap_values_14_STest {

    @Test
    public void testValues() {
        // Create an empty CompactMap and verify the values view is empty
        CompactMap<String, Integer> map = new CompactMap<>();
        assertTrue("Map should start empty", map.isEmpty());

        Collection<Integer> emptyValues = map.values();
        assertNotNull("Values collection should never be null", emptyValues);
        assertTrue("Values collection of an empty map should be empty", emptyValues.isEmpty());

        // Populate the map
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Verify the values collection reflects the map contents
        Collection<Integer> values = map.values();
        assertEquals("Values collection size should match map size", 3, values.size());
        assertTrue("Values collection should contain all inserted values",
                values.containsAll(Arrays.asList(1, 2, 3)));

        // Adding a new entry to the map should be reflected in the values view
        map.put("d", 4);
        assertEquals("Values collection should update after map mutation", 4, values.size());
        assertTrue("Values collection should contain the newly added value", values.contains(4));

        // Removing an element via the iterator of the values view should remove the entry from the map
        Iterator<Integer> it = values.iterator();
        while (it.hasNext()) {
            Integer v = it.next();
            if (v.equals(2)) {
                it.remove();
                break;
            }
        }
        assertEquals("Map size should decrease after removal via values iterator", 3, map.size());
        assertFalse("Map should no longer contain the key associated with removed value", map.containsKey("b"));
        assertFalse("Values view should no longer contain the removed value", values.contains(2));

        // The values collection should be unmodifiable for add operations
        try {
            values.add(5);
            fail("Adding to the values collection should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // Expected exception – test passes
        }
    }
}
