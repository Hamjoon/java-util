package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_containsValue_10_STest {

    @Test
    public void testContainsValue() {
        // Create a small LRU cache with a capacity of 3 entries
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(3);

        // Populate the cache
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);

        // Positive case – value that is present
        assertTrue("Cache should contain value 2", cache.containsValue(2));

        // Negative case – value that is not present
        assertFalse("Cache should not contain value 4", cache.containsValue(4));

        // Equality vs. identity – a different Integer instance with the same int value
        Integer anotherTwo = Integer.valueOf(2);
        assertTrue("Cache should contain value equal to anotherTwo (value equality)", cache.containsValue(anotherTwo));

        // Null handling – put a null value and verify that containsValue(null) works
        cache.put("nullKey", null);
        assertTrue("Cache should report containing a null value", cache.containsValue(null));

        // Eviction test – add a fourth entry to trigger LRU eviction (capacity is 3)
        cache.put("four", 4);
        // The least-recently-used entry ("one") should have been evicted
        assertFalse("Entry 'one' should have been evicted", cache.containsKey("one"));
        // The value 1 should no longer be present
        assertFalse("Cache should no longer contain value 1 after eviction", cache.containsValue(1));
        // Values that remain should still be reported correctly
        assertTrue("Cache should still contain value 2", cache.containsValue(2));
        assertTrue("Cache should still contain value 3", cache.containsValue(3));
        assertTrue("Cache should still contain value 4", cache.containsValue(4));
    }
}
