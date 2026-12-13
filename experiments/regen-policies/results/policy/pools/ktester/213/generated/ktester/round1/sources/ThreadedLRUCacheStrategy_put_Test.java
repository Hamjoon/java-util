package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.*;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Objects;

@ExtendWith(MockitoExtension.class)
class ThreadedLRUCacheStrategy_put_Test {

    /**
     * Cache instance used in each test.
     */
    private ThreadedLRUCacheStrategy<String, Integer> cache;

    /**
     * Small capacity to make eviction deterministic.
     */
    private static final int CAPACITY = 2;

    /**
     * Minimal cleanup delay (the implementation requires at least 10 ms).
     */
    private static final int CLEANUP_DELAY_MILLIS = 10;

    /**
     * Default capacity used for most tests (greater than 0).
     */
    private static final int DEFAULT_CAPACITY = 2;

    /**
     * Simple key class with proper equals/hashCode.
     */
    static final class ComplexKey {

        final int id;

        final String name;

        ComplexKey(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof ComplexKey))
                return false;
            ComplexKey that = (ComplexKey) o;
            return id == that.id && Objects.equals(name, that.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id, name);
        }

        @Override
        public String toString() {
            return "ComplexKey{id=" + id + ", name='" + name + "'}";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh cache before each test.
        cache = new ThreadedLRUCacheStrategy<>(CAPACITY, CLEANUP_DELAY_MILLIS);
        // Normal cache instance used for the majority of tests.
        cache = new ThreadedLRUCacheStrategy<>(DEFAULT_CAPACITY, CLEANUP_DELAY_MILLIS);
    }

    @AfterEach
    void teardownAfterEach() {
        // with subsequent tests.
        cache.clear();
        // Ensure the cache is cleared so that background cleanup tasks do not interfere
        // Ensure background tasks are cancelled.
        cache.clear();
    }

    /**
     * Uses reflection to set a private field on the given target instance.
     *
     * @param target    the object whose field should be modified
     * @param fieldName the name of the private field
     * @param value     the new value to assign
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    void put_NewEntry_ReturnsNullAndIncreasesSize() {
        assertEquals(0, cache.size(), "Cache should start empty");
        // Insert a new key/value pair.
        Integer previous = cache.put("one", 1);
        assertNull(previous, "put() should return null for a new key");
        assertEquals(1, cache.size(), "Cache size should increase after a new entry");
        assertEquals(1, cache.get("one"), "Stored value should be retrievable");
    }

    @Test
    void put_ExistingKey_ReturnsOldValue() {
        cache.put("alpha", 10);
        assertEquals(1, cache.size());
        // Replace the value for the same key.
        Integer old = cache.put("alpha", 20);
        assertEquals(10, old, "put() should return the previous value for an existing key");
        assertEquals(1, cache.size(), "Cache size must stay the same when updating an existing key");
        assertEquals(20, cache.get("alpha"), "New value should replace the old one");
    }

    @Test
    void put_ExceedsCapacity_TriggersEvictionOfLeastRecentlyUsed() throws InterruptedException {
        // Fill the cache up to its capacity.
        cache.put("first", 1);
        cache.put("second", 2);
        assertEquals(CAPACITY, cache.size(), "Cache should be at its configured capacity");
        // Access "first" to make it *most* recently used.
        assertEquals(1, cache.get("first"));
        // Insert a third entry, which exceeds capacity and should cause eviction.
        cache.put("third", 3);
        // The cleanup is scheduled asynchronously; give it a short time to run.
        // The delay configured in the constructor is the minimum interval between
        // cleanup runs, so waiting a little longer guarantees the task has executed.
        TimeUnit.MILLISECONDS.sleep(CLEANUP_DELAY_MILLIS * 2L);
        // After eviction, size must be back to the capacity.
        assertEquals(CAPACITY, cache.size(), "Cache size must not exceed its capacity after eviction");
        // "second" was the least‑recently‑used entry and should have been removed.
        assertFalse(cache.containsKey("second"), "Least‑recently‑used entry should be evicted");
        assertTrue(cache.containsKey("first"), "Most‑recently‑used entry must remain");
        assertTrue(cache.containsKey("third"), "Newly added entry must remain");
    }

    @Test
    void put_ExceedsCapacity_TriggersCleanup() throws Exception {
        // Fill to capacity
        cache.put("first", 1);
        cache.put("second", 2);
        assertEquals(DEFAULT_CAPACITY, cache.size());
        // Access "first" to make it MRU
        assertEquals(1, cache.get("first"));
        // Replace executor with a mock to verify scheduling
        ScheduledExecutorService mockExec = mock(ScheduledExecutorService.class);
        when(mockExec.schedule(any(Runnable.class), anyLong(), any(TimeUnit.class))).thenReturn(mock(ScheduledFuture.class));
        setPrivateField(cache, "executor", mockExec);
        // Insert third entry – should schedule cleanup
        cache.put("third", 3);
        // Give a tiny pause for any async work (not strictly required because we mock)
        TimeUnit.MILLISECONDS.sleep(CLEANUP_DELAY_MILLIS * 2L);
        // Verify that a cleanup task was submitted
        verify(mockExec, atLeastOnce()).schedule(any(Runnable.class), anyLong(), any(TimeUnit.class));
        // After cleanup the size must be back to capacity
        // (the mock does not actually remove entries, so we only assert that size ≤ capacity)
        assertTrue(cache.size() <= DEFAULT_CAPACITY);
    }

    @Test
    void put_NullKey_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> cache.put(null, 123));
    }

    @Test
    void put_NullValueForNewKey_StoresNullAndReturnsNull() {
        Integer previous = cache.put("nullValueKey", null);
        assertNull(previous);
        assertTrue(cache.containsKey("nullValueKey"));
        assertNull(cache.get("nullValueKey"));
    }

    @Test
    void put_NullValueForExistingKey_ReturnsOldNonNullValue() {
        cache.put("existingNullValueKey", 999);
        Integer old = cache.put("existingNullValueKey", null);
        assertEquals(999, old);
        assertNull(cache.get("existingNullValueKey"));
    }

    @Test
    void put_CapacityZero_TriggersImmediateCleanup() throws Exception {
        ThreadedLRUCacheStrategy<String, Integer> zeroCapCache = new ThreadedLRUCacheStrategy<>(0, CLEANUP_DELAY_MILLIS);
        // Replace executor with a mock to capture the scheduling call
        ScheduledExecutorService mockExec = mock(ScheduledExecutorService.class);
        when(mockExec.schedule(any(Runnable.class), anyLong(), any(TimeUnit.class))).thenReturn(mock(ScheduledFuture.class));
        setPrivateField(zeroCapCache, "executor", mockExec);
        // Inserting any entry exceeds capacity (size 1 > 0)
        zeroCapCache.put("capacityZeroKey", 42);
        // Verify cleanup was scheduled
        verify(mockExec, atLeastOnce()).schedule(any(Runnable.class), anyLong(), any(TimeUnit.class));
    }

    @Test
    void put_OverCapacityExistingKey_DoesNotScheduleAnotherCleanup() throws Exception {
        // Fill cache beyond capacity first
        cache.put("a", 1);
        cache.put("b", 2);
        // triggers cleanup (size 3 > 2)
        cache.put("c", 3);
        // Replace executor with a mock after the first cleanup to observe further calls
        ScheduledExecutorService mockExec = mock(ScheduledExecutorService.class);
        setPrivateField(cache, "executor", mockExec);
        // Updating an existing key should not cause another cleanup
        Integer old = cache.put("b", 20);
        assertEquals(2, old);
        verifyNoInteractions(mockExec);
    }

    @Test
    void put_CustomKey_NewEntry_ReturnsNull() {
        ThreadedLRUCacheStrategy<ComplexKey, String> cCache = new ThreadedLRUCacheStrategy<>(DEFAULT_CAPACITY, CLEANUP_DELAY_MILLIS);
        ComplexKey key = new ComplexKey(1, "A");
        assertNull(cCache.put(key, "complexValue"));
        assertEquals("complexValue", cCache.get(key));
    }

    @Test
    void put_CustomKey_EqualExisting_ReturnsPrevious() {
        ThreadedLRUCacheStrategy<ComplexKey, String> cCache = new ThreadedLRUCacheStrategy<>(DEFAULT_CAPACITY, CLEANUP_DELAY_MILLIS);
        ComplexKey key1 = new ComplexKey(1, "A");
        // equal to key1
        ComplexKey key2 = new ComplexKey(1, "A");
        cCache.put(key1, "complexValue");
        String old = cCache.put(key2, "newComplexValue");
        assertEquals("complexValue", old);
        assertEquals("newComplexValue", cCache.get(key1));
    }

    @Test
    void put_UnderlyingMapThrowsUnsupportedOperationException_Propagates() throws Exception {
        // Create a cache with a mocked map that throws on put
        ThreadedLRUCacheStrategy<String, Integer> spyCache = new ThreadedLRUCacheStrategy<>(DEFAULT_CAPACITY, CLEANUP_DELAY_MILLIS);
        @SuppressWarnings("unchecked")
        ConcurrentMap<String, ?> mockMap = mock(ConcurrentMap.class);
        when(mockMap.put(anyString(), any())).thenThrow(new UnsupportedOperationException("map is unmodifiable"));
        setPrivateField(spyCache, "cache", mockMap);
        assertThrows(UnsupportedOperationException.class, () -> spyCache.put("anyKey", 1));
    }

    @Test
    void put_UnderlyingMapThrowsRuntimeException_Propagates() throws Exception {
        ThreadedLRUCacheStrategy<String, Integer> spyCache = new ThreadedLRUCacheStrategy<>(DEFAULT_CAPACITY, CLEANUP_DELAY_MILLIS);
        @SuppressWarnings("unchecked")
        ConcurrentMap<String, ?> mockMap = mock(ConcurrentMap.class);
        when(mockMap.put(anyString(), any())).thenThrow(new RuntimeException("simulated failure"));
        setPrivateField(spyCache, "cache", mockMap);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> spyCache.put("anyKey", 1));
        assertEquals("simulated failure", ex.getMessage());
    }

    @Test
    void put_CleanupSchedulingRejectedExecutionException_Propagates() throws Exception {
        ThreadedLRUCacheStrategy<String, Integer> zeroCapCache = new ThreadedLRUCacheStrategy<>(0, CLEANUP_DELAY_MILLIS);
        // Mock executor that rejects submissions
        ScheduledExecutorService mockExec = mock(ScheduledExecutorService.class);
        when(mockExec.schedule(any(Runnable.class), anyLong(), any(TimeUnit.class))).thenThrow(new RejectedExecutionException("executor shut down"));
        setPrivateField(zeroCapCache, "executor", mockExec);
        // Inserting any entry exceeds capacity and triggers cleanup scheduling
        assertThrows(RejectedExecutionException.class, () -> zeroCapCache.put("keyExceedingCapacity", 1));
    }

    @Test
    void put_CleanupSchedulingNullExecutor_ThrowsNullPointerException() throws Exception {
        ThreadedLRUCacheStrategy<String, Integer> cacheWithNullExec = new ThreadedLRUCacheStrategy<>(0, CLEANUP_DELAY_MILLIS);
        // Force the internal executor reference to null via reflection
        setPrivateField(cacheWithNullExec, "executor", null);
        assertThrows(NullPointerException.class, () -> cacheWithNullExec.put("keyNullExecutor", 1));
    }

    @Test
    void put_SizeMethodThrowsIllegalStateException_Propagates() throws Exception {
        ThreadedLRUCacheStrategy<String, Integer> cacheWithBadSize = new ThreadedLRUCacheStrategy<>(DEFAULT_CAPACITY, CLEANUP_DELAY_MILLIS);
        // Spy on the cache to override size()
        ThreadedLRUCacheStrategy<String, Integer> spy = spy(cacheWithBadSize);
        doThrow(new IllegalStateException("size corrupted")).when(spy).size();
        // The put itself succeeds, but the subsequent size check should throw
        assertThrows(IllegalStateException.class, () -> spy.put("anyKey", 1));
    }
}
