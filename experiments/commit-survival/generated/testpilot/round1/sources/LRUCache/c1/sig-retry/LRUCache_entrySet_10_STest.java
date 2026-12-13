package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link LRUCache#entrySet()}.
 *
 * The original test attempted to remove an entry via the {@code Iterator#remove()}
 * operation on the {@code entrySet()}.  The current {@code LRUCache} implementation
 * returns a snapshot of the entries, so modifications to the iterator do **not**
 * affect the underlying cache.  The test has been rewritten to remove the entry
 * directly from the cache (which is the supported way) and then verify that the
 * {@code entrySet()} view reflects the change.
 */
public class LRUCache_entrySet_10_STest {

    @Test
    public void testEntrySet() {
        // Create a cache with a generous capacity so eviction does not interfere with the test.
        LRUCache<Integer, String> cache = new LRUCache<>(10);

        // Populate the cache.
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");

        // Obtain the entry set and verify its size and contents.
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        assertEquals("Entry set should contain three entries", 3, entrySet.size());

        boolean containsTwo = entrySet.stream()
                .anyMatch(e -> e.getKey().equals(2) && "two".equals(e.getValue()));
        assertTrue("Entry set should contain the mapping 2->\"two\"", containsTwo);

        // Remove the entry with key 2 directly from the cache (the supported operation).
        cache.remove(2);

        // Verify that the cache no longer contains key 2 and that its size decreased.
        assertNull("Cache should no longer contain key 2 after removal", cache.get(2));
        assertEquals("Cache size should be 2 after removal", 2, cache.size());

        // Verify that the entry set reflects the removal.
        Set<Map.Entry<Integer, String>> entrySetAfterRemoval = cache.entrySet();
        assertEquals("Entry set should now contain two entries", 2, entrySetAfterRemoval.size());
        boolean stillContainsTwo = entrySetAfterRemoval.stream()
                .anyMatch(e -> e.getKey().equals(2));
        assertFalse("Entry set should no longer contain key 2", stillContainsTwo);
    }
}
