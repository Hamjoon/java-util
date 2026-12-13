package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Collection;
import java.util.Iterator;

public class CompactMap_values_14_SBDTest {

    @Test
    public void testValues() {
        // Create a CompactMap and populate it
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Obtain the values collection view
        Collection<Integer> values = map.values();

        // 1. The collection size must reflect the map size
        assertEquals(3, values.size());

        // 2. The collection must contain all values that were put into the map
        assertTrue(values.contains(1));
        assertTrue(values.contains(2));
        assertTrue(values.contains(3));

        // 3. Adding a new entry to the map must be reflected in the collection
        map.put("four", 4);
        assertEquals(4, values.size());
        assertTrue(values.contains(4));

        // 4. Removing a value via the collection's iterator must remove the entry from the map
        Iterator<Integer> it = values.iterator();
        while (it.hasNext()) {
            Integer v = it.next();
            if (v.equals(2)) {
                it.remove(); // should remove the key "two" from the map
                break;
            }
        }
        assertEquals(3, values.size());
        assertFalse(values.contains(2));
        assertFalse(map.containsKey("two"));
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(3), map.get("three"));
        assertEquals(Integer.valueOf(4), map.get("four"));

        // 5. Clearing the collection must clear the underlying map
        values.clear();
        assertTrue(values.isEmpty());
        assertTrue(map.isEmpty());
    }
}
