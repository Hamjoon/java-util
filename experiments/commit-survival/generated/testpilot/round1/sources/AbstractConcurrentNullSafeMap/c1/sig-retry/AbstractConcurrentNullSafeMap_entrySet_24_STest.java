package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.AbstractMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#entrySet()}.
 */
public class AbstractConcurrentNullSafeMap_entrySet_24_STest {

    @Test
    public void testEntrySet() {
        // Create a concrete instance of the abstract class using an anonymous subclass.
        // The abstract class requires a backing ConcurrentMap, so we provide a
        // ConcurrentHashMap instance.
        AbstractConcurrentNullSafeMap<String, Integer> map =
                new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<String, Integer>()) {};

        // Populate the map.
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);

        // Retrieve the entry set.
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();

        // Basic size check.
        assertEquals("Entry set size should match map size", 3, entrySet.size());

        // Verify that the entry set contains the expected entries.
        assertTrue("Entry set should contain entry (alpha,1)",
                entrySet.contains(new AbstractMap.SimpleEntry<>("alpha", 1)));
        assertTrue("Entry set should contain entry (beta,2)",
                entrySet.contains(new AbstractMap.SimpleEntry<>("beta", 2)));
        assertTrue("Entry set should contain entry (gamma,3)",
                entrySet.contains(new AbstractMap.SimpleEntry<>("gamma", 3)));

        // Modify an entry via the entry set and verify the map reflects the change.
        for (Map.Entry<String, Integer> e : entrySet) {
            if ("beta".equals(e.getKey())) {
                e.setValue(20);
                break;
            }
        }
        assertEquals("Map should reflect updated value for key 'beta'",
                Integer.valueOf(20), map.get("beta"));

        // Remove an entry via the entry set and verify the map no longer contains it.
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            if ("gamma".equals(e.getKey())) {
                it.remove(); // remove via iterator
                break;
            }
        }
        assertFalse("Map should no longer contain key 'gamma' after removal via entrySet",
                map.containsKey("gamma"));
        assertEquals("Entry set size should be reduced after removal", 2, entrySet.size());

        // Ensure the entry set is backed by the map: adding a new entry directly to the map appears in the entry set.
        map.put("delta", 4);
        assertTrue("Newly added entry should appear in entrySet",
                entrySet.contains(new AbstractMap.SimpleEntry<>("delta", 4)));
        assertEquals("Entry set size should reflect new entry", 3, entrySet.size());
    }
}
