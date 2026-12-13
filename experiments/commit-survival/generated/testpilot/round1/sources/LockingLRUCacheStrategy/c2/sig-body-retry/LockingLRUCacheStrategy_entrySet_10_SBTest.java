package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_entrySet_10_SBTest {

    @Test
    public void testEntrySet() {
        // Create a cache with a small capacity (capacity is not critical for this test)
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(5);

        // Populate the cache with three distinct entries
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Retrieve the entry set
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();

        // ---- Basic size and content checks ----
        assertEquals("Entry set should contain exactly three entries", 3, entrySet.size());

        // Build a map from the entry set for easy verification
        Map<String, Integer> fromEntrySet = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> e : entrySet) {
            fromEntrySet.put(e.getKey(), e.getValue());
        }

        // Verify that all expected key/value pairs are present
        assertEquals(Integer.valueOf(1), fromEntrySet.get("a"));
        assertEquals(Integer.valueOf(2), fromEntrySet.get("b"));
        assertEquals(Integer.valueOf(3), fromEntrySet.get("c"));

        // ---- Order verification (LockingLRUCacheStrategy returns entries in LRU order,
        //      most‑recently accessed first) ----
        // After the three puts, the most recent entry is "c", then "b", then "a".
        List<String> expectedOrder = Arrays.asList("c", "b", "a");
        List<String> actualOrder = new ArrayList<>(fromEntrySet.keySet());
        assertEquals("Entry set should reflect LRU order (most recent first)",
                     expectedOrder, actualOrder);

        // ---- Mutability test: modifying a copy of the returned set must NOT affect the cache ----
        // Create a mutable copy of the entry set
        Set<Map.Entry<String, Integer>> entrySetCopy = new HashSet<>(entrySet);
        // Remove an arbitrary element from the copy
        Iterator<Map.Entry<String, Integer>> it = entrySetCopy.iterator();
        assertTrue("Copy should contain at least one element", it.hasNext());
        it.next();
        it.remove(); // this only affects the copy

        // The original cache must still contain all original entries
        assertEquals("Cache must still contain key 'a' after entrySet copy modification",
                     Integer.valueOf(1), cache.get("a"));
        assertEquals("Cache must still contain key 'b' after entrySet copy modification",
                     Integer.valueOf(2), cache.get("b"));
        assertEquals("Cache must still contain key 'c' after entrySet copy modification",
                     Integer.valueOf(3), cache.get("c"));

        // A fresh call to entrySet must reflect the unchanged cache
        Set<Map.Entry<String, Integer>> freshEntrySet = cache.entrySet();
        assertEquals("Fresh entry set should still have three entries", 3, freshEntrySet.size());
        assertTrue("Fresh entry set must still contain key 'a'",
                   freshEntrySet.stream().anyMatch(e -> "a".equals(e.getKey()) && Integer.valueOf(1).equals(e.getValue())));
    }
}
