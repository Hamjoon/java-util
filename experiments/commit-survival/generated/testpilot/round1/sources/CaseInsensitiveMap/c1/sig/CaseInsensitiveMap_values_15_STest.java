package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;

import java.util.Collection;
import java.util.Iterator;

import static org.junit.Assert.*;

public class CaseInsensitiveMap_values_15_STest {

    @Test
    public void testValues() {
        // Create a case‑insensitive map and populate it with three entries.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("Two", 2);
        map.put("THREE", 3);   // mixed case key

        // Obtain the live values view.
        Collection<Integer> values = map.values();

        // The collection must contain exactly the three values we inserted.
        assertEquals("Values collection size should match map size", 3, values.size());
        assertTrue("Values should contain 1", values.contains(1));
        assertTrue("Values should contain 2", values.contains(2));
        assertTrue("Values should contain 3", values.contains(3));

        // Adding a new entry to the map must be reflected in the values view.
        map.put("four", 4);
        assertEquals("Values collection should reflect added entry", 4, values.size());
        assertTrue("Values should now contain 4", values.contains(4));

        // Removing a value via the iterator must remove the corresponding entry from the map.
        Iterator<Integer> it = values.iterator();
        while (it.hasNext()) {
            Integer v = it.next();
            if (v.equals(2)) {
                it.remove();               // remove the entry whose value is 2
                break;
            }
        }

        // After removal, the map must no longer contain the key that mapped to 2.
        assertFalse("Map should no longer contain key 'Two' (case‑insensitive)", map.containsKey("two"));
        // The values view must also be updated.
        assertEquals("Values collection size should decrease after removal", 3, values.size());
        assertFalse("Values should no longer contain 2", values.contains(2));

        // Finally, clearing the values collection must clear the map.
        values.clear();
        assertTrue("Map should be empty after clearing values view", map.isEmpty());
        assertTrue("Values collection should be empty after clear()", values.isEmpty());
    }
}
