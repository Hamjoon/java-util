package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Map;
import java.util.Iterator;

/**
 * Tests for {@link TTLCache#entrySet()}.
 */
public class TTLCache_entrySet_12_STest {

    @Test
    public void testEntrySet() {
        // Create a TTLCache with a long TTL so entries do not expire during the test.
        TTLCache<String, Integer> cache = new TTLCache<>(10_000L); // 10 seconds TTL

        // Populate the cache.
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);

        // Retrieve the entry set.
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();

        // The entry set should contain exactly three entries.
        assertEquals("Entry set size should match number of inserted items", 3, entrySet.size());

        // Verify that each expected key/value pair is present.
        boolean oneFound = false, twoFound = false, threeFound = false;
        for (Map.Entry<String, Integer> e : entrySet) {
            String k = e.getKey();
            Integer v = e.getValue();
            if ("one".equals(k)) {
                oneFound = v == 1;
            } else if ("two".equals(k)) {
                twoFound = v == 2;
            } else if ("three".equals(k)) {
                threeFound = v == 3;
            }
        }
        assertTrue("Entry set should contain key 'one' with value 1", oneFound);
        assertTrue("Entry set should contain key 'two' with value 2", twoFound);
        assertTrue("Entry set should contain key 'three' with value 3", threeFound);

        // Remove an entry via the iterator and verify the cache reflects the removal.
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            if ("two".equals(e.getKey())) {
                it.remove(); // should remove the mapping from the cache
                break;
            }
        }

        // After removal, the cache must no longer contain the key "two".
        assertFalse("Cache should no longer contain key 'two' after removal via entrySet iterator",
                cache.containsKey("two"));
        // The entry set size should now be 2.
        assertEquals("Entry set size should be reduced after removal", 2, cache.entrySet().size());

        // Finally, clear the cache via the entry set and verify it is empty.
        cache.entrySet().clear();
        assertTrue("Cache should be empty after clearing entrySet", cache.isEmpty());
    }
}
