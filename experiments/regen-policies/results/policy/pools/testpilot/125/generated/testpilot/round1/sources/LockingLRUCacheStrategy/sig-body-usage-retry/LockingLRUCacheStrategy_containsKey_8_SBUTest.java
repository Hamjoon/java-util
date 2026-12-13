package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_containsKey_8_SBUTest {

    @Test
    public void testContainsKey() throws Exception {
        // The library's LockingLRUCacheStrategy does not provide a no‑arg constructor.
        // It requires the maximum number of entries the cache may hold.
        // A modest size (e.g., 16) is sufficient for the purpose of this unit test.
        LockingLRUCacheStrategy<Object, Object> strategy = new LockingLRUCacheStrategy<>(16);

        // Replace the internal cache with a controllable map instance
        Field cacheField = LockingLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<Object, Object> internalCache = new ConcurrentHashMapNullSafe<>();
        cacheField.set(strategy, internalCache);

        // Populate the internal map with a known entry
        Object presentKey = "presentKey";
        Object presentValue = "presentValue";
        internalCache.put(presentKey, presentValue);

        // Positive case – the key is present
        assertTrue("containsKey should return true for an existing key",
                strategy.containsKey(presentKey));

        // Negative case – a different key is not present
        Object absentKey = "absentKey";
        assertFalse("containsKey should return false for a missing key",
                strategy.containsKey(absentKey));

        // Null handling – the contract of ConcurrentHashMapNullSafe is to treat null as absent
        assertFalse("containsKey should return false for null key",
                strategy.containsKey(null));

        // Remove the key and verify the method reflects the change
        internalCache.remove(presentKey);
        assertFalse("containsKey should return false after the key has been removed",
                strategy.containsKey(presentKey));
    }
}
