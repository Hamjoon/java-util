package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_toString_14_SDUTest {

    @Test
    public void testToString() {
        // Create a cache with a capacity larger than the number of entries we will add.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(10);

        // Verify the string representation of an empty cache.
        assertEquals("{}", cache.toString());

        // Populate the cache.
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);
        // At this point the most‑recently‑used order is: c, b, a

        // Access "a" to make it the most‑recently‑used entry.
        cache.get("a");
        // Expected order now: a, c, b

        String expected = "{a=1, c=3, b=2}";
        assertEquals(expected, cache.toString());
    }
}
