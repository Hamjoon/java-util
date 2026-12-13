package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class LRUCache_entrySet_10_STest {

    @Test
    public void testEntrySet() {
        // Create a small LRU cache (capacity 3) using the locking strategy.
        LRUCache<Integer, String> cache = new LRUCache<>(3, new LockingLRUCacheStrategy<Integer, String>());

        // Populate the cache.
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");

        // Verify entrySet size matches the number of inserted elements.
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        assertEquals("Entry set should contain three entries", 3, entrySet.size());

        // Verify that each expected key/value pair is present in the entry set.
        boolean hasOne = false, hasTwo = false, hasThree = false;
        for (Map.Entry<Integer, String> e : entrySet) {
            if (e.getKey() == 1 && "one".equals(e.getValue())) hasOne = true;
            if (e.getKey() == 2 && "two".equals(e.getValue())) hasTwo = true;
            if (e.getKey() == 3 && "three".equals(e.getValue())) hasThree = true;
        }
        assertTrue("Entry set should contain (1, \"one\")", hasOne);
        assertTrue("Entry set should contain (2, \"two\")", hasTwo);
        assertTrue("Entry set should contain (3, \"three\")", hasThree);

        // Remove one entry via the iterator of the entry set.
        Iterator<Map.Entry<Integer, String>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, String> e = it.next();
            if (e.getKey() == 2) {
                it.remove(); // should remove the mapping from the cache as well
                break;
            }
        }

        // After removal, the cache and its entry set should reflect the change.
        assertEquals("Cache size should be reduced after removal", 2, cache.size());
        assertNull("Key 2 should no longer be present", cache.get(2));

        // The remaining entry set should no longer contain the removed entry.
        Set<Map.Entry<Integer, String>> afterRemoval = cache.entrySet();
        assertEquals("Entry set size should be 2 after removal", 2, afterRemoval.size());
        for (Map.Entry<Integer, String> e : afterRemoval) {
            assertNotEquals("Removed key should not be present", Integer.valueOf(2), e.getKey());
        }
    }
}
