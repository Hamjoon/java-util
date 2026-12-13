package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.concurrent.locks.Lock;

/**
 * Tests for {@link TTLCache#get(Object)} covering:
 * <ul>
 *   <li>Missing key returns {@code null}</li>
 *   <li>Returned value is correct when entry is present and not expired</li>
 *   <li>Expired entries are removed and {@code null} is returned</li>
 *   <li>Cache works correctly when the internal lock cannot be acquired (LRU update is skipped)</li>
 * </ul>
 */
public class TTLCache_get_2_SBTest {

    @Test
    public void testGet() throws Exception {
        // Create a cache with a generous TTL so we can control expiration manually.
        TTLCache<String, String> cache = new TTLCache<>(10_000L, 10);

        // 1. Missing key should return null.
        assertNull("Cache should return null for a missing key", cache.get("missing"));

        // 2. Insert a key/value pair and verify normal retrieval.
        cache.put("key", "value");
        assertEquals("Cache should return the stored value for a present key", "value", cache.get("key"));

        // 3. Simulate expiration by hacking the internal CacheEntry's expiryTime.
        //    The cache stores entries in a private field named 'cacheMap'.
        Field cacheMapField = TTLCache.class.getDeclaredField("cacheMap");
        cacheMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Object> cacheMap = (Map<Object, Object>) cacheMapField.get(cache);
        Object entry = cacheMap.get("key");
        assertNotNull("Internal entry should exist after put", entry);

        // The CacheEntry class has a long field called 'expiryTime'.
        Field expiryField = entry.getClass().getDeclaredField("expiryTime");
        expiryField.setAccessible(true);
        // Set expiry time to a moment in the past.
        expiryField.setLong(entry, System.currentTimeMillis() - 1L);

        // 4. After expiration the get() should return null and remove the entry.
        assertNull("Expired entry should be removed and return null", cache.get("key"));
        assertFalse("Entry should have been removed from internal map", cacheMap.containsKey("key"));

        // 5. Verify behaviour when the internal lock cannot be acquired.
        //    Replace the real lock with a Mockito mock that always returns false for tryLock().
        Field lockField = TTLCache.class.getDeclaredField("lock");
        lockField.setAccessible(true);

        // Remove the 'final' modifier so we can inject the mock.
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(lockField, lockField.getModifiers() & ~Modifier.FINAL);

        @SuppressWarnings("unchecked")
        Lock mockLock = Mockito.mock(Lock.class);
        Mockito.when(mockLock.tryLock()).thenReturn(false);
        lockField.set(cache, mockLock);

        // Insert a new entry; get() should still return the value even though LRU update is skipped.
        cache.put("k2", "v2");
        assertEquals("Cache should still return the value when lock.tryLock() fails", "v2", cache.get("k2"));
    }
}
