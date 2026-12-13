package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_clear_7_SBUTest {

    @Test
    public void testClear() throws Exception {
        // Create a cache strategy instance (default constructor is used; if a capacity‑based
        // constructor exists the default one will still work for the purpose of this test).
        ThreadedLRUCacheStrategy<String, Integer> strategy = new ThreadedLRUCacheStrategy<>();

        // Populate the cache with a few entries.
        strategy.put("one", 1);
        strategy.put("two", 2);
        strategy.put("three", 3);

        // Verify that the entries are present before clearing.
        assertEquals(Integer.valueOf(1), strategy.get("one"));
        assertEquals(Integer.valueOf(2), strategy.get("two"));
        assertEquals(Integer.valueOf(3), strategy.get("three"));

        // Invoke the method under test.
        strategy.clear();

        // After clear() the public API should return null for any previously stored key.
        assertNull(strategy.get("one"));
        assertNull(strategy.get("two"));
        assertNull(strategy.get("three"));

        // Additionally, verify that the internal cache map is empty using reflection.
        Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Integer> internalMap = (Map<String, Integer>) cacheField.get(strategy);
        assertTrue("Internal cache map should be empty after clear()", internalMap.isEmpty());
    }
}
