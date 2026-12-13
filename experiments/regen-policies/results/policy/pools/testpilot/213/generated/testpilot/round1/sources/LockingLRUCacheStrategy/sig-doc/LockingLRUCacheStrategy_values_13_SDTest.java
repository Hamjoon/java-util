package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.List;
import java.util.ArrayList;

/**
 * Tests the {@code values()} method of {@link LockingLRUCacheStrategy}.
 * The test verifies that the returned collection reflects the LRU order
 * of the cache after a series of puts and gets.
 */
public class LockingLRUCacheStrategy_values_13_SDTest {

    @Test
    public void testValues() {
        // Create a cache with a capacity of 3 entries.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(3);

        // Populate the cache.
        cache.put("a", 1);   // LRU order: a
        cache.put("b", 2);   // LRU order: a, b
        cache.put("c", 3);   // LRU order: a, b, c (a = least recent, c = most recent)

        // Access "a" to make it the most recently used.
        assertEquals(Integer.valueOf(1), cache.get("a")); // LRU order should now be: b, c, a

        // Retrieve the values collection.
        Collection<Integer> values = cache.values();

        // Verify size.
        assertEquals(3, values.size());

        // Convert to a list to check ordering.
        List<Integer> valueList = new ArrayList<>(values);

        // Expected order: values of b, c, a -> 2, 3, 1
        List<Integer> expected = new ArrayList<>();
        expected.add(2);
        expected.add(3);
        expected.add(1);

        assertEquals("Values collection should reflect LRU order (least -> most recent)",
                     expected, valueList);

        // Verify that the collection is a live view: removing an entry from the cache
        // should be reflected in the collection.
        cache.remove("c"); // remove the middle entry

        // After removal, the collection should contain only values of b and a, in that order.
        List<Integer> afterRemoval = new ArrayList<>(cache.values());
        List<Integer> expectedAfterRemoval = new ArrayList<>();
        expectedAfterRemoval.add(2); // b
        expectedAfterRemoval.add(1); // a

        assertEquals("Values collection should reflect removals from the cache",
                     expectedAfterRemoval, afterRemoval);
    }
}
