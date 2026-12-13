package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.Set;
import java.util.Iterator;
import java.util.HashSet;
import java.util.HashMap;

/**
 * Tests for {@link TrackingMap#entrySet()}.
 */
public class TrackingMap_entrySet_15_STest {

    @Test
    public void testEntrySet() {
        // Create a TrackingMap and populate it
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);

        // Obtain the entry set view
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();

        // The entry set should reflect the current map size
        assertEquals("Entry set size should match map size", 3, entrySet.size());

        // Verify that the entry set contains exactly the expected keys and values
        Set<String> keys = new HashSet<>();
        Set<Integer> values = new HashSet<>();
        for (Map.Entry<String, Integer> e : entrySet) {
            keys.add(e.getKey());
            values.add(e.getValue());
        }
        assertThat(keys, Matchers.containsInAnyOrder("alpha", "beta", "gamma"));
        assertThat(values, Matchers.containsInAnyOrder(1, 2, 3));

        // Remove an entry via the iterator of the entry set
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            if ("beta".equals(e.getKey())) {
                it.remove(); // should remove the mapping from the map as well
                break;
            }
        }

        // After removal, both the map and the entry set should have size 2
        assertEquals("Map size after removal via entrySet iterator", 2, map.size());
        assertEquals("Entry set size after removal via iterator", 2, entrySet.size());
        assertFalse("Map should no longer contain key 'beta'", map.containsKey("beta"));
        assertFalse("Entry set should no longer contain key 'beta'",
                entrySet.stream().anyMatch(e -> "beta".equals(e.getKey())));

        // Add a new entry directly to the map and verify the entry set reflects it
        map.put("delta", 4);
        assertEquals("Map size after adding new entry", 3, map.size());
        assertEquals("Entry set size after map addition", 3, entrySet.size());
        assertTrue("Entry set should contain the newly added key",
                entrySet.stream().anyMatch(e -> "delta".equals(e.getKey()) && e.getValue() == 4));
    }
}
