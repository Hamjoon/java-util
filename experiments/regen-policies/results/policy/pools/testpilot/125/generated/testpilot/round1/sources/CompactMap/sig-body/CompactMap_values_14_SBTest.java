package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

/**
 * Tests the {@code values()} view returned by {@link CompactMap}.
 */
public class CompactMap_values_14_SBTest {

    @Test
    public void testValues() {
        // Create a map and populate it
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Obtain the values collection
        Collection<Integer> values = map.values();

        // 1. Size must reflect the map size
        assertEquals("Values size should match map size", 3, values.size());

        // 2. The collection must contain all values (order is not guaranteed)
        assertTrue(values.contains(1));
        assertTrue(values.contains(2));
        assertTrue(values.contains(3));

        // 3. Iterator must traverse exactly the same elements
        Iterator<Integer> it = values.iterator();
        List<Integer> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }
        assertThat("Iterator should return all map values",
                iterated, Matchers.containsInAnyOrder(1, 2, 3));

        // 4. Clearing the values collection must clear the underlying map
        values.clear();
        assertTrue("Map should be empty after clearing values view", map.isEmpty());
        assertTrue("Values collection should be empty after clear()", values.isEmpty());

        // 5. Adding a new entry after clear must be reflected in the values view
        map.put("four", 4);
        assertEquals("Values size should be 1 after adding a new entry", 1, values.size());
        assertTrue("Values view should contain the newly added value", values.contains(4));
    }
}
