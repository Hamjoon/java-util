package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_containsValue_10_STest {

    @Test
    public void testContainsValue() {
        // -----------------------------------------------------------------
        // 1. Basic containsValue checks (positive, negative, equality)
        // -----------------------------------------------------------------
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);

        // Positive case – value that is present
        assertTrue("Cache should contain value 2", cache.containsValue(2));

        // Negative case – value that is not present
        assertFalse("Cache should not contain value 4", cache.containsValue(4));

        // Equality vs. identity – a different Integer instance with the same int value
        Integer anotherTwo = Integer.valueOf(2);
        assertTrue("Cache should contain value equal to anotherTwo (value equality)",
                cache.containsValue(anotherTwo));

        // -----------------------------------------------------------------
        // 2. Eviction test – add a fourth entry to trigger LRU eviction (capacity is 3)
        // -----------------------------------------------------------------
        cache.put("four", 4);
        // The least‑recently‑used entry ("one") should have been evicted
        assertFalse("Entry 'one' should have been evicted", cache.containsKey("one"));
        // The value 1 should no longer be present
        assertFalse("Cache should no longer contain value 1 after eviction", cache.containsValue(1));
        // Values that remain should still be reported correctly
        assertTrue("Cache should still contain value 2", cache.containsValue(2));
        assertTrue("Cache should still contain value 3", cache.containsValue(3));
        assertTrue("Cache should still contain value 4", cache.containsValue(4));

        // -----------------------------------------------------------------
        // 3. Null handling – use a fresh cache so null insertion does not affect
        //    the eviction test above.
        // -----------------------------------------------------------------
        LockingLRUCacheStrategy<String, Integer> nullCache = new LockingLRUCacheStrategy<>(3);
        nullCache.put("a", 10);
        nullCache.put("b", 20);
        nullCache.put("nullKey", null);
        assertTrue("Cache should report containing a null value", nullCache.containsValue(null));
        // Ensure normal values are still detectable
        assertTrue("Cache should contain value 10", nullCache.containsValue(10));
        assertTrue("Cache should contain value 20", nullCache.containsValue(20));
    }
}
