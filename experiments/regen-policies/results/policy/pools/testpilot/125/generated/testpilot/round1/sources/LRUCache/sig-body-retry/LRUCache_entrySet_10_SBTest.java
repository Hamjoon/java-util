package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class LRUCache_entrySet_10_SBTest {

    @Test
    public void testEntrySet() {
        // Create a small cache and populate it
        LRUCache<String, Integer> cache = new LRUCache<>(5);
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Retrieve the entry set
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();

        // Basic sanity checks
        assertNotNull("entrySet should not be null", entrySet);
        assertEquals("entrySet should contain three entries", 3, entrySet.size());

        // Verify that each expected key/value pair is present
        assertTrue("entrySet should contain key 'a' with value 1",
                entrySet.stream().anyMatch(e -> "a".equals(e.getKey()) && Integer.valueOf(1).equals(e.getValue())));
        assertTrue("entrySet should contain key 'b' with value 2",
                entrySet.stream().anyMatch(e -> "b".equals(e.getKey()) && Integer.valueOf(2).equals(e.getValue())));
        assertTrue("entrySet should contain key 'c' with value 3",
                entrySet.stream().anyMatch(e -> "c".equals(e.getKey()) && Integer.valueOf(3).equals(e.getValue())));

        // Remove an entry via the entrySet's remove(Object) method
        Map.Entry<String, Integer> entryToRemove = null;
        for (Map.Entry<String, Integer> e : entrySet) {
            if ("b".equals(e.getKey())) {
                entryToRemove = e;
                break;
            }
        }
        assertNotNull("Entry with key 'b' must be found", entryToRemove);
        boolean removed = entrySet.remove(entryToRemove);
        assertTrue("Removing the entry via entrySet should succeed", removed);

        // After removal, the cache must no longer contain the key
        assertNull("Cache should no longer contain key 'b' after removal via entrySet",
                cache.get("b"));
        // The entry set must also be updated
        assertEquals("entrySet should now contain two entries after removal", 2, entrySet.size());

        // Ensure the remaining entries are still correct
        assertTrue("entrySet should still contain key 'a'",
                entrySet.stream().anyMatch(e -> "a".equals(e.getKey())));
        assertTrue("entrySet should still contain key 'c'",
                entrySet.stream().anyMatch(e -> "c".equals(e.getKey())));
    }
}
