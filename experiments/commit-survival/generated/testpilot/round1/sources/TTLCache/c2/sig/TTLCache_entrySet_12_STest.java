package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Set;
import java.util.Iterator;
import java.util.AbstractMap;

/**
 * Tests for {@link TTLCache#entrySet()}.
 */
public class TTLCache_entrySet_12_STest {

    @Test
    public void testEntrySet() {
        // Create a TTLCache with a long TTL so entries do not expire during the test
        TTLCache<String, Integer> cache = new TTLCache<>(10_000L);
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);

        // Obtain the entry set view
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();

        // The set should contain exactly the three entries we added
        assertEquals("Entry set size should match number of cached items", 3, entrySet.size());

        // Verify that the set contains a known entry (using a SimpleEntry for equality)
        assertTrue("Entry set should contain key 'two' with value 2",
                entrySet.contains(new AbstractMap.SimpleEntry<>("two", 2)));

        // Iterate over the set and collect keys to ensure iteration works
        Set<String> keysSeen = new java.util.HashSet<>();
        for (Map.Entry<String, Integer> e : entrySet) {
            keysSeen.add(e.getKey());
        }
        assertTrue("All keys should be seen during iteration", keysSeen.containsAll(java.util.Arrays.asList("one", "two", "three")));

        // Modify the value of an entry via the entry set and verify the cache reflects the change
        for (Map.Entry<String, Integer> e : entrySet) {
            if ("three".equals(e.getKey())) {
                e.setValue(33);
                break;
            }
        }
        assertEquals("Cache should reflect updated value for key 'three'", Integer.valueOf(33), cache.get("three"));

        // Remove an entry using the iterator's remove method and verify the cache updates
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            if ("one".equals(e.getKey())) {
                it.remove();
                break;
            }
        }
        assertFalse("Cache should no longer contain key 'one' after removal via entrySet iterator", cache.containsKey("one"));
        assertEquals("Cache size should be reduced after removal", 2, cache.size());

        // Finally, ensure that the entry set view stays in sync after removals
        assertFalse("Entry set should no longer contain the removed entry", entrySet.stream()
                .anyMatch(entry -> "one".equals(entry.getKey())));
        assertEquals("Entry set size should now be 2", 2, entrySet.size());
    }
}
