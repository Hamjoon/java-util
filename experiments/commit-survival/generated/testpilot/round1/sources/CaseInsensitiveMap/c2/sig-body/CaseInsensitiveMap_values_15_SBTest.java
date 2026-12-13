package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collection;

/**
 * Tests for {@link CaseInsensitiveMap#values()}.
 */
public class CaseInsensitiveMap_values_15_SBTest {

    @Test
    public void testValues() {
        // Create a case‑insensitive map and populate it with a few entries.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("TWO", 2);
        map.put("three", 3);

        // Obtain the values collection.
        Collection<Integer> values = map.values();

        // The collection should contain exactly the three values we inserted.
        assertEquals("Unexpected number of values", 3, values.size());
        assertThat("Values collection does not contain the expected elements",
                values, Matchers.containsInAnyOrder(1, 2, 3));

        // Removing a value from the collection must remove the corresponding entry from the map.
        boolean removed = values.remove(2);
        assertTrue("Failed to remove value 2 from the values collection", removed);
        assertFalse("Map still contains key \"two\" after value removal", map.containsKey("two"));
        assertEquals("Values collection size should be 2 after removal", 2, values.size());

        // Adding a new entry to the map must be reflected in the values collection.
        map.put("FOUR", 4);
        assertTrue("Values collection does not reflect newly added value 4", values.contains(4));
        assertEquals("Values collection size should be 3 after adding a new entry", 3, values.size());

        // Verify that the values collection is a live view: clearing it empties the map.
        values.clear();
        assertTrue("Map should be empty after clearing the values collection", map.isEmpty());
        assertTrue("Values collection should be empty after clear()", values.isEmpty());
    }
}
