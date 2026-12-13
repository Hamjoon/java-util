package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import java.util.Iterator;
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

        // Verify the cache reports the correct size
        assertEquals(3, cache.size());

        // Retrieve the entry set
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();

        // The entry set should contain exactly the three entries we added
        assertEquals(3, entrySet.size());

        // Verify that each expected key/value pair is present
        boolean oneFound = false, twoFound = false, threeFound = false;
        for (Map.Entry<String, Integer> e : entrySet) {
            String k = e.getKey();
            Integer v = e.getValue();
            if ("one".equals(k) && Integer.valueOf(1).equals(v)) oneFound = true;
            if ("two".equals(k) && Integer.valueOf(2).equals(v)) twoFound = true;
            if ("three".equals(k) && Integer.valueOf(3).equals(v)) threeFound = true;
        }
        assertTrue(oneFound);
        assertTrue(twoFound);
        assertTrue(threeFound);

        // Modify the returned set (remove one entry) and ensure it does NOT affect the cache
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        if (it.hasNext()) {
            it.next();
            it.remove(); // removal affects only the snapshot copy
        }

        // The modified snapshot should now have size 2
        assertEquals(2, entrySet.size());

        // The cache itself should still report the original size of 3
        assertEquals(3, cache.size());

        // A fresh call to entrySet should again contain all three entries
        Set<Map.Entry<String, Integer>> freshEntrySet = cache.entrySet();
        assertEquals(3, freshEntrySet.size());
    }
}
