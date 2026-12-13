package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link LockingLRUCacheStrategy#entrySet()}.
 */
public class LockingLRUCacheStrategy_entrySet_10_STest {

    @Test
    public void testEntrySet() {
        // Create a cache with a generous capacity so eviction does not interfere with the test.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(10);

        // Populate the cache with three distinct entries.
        cache.put("one",   1);
        cache.put("two",   2);
        cache.put("three", 3);

        // Retrieve the entry set and verify its size and contents.
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();
        assertEquals("Entry set should contain three entries after three puts", 3, entrySet.size());

        // Helper to locate an entry by key.
        java.util.function.Predicate<Map.Entry<String, Integer>> hasKeyAndValue =
                e -> e.getKey().equals("one") && e.getValue().equals(1);
        assertTrue("Entry set must contain the ('one',1) mapping", entrySet.stream().anyMatch(hasKeyAndValue));

        hasKeyAndValue = e -> e.getKey().equals("two") && e.getValue().equals(2);
        assertTrue("Entry set must contain the ('two',2) mapping", entrySet.stream().anyMatch(hasKeyAndValue));

        hasKeyAndValue = e -> e.getKey().equals("three") && e.getValue().equals(3);
        assertTrue("Entry set must contain the ('three',3) mapping", entrySet.stream().anyMatch(hasKeyAndValue));

        // Remove an entry via the cache API and verify that the entry set view reflects the change.
        cache.remove("two");
        Set<Map.Entry<String, Integer>> afterRemoval = cache.entrySet();
        assertEquals("Entry set should shrink after a removal", 2, afterRemoval.size());
        assertFalse("Entry set must no longer contain the ('two',2) mapping",
                afterRemoval.stream().anyMatch(e -> e.getKey().equals("two")));

        // Add a new entry and verify that the entry set view updates accordingly.
        cache.put("four", 4);
        Set<Map.Entry<String, Integer>> afterAdd = cache.entrySet();
        assertEquals("Entry set should grow after a new put", 3, afterAdd.size());
        assertTrue("Entry set must contain the newly added ('four',4) mapping",
                afterAdd.stream().anyMatch(e -> e.getKey().equals("four") && e.getValue().equals(4)));
    }
}
