package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Set;
import java.util.Iterator;
import java.util.AbstractMap;

public class TTLCache_entrySet_12_SBDTest {

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void testEntrySet() {
        // Create a cache (TTLCache is not generic, so we use the raw type)
        TTLCache cache = new TTLCache();

        // Populate the cache
        cache.put("one", 1);
        cache.put("two", 2);

        // Obtain the entry‑set view (cast to the generic type we need for the test)
        Set<Map.Entry<String, Integer>> entrySet = (Set) cache.entrySet();

        // The entry set must contain exactly the two entries we added
        assertEquals("Entry set size should match number of cached items", 2, entrySet.size());

        // Verify that each entry in the set reflects the underlying cache
        for (Map.Entry<String, Integer> e : entrySet) {
            assertTrue("Cache should contain key from entry set", cache.containsKey(e.getKey()));
            assertEquals("Cache value should match entry value", cache.get(e.getKey()), e.getValue());
        }

        // Remove an entry via the iterator and ensure the cache is updated
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            if ("one".equals(e.getKey())) {
                it.remove();               // remove from the entry set
                break;
            }
        }
        assertFalse("Cache should no longer contain removed key", cache.containsKey("one"));
        assertEquals("Cache size should reflect removal", 1, cache.size());

        // Add a new entry directly to the cache and verify the entry set reflects it
        cache.put("three", 3);
        assertEquals("Entry set should now contain two entries", 2, entrySet.size());

        // The entry set should contain the newly added mapping
        Map.Entry<String, Integer> expected = new AbstractMap.SimpleEntry<>("three", 3);
        assertTrue("Entry set must contain the newly added entry", entrySet.contains(expected));
    }
}
