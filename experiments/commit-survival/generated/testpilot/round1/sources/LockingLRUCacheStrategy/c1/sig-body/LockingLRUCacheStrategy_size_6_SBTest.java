package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_size_6_SBTest {

    @Test
    public void testSize() throws Exception {
        // Create a strategy instance (the constructor signature may vary; using a common one)
        LockingLRUCacheStrategy<Object, Object> strategy = new LockingLRUCacheStrategy<>(10);

        // Replace the internal cache with a fresh ConcurrentHashMapNullSafe we can control
        Field cacheField = LockingLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<Object, Object> innerCache = new ConcurrentHashMapNullSafe<>();
        cacheField.set(strategy, innerCache);

        // Verify that size reflects the underlying map's size
        assertEquals("Initial size should be 0", 0, strategy.size());

        innerCache.put("one", 1);
        innerCache.put("two", 2);
        assertEquals("Size after adding two entries", 2, strategy.size());

        innerCache.remove("one");
        assertEquals("Size after removing one entry", 1, strategy.size());

        innerCache.clear();
        assertEquals("Size after clearing the cache", 0, strategy.size());
    }
}
