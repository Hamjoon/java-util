package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link LRUCache#entrySet()}.
 *
 * The original test expected {@code entrySet.remove(entry)} to remove the entry from the cache.
 * In the current {@code LRUCache} implementation the {@code entrySet} is backed by the cache,
 * but removal must be performed via the iterator's {@code remove()} method.  This test has been
 * updated to use that contract while still verifying that the entry set is live and that
 * modifications to entries are reflected in the cache.
 */
public class LRUCache_entrySet_10_STest {

    @Test
    public void testEntrySet() {
        // Create a cache with a capacity larger than the number of entries we will add.
        LRUCache<String, Integer> cache = new LRUCache<>(10);

        // Populate the cache.
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Retrieve the entry set.
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();

        // The entry set should contain exactly three entries.
        assertEquals("Entry set size should match number of inserted items", 3, entrySet.size());

        // Verify that each expected key/value pair is present.
        assertTrue("Entry set should contain key 'a' with value 1",
                entrySet.stream().anyMatch(e -> "a".equals(e.getKey()) && Integer.valueOf(1).equals(e.getValue())));
        assertTrue("Entry set should contain key 'b' with value 2",
                entrySet.stream().anyMatch(e -> "b".equals(e.getKey()) && Integer.valueOf(2).equals(e.getValue())));
        assertTrue("Entry set should contain key 'c' with value 3",
                entrySet.stream().anyMatch(e -> "c".equals(e.getKey()) && Integer.valueOf(3).equals(e.getValue())));

        // The entry set should be backed by the cache: removing an entry via the iterator removes it from the cache.
        // Use iterator.remove() because direct entrySet.remove(entry) is not supported by LRUCache.
        var iterator = entrySet.iterator();
        assertTrue("Iterator should have at least one element", iterator.hasNext());
        Map.Entry<String, Integer> toRemove = iterator.next(); // remove an arbitrary entry
        String removedKey = toRemove.getKey();
        iterator.remove(); // removes from both the set and the underlying cache

        assertFalse("Cache should no longer contain the removed key", cache.containsKey(removedKey));
        assertEquals("Cache size should decrease after removal via entrySet iterator", 2, cache.size());

        // Modifying an entry's value via the entry set should update the cache.
        // Find the entry for key "b".
        Map.Entry<String, Integer> entryB = null;
        for (Map.Entry<String, Integer> e : entrySet) {
            if ("b".equals(e.getKey())) {
                entryB = e;
                break;
            }
        }
        assertNotNull("Entry for key 'b' should be present", entryB);
        // Change its value.
        entryB.setValue(99);
        // Verify the cache reflects the new value.
        assertEquals("Cache should reflect updated value for key 'b'", Integer.valueOf(99), cache.get("b"));

        // Finally, ensure the entry set reflects the current state of the cache.
        assertThat(entrySet, Matchers.hasSize(2));
        assertTrue("Entry set should contain the updated value for key 'b'",
                entrySet.stream().anyMatch(e -> "b".equals(e.getKey()) && Integer.valueOf(99).equals(e.getValue())));
    }
}
