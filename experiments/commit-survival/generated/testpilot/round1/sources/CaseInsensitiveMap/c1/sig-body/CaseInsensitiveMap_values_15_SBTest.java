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
public class CaseInsensitiveMap_values_15_SBTest {

    @Test
    public void testValues() {
        // Create a case‑insensitive map and populate it with keys that differ only by case.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("TWO", 2);
        map.put("three", 3);

        // Obtain the values view.
        Collection<Integer> values = map.values();

        // The collection should contain exactly the three values, order is not guaranteed.
        assertThat(values, Matchers.containsInAnyOrder(1, 2, 3));
        assertEquals(3, values.size());

        // Updating an existing key (different case) must be reflected in the values view.
        map.put("ONE", 10); // replaces the entry for "One"
        assertTrue(values.contains(10));
        assertFalse(values.contains(1));
        assertEquals(3, values.size()); // size unchanged because we replaced a value

        // Removing a value via the iterator must remove the corresponding entry from the map.
        Iterator<Integer> it = values.iterator();
        while (it.hasNext()) {
            Integer v = it.next();
            if (v.equals(2)) {
                it.remove(); // should remove the entry with key "TWO"
            }
        }

        // Verify that the map no longer contains the key (case‑insensitively) and the values view is updated.
        assertFalse(map.containsKey("two"));
        assertThat(values, Matchers.containsInAnyOrder(10, 3));
        assertEquals(2, values.size());
        assertEquals(2, map.size());
    }
}
