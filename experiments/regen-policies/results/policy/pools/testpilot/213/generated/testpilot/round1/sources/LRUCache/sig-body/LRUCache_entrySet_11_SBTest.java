package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Set;
import java.util.Iterator;

public class LRUCache_entrySet_11_SBTest {

    @Test
    public void testEntrySet() {
        // Create a cache with a capacity larger than the number of entries we will add
        LRUCache<Integer, String> cache = new LRUCache<>(5);

        // Populate the cache
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");

        // Obtain the entry set
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();

        // The entry set should contain exactly the three entries we added
        assertEquals("Entry set size should match number of cached items", 3, entrySet.size());

        // Verify each expected entry is present
        assertTrue("Entry for key 1 should be present",
                entrySet.stream().anyMatch(e -> e.getKey().equals(1) && e.getValue().equals("one")));
        assertTrue("Entry for key 2 should be present",
                entrySet.stream().anyMatch(e -> e.getKey().equals(2) && e.getValue().equals("two")));
        assertTrue("Entry for key 3 should be present",
                entrySet.stream().anyMatch(e -> e.getKey().equals(3) && e.getValue().equals("three")));

        // Remove an entry via the iterator of the entry set and verify the cache reflects the removal
        Iterator<Map.Entry<Integer, String>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, String> e = it.next();
            if (e.getKey().equals(2)) {
                it.remove(); // should remove the mapping from the cache as well
                break;
            }
        }
        assertNull("Key 2 should have been removed from the cache", cache.get(2));
        assertEquals("Entry set size should shrink after removal", 2, entrySet.size());

        // Add a new entry to the cache and verify the entry set reflects the change
        cache.put(4, "four");
        assertEquals("Entry set size should grow after adding a new entry", 3, entrySet.size());
        assertTrue("Entry for key 4 should be present after addition",
                entrySet.stream().anyMatch(e -> e.getKey().equals(4) && e.getValue().equals("four")));
    }
}
