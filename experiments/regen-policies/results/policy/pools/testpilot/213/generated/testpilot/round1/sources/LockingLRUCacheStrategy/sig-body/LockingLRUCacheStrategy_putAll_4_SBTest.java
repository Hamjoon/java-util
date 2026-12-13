package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_putAll_4_SBTest {

    @Test
    public void testPutAll() throws Exception {
        // Create a cache with a maximum size of 2 entries.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(2);

        // Prepare a LinkedHashMap to guarantee insertion order: a, b, c.
        Map<String, Integer> source = new LinkedHashMap<>();
        source.put("a", 1);
        source.put("b", 2);
        source.put("c", 3);

        // Invoke the method under test.
        cache.putAll(source);

        // Because the cache capacity is 2, the first entry ("a") must have been evicted.
        assertNull("Entry 'a' should have been evicted", cache.get("a"));
        assertEquals("Entry 'b' should be present", Integer.valueOf(2), cache.get("b"));
        assertEquals("Entry 'c' should be present", Integer.valueOf(3), cache.get("c"));
        assertEquals("Cache size should respect the max size", 2, cache.size());

        // Verify that the internal lock is not held after the operation.
        java.lang.reflect.Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        ReentrantLock lock = (ReentrantLock) lockField.get(cache);
        assertFalse("Lock must be released after putAll", lock.isLocked());
    }
}
