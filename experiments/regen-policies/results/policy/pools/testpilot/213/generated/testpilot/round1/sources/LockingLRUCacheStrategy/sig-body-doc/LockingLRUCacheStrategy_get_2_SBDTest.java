package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.locks.Lock;
import java.lang.reflect.Field;

/**
 * Tests for {@link LockingLRUCacheStrategy#get(Object)}.
 *
 * The test verifies:
 * <ul>
 *   <li>The correct value is returned for an existing key.</li>
 *   <li>Accessing a key moves it to the head of the LRU list (so it is not evicted).</li>
 *   <li>The method still returns the value when the internal lock cannot be acquired
 *       (i.e., {@code tryLock()} fails).</li>
 * </ul>
 */
public class LockingLRUCacheStrategy_get_2_SBDTest {

    @Test
    public void testGet() throws Exception {
        // Create a cache with a capacity of 2 entries.
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);

        // Populate the cache.
        cache.put("a", "A");
        cache.put("b", "B");

        // Access 'a' – this should move the node for 'a' to the head of the LRU list.
        assertEquals("A", cache.get("a"));

        // Insert a third entry, causing the least‑recently‑used entry to be evicted.
        // Because we accessed 'a' first, 'b' should be evicted.
        cache.put("c", "C");

        // Verify eviction behaviour.
        assertNull("Entry 'b' should have been evicted", cache.get("b"));
        assertEquals("A", cache.get("a"));
        assertEquals("C", cache.get("c"));

        // --------------------------------------------------------------------
        // Now test the non‑blocking try‑lock path.
        // --------------------------------------------------------------------
        // Obtain the private lock field via reflection.
        Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        Lock internalLock = (Lock) lockField.get(cache);

        // Hold the lock so that cache.get(...) will see tryLock() return false.
        internalLock.lock();
        try {
            // Even though the lock is held, get should still return the correct value.
            assertEquals("A", cache.get("a"));
        } finally {
            internalLock.unlock();
        }
    }
}
