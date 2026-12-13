package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.Lock;
import java.lang.reflect.Field;

/**
 * Tests for {@link LockingLRUCacheStrategy#putAll(Map)}.
 */
public class LockingLRUCacheStrategy_putAll_3_SBDTest {

    @Test
    public void testPutAll() throws Exception {
        // --------------------------------------------------------------------
        // 1. Prepare a cache instance (capacity 5, simple LRU behaviour)
        // --------------------------------------------------------------------
        LockingLRUCacheStrategy<Integer, String> cache = new LockingLRUCacheStrategy<>(5);

        // --------------------------------------------------------------------
        // 2. Replace the internal lock with a Mockito mock so we can verify
        //    that lock()/unlock() are invoked exactly once each.
        // --------------------------------------------------------------------
        Lock mockLock = Mockito.mock(Lock.class);
        Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        lockField.set(cache, mockLock);

        // --------------------------------------------------------------------
        // 3. Prepare a map with several entries, including one that will
        //    overwrite an existing entry.
        // --------------------------------------------------------------------
        cache.put(1, "one");
        cache.put(2, "two");

        Map<Integer, String> toPut = new HashMap<>();
        toPut.put(2, "TWO");   // overwrite existing key
        toPut.put(3, "three");
        toPut.put(4, "four");

        // --------------------------------------------------------------------
        // 4. Call putAll – this should add/overwrite entries atomically.
        // --------------------------------------------------------------------
        cache.putAll(toPut);

        // --------------------------------------------------------------------
        // 5. Verify that the lock was used correctly.
        // --------------------------------------------------------------------
        Mockito.verify(mockLock, Mockito.times(1)).lock();
        Mockito.verify(mockLock, Mockito.times(1)).unlock();

        // --------------------------------------------------------------------
        // 6. Verify that the cache now contains the expected mappings.
        // --------------------------------------------------------------------
        assertEquals("one", cache.get(1));          // unchanged
        assertEquals("TWO", cache.get(2));          // overwritten
        assertEquals("three", cache.get(3));        // newly added
        assertEquals("four", cache.get(4));         // newly added
        assertNull(cache.get(5));                   // never added

        // --------------------------------------------------------------------
        // 7. Verify that a null argument throws NullPointerException.
        // --------------------------------------------------------------------
        try {
            cache.putAll(null);
            fail("Expected NullPointerException when passing null map");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
