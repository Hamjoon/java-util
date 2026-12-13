package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Iterator;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link CompactMap#entrySet()}.
 */
public class CompactMap_entrySet_15_SDTest {

    @Test
    public void testEntrySet() {
        // Create a CompactMap and populate it
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Obtain the entry set view
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();

        // Basic non‑null and size checks
        assertNotNull("entrySet should not be null", entrySet);
        assertEquals("entrySet size should match map size", 3, entrySet.size());

        // Verify that the set contains the expected entries
        assertTrue(entrySet.contains(map.entrySet().iterator().next()));
        assertThat(entrySet, Matchers.hasItems(
                Matchers.<Map.Entry<String, Integer>>hasProperty("key", Matchers.is("one")),
                Matchers.<Map.Entry<String, Integer>>hasProperty("key", Matchers.is("two")),
                Matchers.<Map.Entry<String, Integer>>hasProperty("key", Matchers.is("three"))
        ));

        // Modify the underlying map and ensure the entry set reflects the change
        map.put("four", 4);
        assertEquals("entrySet should reflect added entry", 4, entrySet.size());
        assertTrue(entrySet.stream().anyMatch(e -> e.getKey().equals("four") && e.getValue() == 4));

        // Remove an entry via the entry set iterator and verify map updates
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            if ("two".equals(e.getKey())) {
                it.remove(); // remove entry "two" from the set
                break;
            }
        }
        assertEquals("Map should no longer contain key \"two\" after removal via entrySet", null, map.get("two"));
        assertEquals("entrySet size should decrease after removal", 3, entrySet.size());

        // Use setValue on an entry and verify the map reflects the new value
        for (Map.Entry<String, Integer> e : entrySet) {
            if ("three".equals(e.getKey())) {
                e.setValue(33);
                break;
            }
        }
        assertEquals("Map should reflect updated value for key \"three\"", Integer.valueOf(33), map.get("three"));
        // Also verify the entry set view sees the updated value
        boolean foundUpdated = entrySet.stream()
                .anyMatch(e -> "three".equals(e.getKey()) && e.getValue() == 33);
        assertTrue("entrySet should see the updated value for key \"three\"", foundUpdated);
    }
}
