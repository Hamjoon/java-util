package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collection;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link CompactMap#values()}.
 */
public class CompactMap_values_14_SBTest {

    @Test
    public void testValues() {
        // Create a map and populate it with a few entries
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Obtain the values collection
        Collection<Integer> values = map.values();

        // The collection should contain exactly the values we put in, in any order
        assertThat(values, Matchers.containsInAnyOrder(1, 2, 3));
        assertEquals(3, values.size());

        // Modifying the map should be reflected in the values collection
        map.remove("b");
        assertEquals(2, values.size());
        assertThat(values, Matchers.containsInAnyOrder(1, 3));
        assertFalse(values.contains(2));

        // The iterator should support remove() and affect the underlying map
        Iterator<Integer> it = values.iterator();
        while (it.hasNext()) {
            Integer v = it.next();
            if (v.equals(1)) {
                it.remove(); // remove the entry with value 1
            }
        }
        // After iterator removal, map should no longer contain the key "a"
        assertFalse(map.containsKey("a"));
        assertEquals(1, map.size());
        assertThat(values, Matchers.contains(3));

        // Clearing the values collection must clear the map as well
        values.clear();
        assertTrue(map.isEmpty());
        assertTrue(values.isEmpty());
    }
}
