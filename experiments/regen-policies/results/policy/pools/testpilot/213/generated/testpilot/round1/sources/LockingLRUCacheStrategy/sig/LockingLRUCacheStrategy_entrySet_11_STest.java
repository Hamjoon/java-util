package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import java.util.Map;
import java.util.Set;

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

        // The entry set should be backed by the cache – removing an entry from the set removes it from the cache
        entrySet.removeIf(entry -> "two".equals(entry.getKey()));
        assertNull("Key 'two' should have been removed from the cache", cache.get("two"));
        assertEquals("Cache size should reflect removal via entrySet", 2, cache.size());

        // Adding a new entry via the cache should be reflected in the entry set
        cache.put("four", 4);
        assertTrue("Entry set should contain newly added key 'four'",
                entrySet.stream().anyMatch(e -> "four".equals(e.getKey()) && Integer.valueOf(4).equals(e.getValue())));
        assertEquals("Cache size should now be 3", 3, cache.size());
    }
}
