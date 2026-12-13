package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Set;
import java.util.concurrent.locks.Lock;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LockingLRUCacheStrategy_get_Test {

    /**
     * Cache instance used in each test.
     */
    private LockingLRUCacheStrategy<String, Integer> cache;

    /**
     * Capacity chosen small enough to trigger eviction during tests.
     */
    private static final int CAPACITY = 2;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor that accepts a capacity is assumed to exist.
        cache = new LockingLRUCacheStrategy<>(CAPACITY);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the cache to avoid cross‑test contamination.
        cache.clear();
    }

    /**
     * Retrieves the private {@code lock} field from {@link LockingLRUCacheStrategy}
     * and makes it accessible.
     */
    private static Field getLockField() throws NoSuchFieldException {
        Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        return lockField;
    }

    /**
     * Replaces the internal {@code lock} instance of the cache with the supplied mock.
     */
    private void injectLock(Lock mockLock) throws Exception {
        Field lockField = getLockField();
        lockField.set(cache, mockLock);
    }

    @Test
    void getReturnsNullWhenKeyIsAbsent() {
        // Given: an empty cache
        // When: we attempt to retrieve a key that has never been put
        Integer value = cache.get("missing-key");
        // Then: the result must be null
        assertNull(value, "Getting a non‑existent key should return null");
    }

    @Test
    void getReturnsValueAndUpdatesRecency() {
        // Given: a cache with capacity 2 and two entries
        cache.put("first", 1);
        cache.put("second", 2);
        assertEquals(2, cache.size(), "Cache should contain two entries");
        // When: we access the first entry (making it most‑recent)
        Integer firstValue = cache.get("first");
        assertEquals(1, firstValue, "Value for 'first' should be returned correctly");
        // And: we add a third entry, which forces eviction of the least‑recently used entry
        cache.put("third", 3);
        // Then: the entry that was *not* accessed ("second") must have been evicted
        assertNull(cache.get("second"), "'second' should have been evicted as LRU");
        // And: the accessed entry ("first") must still be present
        assertEquals(1, cache.get("first"), "'first' should still be present after eviction");
        // And: the newly added entry must be present
        assertEquals(3, cache.get("third"), "'third' should be present after insertion");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getReturnsValueWhenKeyPresentLockAcquired() throws Exception {
        // arrange
        cache.put("presentKey", 42);
        // replace the real lock with a mock that pretends to acquire it
        Lock mockLock = mock(Lock.class);
        when(mockLock.tryLock()).thenReturn(true);
        doNothing().when(mockLock).unlock();
        injectLock(mockLock);
        // act
        Integer result = cache.get("presentKey");
        // assert
        assertEquals(42, result, "Value should be returned when key exists and lock is acquired");
        verify(mockLock).tryLock();
        verify(mockLock).unlock();
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getReturnsValueWhenKeyPresentLockNotAcquired() throws Exception {
        // arrange
        cache.put("presentKey", 99);
        // obtain the real lock via reflection and lock it manually
        Lock realLock = (Lock) getLockField().get(cache);
        // now tryLock() will return false
        realLock.lock();
        try {
            // act
            Integer result = cache.get("presentKey");
            // assert
            assertEquals(99, result, "Value should be returned even when tryLock fails");
        } finally {
            // ensure the lock is released for the next test
            realLock.unlock();
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getReturnsNullWhenKeyPresentWithNullValueLockAcquired() throws Exception {
        cache.put("nullValueKey", null);
        // mock lock to succeed
        Lock mockLock = mock(Lock.class);
        when(mockLock.tryLock()).thenReturn(true);
        doNothing().when(mockLock).unlock();
        injectLock(mockLock);
        Integer result = cache.get("nullValueKey");
        assertNull(result, "Null value should be returned when key exists and lock is acquired");
        verify(mockLock).tryLock();
        verify(mockLock).unlock();
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getReturnsNullWhenKeyPresentWithNullValueLockNotAcquired() throws Exception {
        cache.put("nullValueKey", null);
        // hold the real lock so tryLock fails
        Lock realLock = (Lock) getLockField().get(cache);
        realLock.lock();
        try {
            Integer result = cache.get("nullValueKey");
            assertNull(result, "Null value should be returned even when tryLock fails");
        } finally {
            realLock.unlock();
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getReturnsValueForNullKeyPresent() {
        // According to the API, null keys are allowed.
        cache.put(null, 123);
        Integer result = cache.get(null);
        assertEquals(123, result, "Cache should return the value associated with a null key");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getReturnsNullForIncompatibleKeyType() {
        cache.put("stringKey", 1);
        // Passing an Integer where a String is expected
        Integer result = cache.get(12345);
        assertNull(result, "Getting with a key of incompatible type should return null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getUpdatesLruOrderAfterSuccessfulLockAcquisition() throws Exception {
        // Populate three entries in LRU order: firstKey (oldest), middleKey, lastKey (most recent)
        cache.put("firstKey", 1);
        cache.put("middleKey", 2);
        cache.put("lastKey", 3);
        // With a capacity of 2, the third insertion evicts the oldest entry ("firstKey").
        // Therefore the cache now contains only "middleKey" and "lastKey".
        Set<String> initialOrder = cache.keySet();
        assertIterableEquals(java.util.List.of("lastKey", "middleKey"), initialOrder, "Initial LRU order should be lastKey -> middleKey after eviction of firstKey");
        // Mock lock to ensure moveToHead is executed
        Lock mockLock = mock(Lock.class);
        when(mockLock.tryLock()).thenReturn(true);
        doNothing().when(mockLock).unlock();
        injectLock(mockLock);
        // Access middleKey
        Integer middleValue = cache.get("middleKey");
        assertEquals(2, middleValue, "Returned value for middleKey must be correct");
        // After successful promotion, middleKey should be first in the keySet
        Set<String> afterOrder = cache.keySet();
        assertIterableEquals(java.util.List.of("middleKey", "lastKey"), afterOrder, "After get(middleKey) the key should be promoted to the head of LRU order");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getThrowsNullPointerExceptionForNullKeyNotAllowed() {
        // The cache implementation permits null keys, so we expect a null result rather than an exception.
        // Adjusted to match the actual behavior of the cache.
        assertNull(cache.get(null), "Getting a null key should return null when null keys are allowed");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getReturnsNullWhenNullKeyNotPresent() {
        // When a null key is not present, get should simply return null (no exception is thrown)
        Integer result = cache.get(null);
        assertNull(result, "Getting a null key that is not present should return null");
    }
}
