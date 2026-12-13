package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests for {@link LockingLRUCacheStrategy#size()}.
 */
public class LockingLRUCacheStrategy_size_7_SBDTest {

    @Test
    public void testSize() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create an instance of LockingLRUCacheStrategy.
        //    The library provides a no‑arg constructor in recent versions,
        //    but older releases required a maxSize argument.  We handle both.
        // -----------------------------------------------------------------
        LockingLRUCacheStrategy<?, ?> strategy;
        try {
            // try no‑arg constructor
            Constructor<LockingLRUCacheStrategy> ctor = LockingLRUCacheStrategy.class.getDeclaredConstructor();
            ctor.setAccessible(true);
            strategy = ctor.newInstance();
        } catch (NoSuchMethodException e) {
            // fall back to the (int maxSize) constructor
            Constructor<LockingLRUCacheStrategy> ctor = LockingLRUCacheStrategy.class.getDeclaredConstructor(int.class);
            ctor.setAccessible(true);
            strategy = ctor.newInstance(10);
        }

        // -----------------------------------------------------------------
        // 2. Replace the internal ConcurrentHashMapNullSafe with a Mockito mock.
        //    The size() method of the strategy simply delegates to this map.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<Object, Object> mockCache =
                (ConcurrentHashMapNullSafe<Object, Object>) Mockito.mock(ConcurrentHashMapNullSafe.class);
        Mockito.when(mockCache.size()).thenReturn(57);

        // The private field that holds the cache is named "cache".
        Field cacheField = LockingLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        cacheField.set(strategy, mockCache);

        // -----------------------------------------------------------------
        // 3. Verify that size() returns the value supplied by the mock.
        // -----------------------------------------------------------------
        int reportedSize = strategy.size();
        assertThat("LockingLRUCacheStrategy.size() should return the underlying cache size",
                reportedSize, Matchers.is(57));

        // -----------------------------------------------------------------
        // 4. Change the mock's behaviour and ensure the strategy reflects it.
        // -----------------------------------------------------------------
        Mockito.when(mockCache.size()).thenReturn(0);
        assertThat(strategy.size(), Matchers.is(0));
    }
}
