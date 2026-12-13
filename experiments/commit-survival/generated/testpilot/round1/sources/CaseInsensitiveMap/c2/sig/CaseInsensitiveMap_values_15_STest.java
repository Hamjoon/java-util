package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collection;
import java.util.Iterator;

/**
 * Tests for {@link CaseInsensitiveMap#values()}.
 */
public class CaseInsensitiveMap_values_15_STest {

    @Test
    public void testValues() {
        // Create a case‑insensitive map and populate it with several entries.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("two", 2);
        map.put("THREE", 3);

        // Obtain the values collection view.
        Collection<Integer> values = map.values();

        // The collection should contain exactly the three values, order is not guaranteed.
        assertThat(values, Matchers.containsInAnyOrder(1, 2, 3));
        assertEquals(3, values.size());

        // Removing a value via the collection's iterator must remove the corresponding entry from the map.
        Iterator<Integer> it = values.iterator();
        while (it.hasNext()) {
            Integer v = it.next();
            if (v.equals(2)) {
                it.remove(); // removes the entry with key "two"
                break;
            }
        }

        // Verify that the map no longer contains the key (case‑insensitively) and that the collection reflects the change.
        assertFalse(map.containsKey("TWO"));
        assertThat(values, Matchers.containsInAnyOrder(1, 3));
        assertEquals(2, values.size());

        // Adding a new entry to the map must be reflected in the values collection.
        map.put("Four", 4);
        assertThat(values, Matchers.containsInAnyOrder(1, 3, 4));
        assertEquals(3, values.size());

        // Clearing the values collection must clear the map.
        values.clear();
        assertTrue(map.isEmpty());
        assertTrue(values.isEmpty());
    }
}
