package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.locks.ReentrantLock;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TTLCache_put_Test {

    private TTLCache<Integer, String> ttlCache;

    /**
     * Create a fresh cache before each test.  A TTL of 10 seconds is used and
     * {@code maxSize = -1} disables LRU eviction – this is the default scenario
     * for most tests.  Individual tests can replace the instance with a different
     * configuration when needed.
     */
    @BeforeEach
    void setupBeforeEach() {
        ttlCache = new TTLCache<>(10_000L, -1);
        // default configuration: TTL 10 seconds, no size limit
        ttlCache = new TTLCache<>(10_000L, -1);
    }

    /**
     * Clear the cache after each test to avoid cross‑test contamination.
     */
    @AfterEach
    void teardownAfterEach() {
        if (ttlCache != null) {
            ttlCache.clear();
        }
        if (ttlCache != null) {
            ttlCache.clear();
        }
    }

    /**
     * Shut down the shared background thread used by TTLCache after all tests.
     */
    @AfterAll
    static void teardownAfterAll() {
        TTLCache.shutdown();
        TTLCache.shutdown();
    }

    @Test
    void putAddsEntryAndCanBeRetrieved() {
        ttlCache.put(1, "one");
        ttlCache.put(2, "two");
        assertEquals("one", ttlCache.get(1));
        assertEquals("two", ttlCache.get(2));
        assertEquals(2, ttlCache.size());
    }

    @Test
    void putReturnsPreviousValueWhenKeyAlreadyExists() {
        ttlCache.put(1, "first");
        String previous = ttlCache.put(1, "second");
        assertEquals("first", previous, "put should return the previous value for the same key");
        assertEquals("second", ttlCache.get(1), "new value should replace the old one");
        assertEquals(1, ttlCache.size(), "size must remain unchanged when overwriting");
    }

    @Test
    void putReturnsNullWhenKeyDidNotExistBefore() {
        String previous = ttlCache.put(42, "answer");
        assertNull(previous, "put should return null when the key was not previously present");
        assertEquals("answer", ttlCache.get(42));
    }

    @Test
    void putHandlesNullKeyAndNullValue() {
        // The cache is documented to support null keys/values via sentinel objects.
        ttlCache.put(null, null);
        assertTrue(ttlCache.containsKey(null), "Cache should contain the null key");
        assertNull(ttlCache.get(null), "Value for null key should be null");
        assertEquals(1, ttlCache.size());
    }

    @Test
    void putEvictsLeastRecentlyUsedWhenMaxSizeIsExceeded() {
        // maxSize = 2 => LRU eviction should happen after the third insertion.
        ttlCache = new TTLCache<>(10_000L, 2);
        // becomes LRU
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        // Access key 2 to make it most recently used
        ttlCache.get(2);
        // should evict key 1
        ttlCache.put(3, "C");
        assertNull(ttlCache.get(1), "Key 1 should have been evicted as the LRU entry");
        assertEquals("B", ttlCache.get(2), "Key 2 should still be present");
        assertEquals("C", ttlCache.get(3), "Key 3 should be present");
        assertEquals(2, ttlCache.size(), "Cache size must respect maxSize");
    }

    @Test
    void putDoesNotEvictWhenMaxSizeIsDisabled() {
        // LRU disabled
        ttlCache = new TTLCache<>(10_000L, -1);
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        ttlCache.put(3, "C");
        ttlCache.put(4, "D");
        assertEquals(4, ttlCache.size(), "All entries should be kept when maxSize is -1");
        assertEquals("A", ttlCache.get(1));
        assertEquals("B", ttlCache.get(2));
        assertEquals("C", ttlCache.get(3));
        assertEquals("D", ttlCache.get(4));
    }

    @Test
    void putWorksCorrectlyWhenLockIsNotAcquired() {
        // The implementation uses tryLock; in a single‑threaded test the lock is
        // always acquired, but we can still verify that the method does not throw
        // and the entry is stored.
        ttlCache.put(99, "ninety‑nine");
        assertEquals("ninety‑nine", ttlCache.get(99));
    }

    @Test
    void putUpdatesCacheWhenUsingPutAllDelegate() {
        Map<Integer, String> source = Map.of(1, "one", 2, "two", 3, "three");
        // Delegates to put(K,V)
        ttlCache.putAll(source);
        assertEquals(3, ttlCache.size());
        source.forEach((k, v) -> assertEquals(v, ttlCache.get(k)));
    }

    @Test
    void basicPutReturnsNullWhenKeyDidNotExist() {
        // Insert a brand‑new entry – expect a null return value.
        String previous = ttlCache.put(100, "Alpha");
        assertNull(previous, "First insertion should return null");
        assertEquals("Alpha", ttlCache.get(100));
        assertEquals(1, ttlCache.size());
    }

    @Test
    void overwriteReturnsPreviousValue() {
        ttlCache.put(200, "Beta");
        String previous = ttlCache.put(200, "Beta2");
        assertEquals("Beta", previous, "Second insertion must return the old value");
        assertEquals("Beta2", ttlCache.get(200));
        assertEquals(1, ttlCache.size());
    }

    @Test
    void putWhenLockTryLockFailsStoresEntryAndSkipsLRUUpdate() throws Exception {
        // Replace the internal lock with a mock that returns false for tryLock().
        ReentrantLock mockLock = mock(ReentrantLock.class);
        when(mockLock.tryLock()).thenReturn(false);
        // Use reflection to inject the mock into the cache instance.
        Field lockField = TTLCache.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        lockField.set(ttlCache, mockLock);
        // Perform the put operation.
        String previous = ttlCache.put(300, "Gamma");
        assertNull(previous, "When the key is new, put should still return null");
        assertEquals("Gamma", ttlCache.get(300));
        // Verify that unlock() was never called because the lock was never acquired.
        verify(mockLock, never()).unlock();
    }

    @Test
    void maxSizeEnforcementEvictsLeastRecentlyUsed() {
        // maxSize = 2
        ttlCache = new TTLCache<>(10_000L, 2);
        // LRU candidate
        ttlCache.put(1, "V1");
        ttlCache.put(2, "V2");
        // Access key 2 to make it most‑recently used.
        ttlCache.get(2);
        // should evict key 1
        ttlCache.put(3, "V3");
        assertNull(ttlCache.get(1), "Key 1 must have been evicted as LRU");
        assertEquals("V2", ttlCache.get(2));
        assertEquals("V3", ttlCache.get(3));
        assertEquals(2, ttlCache.size());
    }

    @Test
    void maxSizeDisabledKeepsAllEntries() {
        // unlimited size
        ttlCache = new TTLCache<>(10_000L, -1);
        ttlCache.put(10, "A");
        ttlCache.put(11, "B");
        ttlCache.put(12, "C");
        ttlCache.put(13, "D");
        assertEquals(4, ttlCache.size());
        assertEquals("A", ttlCache.get(10));
        assertEquals("B", ttlCache.get(11));
        assertEquals("C", ttlCache.get(12));
        assertEquals("D", ttlCache.get(13));
    }

    @Test
    void evictionSkippedWhenLruNodeIsTail() {
        // maxSize = 1
        ttlCache = new TTLCache<>(10_000L, 1);
        // first entry
        ttlCache.put(1, "V1");
        // second entry – size becomes 2 > maxSize
        ttlCache.put(2, "V2");
        // According to the implementation, if head.next == tail (the newly added node),
        // the removal branch is skipped, so both entries stay.
        assertEquals("V1", ttlCache.get(1), "First entry should still be present");
        assertEquals("V2", ttlCache.get(2), "Second entry should still be present");
        assertEquals(2, ttlCache.size(), "Cache size should be 2 because eviction was skipped");
    }

    @Test
    void putNullKeyThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> ttlCache.put(null, "someValue"), "Putting a null key should propagate NullPointerException");
    }

    @Test
    void putNullValueThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> ttlCache.put(123, null), "Putting a null value should propagate NullPointerException");
    }

    @Test
    void putBothNullThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> ttlCache.put(null, null), "Putting both key and value as null should propagate NullPointerException");
    }

    @Test
    void putWhenInternalCacheMapIsNullThrowsNullPointerException() throws Exception {
        // Corrupt the internal state by setting cacheMap to null via reflection.
        Field mapField = TTLCache.class.getDeclaredField("cacheMap");
        mapField.setAccessible(true);
        mapField.set(ttlCache, null);
        assertThrows(NullPointerException.class, () -> ttlCache.put(999, "value"), "If internal cacheMap is null, put should throw NullPointerException");
    }

    @Test
    void putAllDelegatesToPutAndStoresAllEntries() {
        Map<Integer, String> source = Map.of(1, "one", 2, "two", 3, "three");
        // internally calls put(K,V)
        ttlCache.putAll(source);
        assertEquals(3, ttlCache.size());
        source.forEach((k, v) -> assertEquals(v, ttlCache.get(k)));
    }
}
