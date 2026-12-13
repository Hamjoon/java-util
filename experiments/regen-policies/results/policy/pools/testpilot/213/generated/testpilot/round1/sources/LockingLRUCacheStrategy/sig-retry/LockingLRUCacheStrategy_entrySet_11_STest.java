package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_entrySet_11_STest {

    @Test
    public void testEntrySet() {
        // Create a cache with a small capacity (capacity is not important for this test)
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(3);

        // Populate the cache using the public put method
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);

        // Retrieve the entry set
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();

        // The entry set must contain exactly the three entries we added
        assertEquals("Entry set size should match number of inserted items", 3, entrySet.size());

        // Verify that each expected key/value pair is present
        boolean oneFound = false, twoFound = false, threeFound = false;
        for (Map.Entry<String, Integer> e : entrySet) {
            if ("one".equals(e.getKey())) {
                oneFound = true;
                assertEquals(Integer.valueOf(1), e.getValue());
            } else if ("two".equals(e.getKey())) {
                twoFound = true;
                assertEquals(Integer.valueOf(2), e.getValue());
            } else if ("three".equals(e.getKey())) {
                threeFound = true;
                assertEquals(Integer.valueOf(3), e.getValue());
            }
        }
        assertTrue("Entry for key 'one' must be present", oneFound);
        assertTrue("Entry for key 'two' must be present", twoFound);
        assertTrue("Entry for key 'three' must be present", threeFound);

        // The entry set returned by LockingLRUCacheStrategy is *not* a live view that supports
        // removal of entries directly. Instead, we remove via the cache and verify the entry
        // set reflects the change.
        cache.remove("two");
        assertNull("Key 'two' should have been removed from the cache", cache.get("two"));
        assertEquals("Cache size should reflect removal via cache.remove()", 2, cache.size());

        // Re‑obtain the entry set to see the updated view
        Set<Map.Entry<String, Integer>> updatedEntrySet = cache.entrySet();
        assertFalse("Entry set should no longer contain key 'two'",
                updatedEntrySet.stream().anyMatch(e -> "two".equals(e.getKey())));

        // Adding a new entry via the cache should be reflected in a fresh entry set
        cache.put("four", 4);
        Set<Map.Entry<String, Integer>> afterAddEntrySet = cache.entrySet();
        assertTrue("Entry set should contain newly added key 'four'",
                afterAddEntrySet.stream()
                        .anyMatch(e -> "four".equals(e.getKey()) && Integer.valueOf(4).equals(e.getValue())));
        assertEquals("Cache size should now be 3", 3, cache.size());

        // Finally, verify that the entry set contains exactly the expected keys
        Set<String> keys = afterAddEntrySet.stream()
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());
        assertEquals("Entry set should contain exactly the keys 'one', 'three', 'four'",
                Set.of("one", "three", "four"), keys);
    }
}
