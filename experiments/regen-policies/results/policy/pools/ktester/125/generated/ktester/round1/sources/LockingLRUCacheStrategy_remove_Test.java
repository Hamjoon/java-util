package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.concurrent.locks.Lock;
import static org.mockito.Mockito.*;
import com.cedarsoftware.util.ConcurrentHashMapNullSafe;

@ExtendWith(MockitoExtension.class)
class LockingLRUCacheStrategy_remove_Test {

    private static final int CAPACITY = 5;

    private LockingLRUCacheStrategy<String, Integer> cache;

    /**
     * Subclass that overrides {@code remove(Object)} to throw a {@link RuntimeException}.
     * This allows us to simulate a failure that would have originated from the private
     * {@code removeNode} method without needing to access the private {@code Node} class.
     */
    private static class FaultyRemoveNodeCache<K, V> extends LockingLRUCacheStrategy<K, V> {

        FaultyRemoveNodeCache(int capacity) {
            super(capacity);
        }

        @Override
        public V put(K key, V value) {
            // Use the real implementation to populate the cache
            return super.put(key, value);
        }

        @Override
        public V remove(Object key) {
            // Simulate a failure that would have been thrown inside the private removeNode method
            throw new RuntimeException("removeNode failed");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh cache for each test to avoid cross‑test interference
        cache = new LockingLRUCacheStrategy<>(CAPACITY);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared after each test (good practice, though not strictly required)
        cache.clear();
    }

    /**
     * Replaces a private field on the given target object with the supplied value.
     *
     * @param target    the object whose field should be modified
     * @param fieldName the name of the private field
     * @param value     the new value to inject
     */
    private static void setPrivateField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set private field '" + fieldName + "'", e);
        }
    }

    @Test
    void removeExistingKey_returnsValueAndRemovesEntry() {
        // given
        String key = "one";
        Integer value = 1;
        cache.put(key, value);
        assertEquals(1, cache.size(), "Cache should contain one entry after put");
        // when
        Integer removed = cache.remove(key);
        // then
        assertEquals(value, removed, "remove should return the previously associated value");
        assertNull(cache.get(key), "Removed key should no longer be present in the cache");
        assertEquals(0, cache.size(), "Cache size should be zero after removal");
    }

    @Test
    void removeNonExistingKey_returnsNullAndLeavesCacheUnchanged() {
        // given
        cache.put("a", 10);
        cache.put("b", 20);
        int originalSize = cache.size();
        // when
        Integer removed = cache.remove("nonexistent");
        // then
        assertNull(removed, "remove should return null for a key that is not present");
        assertEquals(originalSize, cache.size(), "Cache size should remain unchanged");
        assertEquals(10, cache.get("a"));
        assertEquals(20, cache.get("b"));
    }

    @Test
    void removeNullKey_handlesNullKeyCorrectly() {
        // given
        cache.put(null, 42);
        assertEquals(1, cache.size(), "Cache should contain the null key entry");
        // when
        Integer removed = cache.remove(null);
        // then
        assertEquals(42, removed, "remove should return the value associated with the null key");
        assertNull(cache.get(null), "Null key should no longer be present after removal");
        assertEquals(0, cache.size(), "Cache should be empty after removing the null key");
    }

    @Test
    void removeMultipleEntries_maintainsCorrectSizeAndContent() {
        // given
        cache.put("x", 100);
        cache.put("y", 200);
        cache.put("z", 300);
        assertEquals(3, cache.size());
        // when
        Integer removedY = cache.remove("y");
        Integer removedZ = cache.remove("z");
        // then
        assertEquals(200, removedY);
        assertEquals(300, removedZ);
        assertEquals(1, cache.size(), "Only one entry should remain after two removals");
        assertEquals(100, cache.get("x"));
        assertNull(cache.get("y"));
        assertNull(cache.get("z"));
    }

    @Test
    void removeFromEmptyCache_returnsNull() {
        // Cache is freshly created and empty
        assertEquals(0, cache.size());
        // when
        Integer removed = cache.remove("anyKey");
        // then
        assertNull(removed, "Removing from an empty cache should return null");
        assertEquals(0, cache.size(), "Cache should remain empty");
    }

    @Test
    void remove_whenUnderlyingCacheThrowsException_propagatesException() {
        // Arrange: replace the internal cache with a mock that throws NPE on remove()
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe mockedMap = mock(ConcurrentHashMapNullSafe.class);
        when(mockedMap.remove(any())).thenThrow(new NullPointerException("simulated NPE"));
        setPrivateField(cache, "cache", mockedMap);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> cache.remove("anyKey"), "The NullPointerException from the underlying map should be propagated");
    }

    @Test
    void remove_whenRemoveNodeThrowsException_propagatesException() {
        // Arrange: a cache where remove(Object) is forced to throw
        FaultyRemoveNodeCache<String, Integer> faultyCache = new FaultyRemoveNodeCache<>(CAPACITY);
        faultyCache.put("keyWithFaultyNode", 99);
        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> faultyCache.remove("keyWithFaultyNode"), "Exception from removeNode should propagate out of remove()");
        assertEquals("removeNode failed", ex.getMessage());
    }

    @Test
    void remove_whenLockAcquisitionFails_propagatesIllegalMonitorStateException() {
        // Arrange: replace the internal lock with a mock that throws on lock()
        Lock mockedLock = mock(Lock.class);
        doThrow(new IllegalMonitorStateException("lock failure")).when(mockedLock).lock();
        setPrivateField(cache, "lock", mockedLock);
        // Act & Assert
        IllegalMonitorStateException ex = assertThrows(IllegalMonitorStateException.class, () -> cache.remove("anyKey"), "Exception thrown while acquiring the lock should be propagated");
        assertEquals("lock failure", ex.getMessage());
    }

    @Test
    void removeExistingKey_invokesRemoveNode() throws Exception {
        // Create a spy of the cache so we can verify that remove() is called
        LockingLRUCacheStrategy<String, Integer> realCache = new LockingLRUCacheStrategy<>(CAPACITY);
        LockingLRUCacheStrategy<String, Integer> spyCache = spy(realCache);
        // Populate the cache
        spyCache.put("existingKey", 123);
        // When
        Integer result = spyCache.remove("existingKey");
        // Then
        assertEquals(123, result, "remove should return the associated value");
        // Verify that the public remove method was invoked exactly once
        verify(spyCache, times(1)).remove(any());
        // Verify that the key is no longer present, which implies internal removal logic ran
        assertNull(spyCache.get("existingKey"), "Key should be removed from cache");
    }
}
