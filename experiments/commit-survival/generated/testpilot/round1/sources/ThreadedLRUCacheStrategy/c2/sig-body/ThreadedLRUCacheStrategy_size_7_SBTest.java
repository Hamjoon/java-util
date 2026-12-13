package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_size_7_SBTest {

    @Test
    public void testSize() throws Exception {
        // Create an instance of the strategy using a no‑arg constructor (if it exists) or via reflection.
        ThreadedLRUCacheStrategy strategy;
        try {
            strategy = new ThreadedLRUCacheStrategy();
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // Fallback: instantiate without invoking any constructor.
            strategy = (ThreadedLRUCacheStrategy) ThreadedLRUCacheStrategy.class
                    .getDeclaredConstructor()
                    .newInstance();
        }

        // Verify the initial size is zero.
        assertEquals("Initial size should be 0", 0, strategy.size());

        // Prepare a backing cache with known contents.
        ConcurrentHashMapNullSafe<String, Integer> backingCache = new ConcurrentHashMapNullSafe<>();
        backingCache.put("one", 1);
        backingCache.put("two", 2);
        backingCache.put("three", 3);

        // Inject the prepared backing cache into the strategy via reflection.
        Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        cacheField.set(strategy, backingCache);

        // The size() method should now reflect the backing cache's size.
        assertEquals("Size should match backing cache (3 entries)", 3, strategy.size());

        // Modify the backing cache and ensure size() updates accordingly.
        backingCache.remove("two");
        assertEquals("Size should reflect removal (2 entries)", 2, strategy.size());

        backingCache.put("four", 4);
        backingCache.put("five", 5);
        assertEquals("Size should reflect additions (4 entries)", 4, strategy.size());
    }
}
