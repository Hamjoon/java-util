package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code equals(Object)} implementation of {@link ThreadedLRUCacheStrategy}.
 * The method should return {@code true} when the argument is a {@link Map}
 * with an identical {@code entrySet()}, and {@code false} otherwise.
 */
public class ThreadedLRUCacheStrategy_equals_13_SBTest {

    @Test
    public void testEquals() {
        // Create a ThreadedLRUCacheStrategy instance and populate it.
        // The constructor used here matches the public API of the class (int maxSize).
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(5);
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);

        // 1. Equality with itself (reference equality shortcut).
        assertTrue("Cache should be equal to itself", cache.equals(cache));

        // 2. Equality with a regular Map that has the same entries.
        Map<String, Integer> sameEntries = new HashMap<>();
        sameEntries.put("one", 1);
        sameEntries.put("two", 2);
        sameEntries.put("three", 3);
        assertTrue("Cache should be equal to a Map with identical entrySet()", cache.equals(sameEntries));

        // 3. Inequality with a Map that differs in one entry.
        Map<String, Integer> differentEntries = new HashMap<>();
        differentEntries.put("one", 1);
        differentEntries.put("two", 2);
        // 'three' is missing, and an extra entry is added.
        differentEntries.put("four", 4);
        assertFalse("Cache should not be equal to a Map with a different entrySet()", cache.equals(differentEntries));

        // 4. Inequality with a non‑Map object.
        Object notAMap = "I am not a map";
        assertFalse("Cache should not be equal to an object that is not a Map", cache.equals(notAMap));

        // 5. Inequality with a Map that has the same keys but different values.
        Map<String, Integer> sameKeysDifferentValues = new HashMap<>();
        sameKeysDifferentValues.put("one", 10);
        sameKeysDifferentValues.put("two", 20);
        sameKeysDifferentValues.put("three", 30);
        assertFalse("Cache should not be equal when values differ", cache.equals(sameKeysDifferentValues));
    }
}
