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

        // ---- Order verification (LinkedHashMap preserves insertion order) ----
        List<String> expectedOrder = Arrays.asList("a", "b", "c");
        List<String> actualOrder = new ArrayList<>(fromEntrySet.keySet());
        assertEquals("Entry set should preserve insertion order", expectedOrder, actualOrder);

        // ---- Mutability test: modifying the returned set must NOT affect the cache ----
        // Remove the first entry from the entry set copy
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        assertTrue("Iterator should have at least one element", it.hasNext());
        it.next(); // advance to first entry
        it.remove(); // remove it from the copy

        // The cache should still contain the original entry
        assertEquals("Cache must still contain key 'a' after entrySet modification",
                Integer.valueOf(1), cache.get("a"));
        // The entry set we obtained earlier is now out‑of‑sync, but a fresh call must reflect the unchanged cache
        Set<Map.Entry<String, Integer>> freshEntrySet = cache.entrySet();
        assertEquals("Fresh entry set should still have three entries", 3, freshEntrySet.size());
        assertTrue("Fresh entry set must still contain key 'a'",
                freshEntrySet.stream().anyMatch(e -> "a".equals(e.getKey()) && Integer.valueOf(1).equals(e.getValue())));
    }
}
