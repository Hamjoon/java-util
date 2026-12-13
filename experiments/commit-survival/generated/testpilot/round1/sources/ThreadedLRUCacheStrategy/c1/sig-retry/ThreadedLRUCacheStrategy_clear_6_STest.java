package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_clear_6_STest {

    @Test
    public void testClear() throws Exception {
        // The ThreadedLRUCacheStrategy constructor requires a cleanup delay of at least 10 ms.
        // Provide a small but valid delay (10 ms) together with capacity and concurrency level.
        ThreadedLRUCacheStrategy<String, Integer> strategy = new ThreadedLRUCacheStrategy<>(5, 2, 10L);

        // Populate the cache with a few entries.
        strategy.put("one", 1);
        strategy.put("two", 2);
        strategy.put("three", 3);

        // Verify that the entries are present before clearing.
        assertEquals(Integer.valueOf(1), strategy.get("one"));
        assertEquals(Integer.valueOf(2), strategy.get("two"));
        assertEquals(Integer.valueOf(3), strategy.get("three"));

        // Invoke clear().
        strategy.clear();

        // After clear, all previously stored entries should be gone.
        assertNull("Entry 'one' should be null after clear()", strategy.get("one"));
        assertNull("Entry 'two' should be null after clear()", strategy.get("two"));
        assertNull("Entry 'three' should be null after clear()", strategy.get("three"));

        // Verify that the internal map (if any) is empty via reflection.
        // ThreadedLRUCacheStrategy keeps its data in a field named 'map' of type ConcurrentHashMapNullSafe.
        Field mapField = ThreadedLRUCacheStrategy.class.getDeclaredField("map");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<String, Integer> internalMap =
                (ConcurrentHashMapNullSafe<String, Integer>) mapField.get(strategy);
        assertTrue("Internal map should be empty after clear()", internalMap.isEmpty());

        // Ensure the cache can be reused after a clear.
        strategy.put("four", 4);
        assertEquals(Integer.valueOf(4), strategy.get("four"));
    }
}
