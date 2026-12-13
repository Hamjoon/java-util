package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.Iterator;

public class CompactMap_values_14_STest {

    @Test
    public void testValues() {
        // Create a CompactMap and populate it
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Obtain the values view
        Collection<Integer> values = map.values();

        // Basic assertions on the view
        assertNotNull("values() should not return null", values);
        assertEquals("Initial size of values collection", 3, values.size());
        assertTrue("Values should contain 1", values.contains(1));
        assertTrue("Values should contain 2", values.contains(2));
        assertTrue("Values should contain 3", values.contains(3));

        // Removing an entry from the map should be reflected in the values view
        map.remove("b");
        assertEquals("Size after removing key 'b'", 2, values.size());
        assertFalse("Values should no longer contain 2", values.contains(2));

        // Adding a new entry should be reflected as well
        map.put("d", 4);
        assertEquals("Size after adding key 'd'", 3, values.size());
        assertTrue("Values should now contain 4", values.contains(4));

        // Removing via the iterator of the values view should affect the map
        Iterator<Integer> it = values.iterator();
        while (it.hasNext()) {
            Integer v = it.next();
            if (v.equals(1)) {
                it.remove(); // removes the entry with value 1 (key "a")
                break;
            }
        }
        assertEquals("Size after iterator.remove()", 2, values.size());
        assertFalse("Map should no longer contain key 'a'", map.containsKey("a"));
        assertFalse("Values should no longer contain 1", values.contains(1));
    }
}
