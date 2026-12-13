package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_entrySet_10_SBTest {

    @Test
    public void testEntrySet() {
        // Create a cache with a capacity larger than the number of test entries
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(10);

        // Populate the cache
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);

        // Retrieve the entry set
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();

        // Basic sanity checks
        assertNotNull("entrySet should not be null", entrySet);
        assertEquals("entrySet should contain exactly three entries", 3, entrySet.size());

        // Verify that each expected key/value pair is present
        boolean oneFound = false, twoFound = false, threeFound = false;
        for (Map.Entry<String, Integer> e : entrySet) {
            String k = e.getKey();
            Integer v = e.getValue();
            if ("one".equals(k)) {
                oneFound = v != null && v == 1;
            } else if ("two".equals(k)) {
                twoFound = v != null && v == 2;
            } else if ("three".equals(k)) {
                threeFound = v != null && v == 3;
            }
        }
        assertTrue("Entry for key 'one' with value 1 should be present", oneFound);
        assertTrue("Entry for key 'two' with value 2 should be present", twoFound);
        assertTrue("Entry for key 'three' with value 3 should be present", threeFound);

        // Modifying the returned set must NOT affect the cache (the implementation returns a copy)
        entrySet.removeIf(e -> "two".equals(e.getKey()));
        assertEquals("Cache size must remain unchanged after mutating the returned set", 3, cache.size());

        // Ensure the cache still returns the removed entry via its own API
        assertEquals("Value for key 'two' should still be present in the cache", Integer.valueOf(2), cache.get("two"));
    }
}
