package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.locks.ReentrantLock;
import java.lang.reflect.Field;

/**
 * Tests the {@code putAll} method of {@link LockingLRUCacheStrategy}.
 * The test verifies that:
 * <ul>
 *   <li>All entries from the supplied map are stored in the cache.</li>
 *   <li>The internal lock is released after the operation (i.e. the cache is not left in a locked state).</li>
 * </ul>
 */
public class LockingLRUCacheStrategy_putAll_3_SBTest {

    @Test
    public void testPutAll() throws Exception {
        // Create a cache with a reasonable capacity.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(20);

        // Prepare a source map with several entries.
        Map<String, Integer> source = new HashMap<>();
        source.put("one", 1);
        source.put("two", 2);
        source.put("three", 3);

        // Invoke the method under test.
        cache.putAll(source);

        // Verify that each entry is now present in the cache.
        for (Map.Entry<String, Integer> e : source.entrySet()) {
            assertEquals("Value for key '" + e.getKey() + "' should match.", e.getValue(), cache.get(e.getKey()));
        }

        // Verify that the internal lock is not held after the call.
        // The lock field is private; obtain it via reflection.
        Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        ReentrantLock lock = (ReentrantLock) lockField.get(cache);

        // The lock should be free; tryLock should succeed and then be released immediately.
        assertTrue("Lock should be free after putAll completes.", lock.tryLock());
        // Release the lock we just acquired for the assertion.
        lock.unlock();
    }
}
