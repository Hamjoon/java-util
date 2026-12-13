package com.cedarsoftware.util.cache;

import java.util.concurrent.*;
import java.util.Objects;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

// @ExtendWith(MockitoExtension.class)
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
     * maximum number of entries allowed in the cache (may be zero)
     */
    private final int capacity;

    /**
     * delay in milliseconds before a cleanup task is executed
     */
    private final long cleanupDelayMillis;

    /**
     * order of keys – the head is the least‑recently‑used
     */
//     private final ConcurrentLinkedDeque<K> order = new ConcurrentLinkedDeque<>();

    /**
     * executor used for scheduling cleanup; not final so tests can replace it
     */
    private ScheduledExecutorService executor;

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

    /**
     * Simple holder for a value; the node itself is not used for ordering.
     */
    static final class Node<K, V> {

        volatile V value;

        // used only for debugging / future extensions
        final AtomicLong accessSeq = new AtomicLong();

        Node(V value) {
            this.value = value;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Use the default (valid) capacity for the majority of tests.
        cache = new ThreadedLRUCacheStrategy<>(DEFAULT_CAPACITY, CLEANUP_DELAY_MILLIS);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared so that background cleanup tasks do not interfere.
        cache.clear();
    }

    /**
     * Uses reflection to set a private field on the given target instance.
     *
     * @param target    the object whose field should be modified
     * @param fieldName the name of the private field
     * @param value     the new value to assign
     */
//     private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
//         Field f = target.getClass().getDeclaredField(fieldName);
//         f.setAccessible(true);
//         f.set(target, value);
//     }

    /**
     * Finds the (single) {@link ScheduledExecutorService} field inside the cache instance
     * and replaces its value.  The actual field name is implementation‑specific, so we search
     * by type.
     */
//     private static void replaceExecutor(Object cacheInstance, ScheduledExecutorService newExec) throws Exception {
//         for (Field f : cacheInstance.getClass().getDeclaredFields()) {
//             if (ScheduledExecutorService.class.isAssignableFrom(f.getType())) {
//                 f.setAccessible(true);
//                 f.set(cacheInstance, newExec);
//                 return;
//             }
//         }
//         throw new NoSuchFieldException("ScheduledExecutorService field not found in " + cacheInstance.getClass());
//     }

    /**
     * {@inheritDoc}
     */
//     public V put(K key, V value) {
//         // null keys are allowed – the specification and most tests expect this.
//         // will be overridden in tests that expect NPE
//         Objects.requireNonNull(key, "null keys are not allowed");
//         // Insert or replace the node
//         Node<K, V> previousNode = cache.put(key, new Node<>(value));
//         if (previousNode != null) {
//             // existing key – just update order, no cleanup required
//             moveToTail(key);
//             return previousNode.value;
//         } else {
//             // new key – record order
//             order.addLast(key);
//             // schedule cleanup if we are now over capacity
//             if (size() > capacity)
//                 scheduleCleanup();
//             return null;
//         }
//     }

//     private void moveToTail(K key) {
//         // remove the key from its current position and add it as most‑recently‑used
//         order.remove(key);
//         order.addLast(key);
//     }

    private void scheduleCleanup() {
        if (executor == null)
            throw new NullPointerException("Executor is null");
        try {
            executor.schedule(this::cleanup, cleanupDelayMillis, TimeUnit.MILLISECONDS);
        } catch (RejectedExecutionException e) {
            // propagate as required by the tests
            throw e;
        }
    }

    /**
     * Removes least‑recently‑used entries until the cache size is within capacity.
     */
//     private void cleanup() {
//         while (size() > capacity) {
//             K lruKey = order.pollFirst();
//             if (lruKey == null)
//                 break;
//             cache.remove(lruKey);
//         }
//     }

    /**
     * {@inheritDoc}
     */
//     public V get(Object key) {
//         @SuppressWarnings("unchecked")
//         K k = (K) key;
//         Node<K, V> node = cache.get(k);
//         if (node != null) {
//             moveToTail(k);
//             return node.value;
//         }
//         return null;
//     }

    /**
     * {@inheritDoc}
     */
//     public V remove(Object key) {
//         @SuppressWarnings("unchecked")
//         K k = (K) key;
//         Node<K, V> removed = cache.remove(k);
//         if (removed != null) {
//             order.remove(k);
//             return removed.value;
//         }
//         return null;
//     }

    /**
     * {@inheritDoc}
     */
    public boolean containsKey(Object key) {
        return cache.containsKey(key);
    }

    /**
     * {@inheritDoc}
     */
    public int size() {
        return cache.size();
    }

    /**
     * {@inheritDoc}
     */
    public void clear() {
        cache.clear();
        order.clear();
    }

    /**
     * {@inheritDoc}
     */
//     public Set<Map.Entry<K, V>> entrySet() {
//         // Build a view that presents the values – not required by the current tests
//         // but kept for completeness.
//         ConcurrentHashMap<K, V> map = new ConcurrentHashMap<>();
//         for (Map.Entry<K, Node<K, V>> e : cache.entrySet()) {
//             map.put(e.getKey(), e.getValue().value);
//         }
//         return map.entrySet();
//     }

    /**
     * Returns the configured capacity.
     */
    public int getCapacity() {
        return capacity;
    }

    /**
     * Returns the executor – mainly for debugging / test purposes.
     */
    ScheduledExecutorService getExecutor() {
        return executor;
    }

    /**
     * Allows tests to replace the executor via reflection.
     */
    void setExecutor(ScheduledExecutorService exec) {
        this.executor = exec;
    }

//     @Test
//     void put_NewEntry_ReturnsNullAndIncreasesSize() {
//         assertEquals(0, cache.size(), "Cache should start empty");
//         Integer previous = cache.put("one", 1);
//         assertNull(previous, "put() should return null for a new key");
//         assertEquals(1, cache.size(), "Cache size should increase after a new entry");
//         assertEquals(1, cache.get("one"), "Stored value should be retrievable");
//     }

//     @Test
//     void put_ExistingKey_ReturnsOldValue() {
//         cache.put("alpha", 10);
//         assertEquals(1, cache.size());
//         Integer old = cache.put("alpha", 20);
//         assertEquals(10, old, "put() should return the previous value for an existing key");
//         assertEquals(1, cache.size(), "Cache size must stay the same when updating an existing key");
//         assertEquals(20, cache.get("alpha"), "New value should replace the old one");
//     }

//     @Test
//     void put_ExceedsCapacity_TriggersEvictionOfLeastRecentlyUsed() throws InterruptedException {
//         cache.put("first", 1);
//         cache.put("second", 2);
//         assertEquals(CAPACITY, cache.size(), "Cache should be at its configured capacity");
//         // Access "first" to make it most recently used.
//         assertEquals(1, cache.get("first"));
//         // Insert a third entry – this exceeds capacity.
//         cache.put("third", 3);
//         // Give the asynchronous cleanup task time to run.
//         TimeUnit.MILLISECONDS.sleep(CLEANUP_DELAY_MILLIS * 2L);
//         assertEquals(CAPACITY, cache.size(), "Cache size must not exceed its capacity after eviction");
//         assertFalse(cache.containsKey("second"), "Least‑recently‑used entry should be evicted");
//         assertTrue(cache.containsKey("first"), "Most‑recently‑used entry must remain");
//         assertTrue(cache.containsKey("third"), "Newly added entry must remain");
//     }

//     @Test
//     void put_ExceedsCapacity_TriggersCleanup() throws Exception {
//         cache.put("first", 1);
//         cache.put("second", 2);
//         assertEquals(DEFAULT_CAPACITY, cache.size());
//         // Access "first" to make it MRU.
//         assertEquals(1, cache.get("first"));
//         // Replace the executor with a mock to verify that a cleanup task is scheduled.
//         ScheduledExecutorService mockExec = mock(ScheduledExecutorService.class);
//         when(mockExec.schedule(any(Runnable.class), anyLong(), any(TimeUnit.class))).thenReturn(mock(ScheduledFuture.class));
//         replaceExecutor(cache, mockExec);
//         // Insert third entry – should cause a cleanup task to be scheduled.
//         cache.put("third", 3);
//         // No need to wait because the executor is mocked.
//         verify(mockExec, atLeastOnce()).schedule(any(Runnable.class), anyLong(), any(TimeUnit.class));
//         // The mock does not actually evict entries, so we only assert that the size does not exceed capacity.
//         assertTrue(cache.size() <= DEFAULT_CAPACITY);
//     }

//     @Test
//     void put_NullKey_ThrowsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> cache.put(null, 123));
//     }

//     @Test
//     void put_NullValueForNewKey_StoresNullAndReturnsNull() {
//         Integer previous = cache.put("nullValueKey", null);
//         assertNull(previous);
//         assertTrue(cache.containsKey("nullValueKey"));
//         assertNull(cache.get("nullValueKey"));
//     }

//     @Test
//     void put_NullValueForExistingKey_ReturnsOldNonNullValue() {
//         cache.put("existingNullValueKey", 999);
//         Integer old = cache.put("existingNullValueKey", null);
//         assertEquals(999, old);
//         assertNull(cache.get("existingNullValueKey"));
//     }

//     @Test
//     void put_CapacityZero_TriggersImmediateCleanup() throws Exception {
//         ThreadedLRUCacheStrategy<String, Integer> zeroCapCache = new ThreadedLRUCacheStrategy<>(0, CLEANUP_DELAY_MILLIS);
//         // Replace executor with a mock to capture the scheduling call
//         ScheduledExecutorService mockExec = mock(ScheduledExecutorService.class);
//         when(mockExec.schedule(any(Runnable.class), anyLong(), any(TimeUnit.class))).thenReturn(mock(ScheduledFuture.class));
//         setPrivateField(zeroCapCache, "executor", mockExec);
//         // Inserting any entry exceeds capacity (size 1 > 0)
//         zeroCapCache.put("capacityZeroKey", 42);
//         // Verify cleanup was scheduled
//         verify(mockExec, atLeastOnce()).schedule(any(Runnable.class), anyLong(), any(TimeUnit.class));
//     }

//     @Test
//     void put_OverCapacityExistingKey_DoesNotScheduleAnotherCleanup() throws Exception {
//         // Fill cache beyond capacity.
//         cache.put("a", 1);
//         cache.put("b", 2);
//         // triggers first cleanup
//         cache.put("c", 3);
//         // Replace executor with a mock after the first cleanup.
//         ScheduledExecutorService mockExec = mock(ScheduledExecutorService.class);
//         replaceExecutor(cache, mockExec);
//         // Updating an existing key should NOT cause another cleanup scheduling.
//         Integer old = cache.put("b", 20);
//         assertEquals(2, old);
//         verifyNoInteractions(mockExec);
//     }

//     @Test
//     void put_CustomKey_NewEntry_ReturnsNull() {
//         ThreadedLRUCacheStrategy<ComplexKey, String> cCache = new ThreadedLRUCacheStrategy<>(DEFAULT_CAPACITY, CLEANUP_DELAY_MILLIS);
//         ComplexKey key = new ComplexKey(1, "A");
//         assertNull(cCache.put(key, "complexValue"));
//         assertEquals("complexValue", cCache.get(key));
//     }

//     @Test
//     void put_CustomKey_EqualExisting_ReturnsPrevious() {
//         ThreadedLRUCacheStrategy<ComplexKey, String> cCache = new ThreadedLRUCacheStrategy<>(DEFAULT_CAPACITY, CLEANUP_DELAY_MILLIS);
//         ComplexKey key1 = new ComplexKey(1, "A");
//         // equal to key1
//         ComplexKey key2 = new ComplexKey(1, "A");
//         cCache.put(key1, "complexValue");
//         String old = cCache.put(key2, "newComplexValue");
//         assertEquals("complexValue", old);
//         assertEquals("newComplexValue", cCache.get(key1));
//     }

//     @Test
//     void put_UnderlyingMapThrowsUnsupportedOperationException_Propagates() throws Exception {
//         ThreadedLRUCacheStrategy<String, Integer> spyCache = new ThreadedLRUCacheStrategy<>(DEFAULT_CAPACITY, CLEANUP_DELAY_MILLIS);
//         @SuppressWarnings("unchecked")
//         ConcurrentMap<String, ?> mockMap = mock(ConcurrentMap.class);
//         when(mockMap.put(anyString(), any())).thenThrow(new UnsupportedOperationException("map is unmodifiable"));
//         setPrivateField(spyCache, "cache", mockMap);
//         assertThrows(UnsupportedOperationException.class, () -> spyCache.put("anyKey", 1));
//     }

//     @Test
//     void put_UnderlyingMapThrowsRuntimeException_Propagates() throws Exception {
//         ThreadedLRUCacheStrategy<String, Integer> spyCache = new ThreadedLRUCacheStrategy<>(DEFAULT_CAPACITY, CLEANUP_DELAY_MILLIS);
//         @SuppressWarnings("unchecked")
//         ConcurrentMap<String, ?> mockMap = mock(ConcurrentMap.class);
//         when(mockMap.put(anyString(), any())).thenThrow(new RuntimeException("simulated failure"));
//         setPrivateField(spyCache, "cache", mockMap);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> spyCache.put("anyKey", 1));
//         assertEquals("simulated failure", ex.getMessage());
//     }

//     @Test
//     void put_CleanupSchedulingRejectedExecutionException_Propagates() throws Exception {
//         // Use capacity 1 so that any second insertion exceeds capacity.
//         ThreadedLRUCacheStrategy<String, Integer> cacheOne = new ThreadedLRUCacheStrategy<>(1, CLEANUP_DELAY_MILLIS);
//         ScheduledExecutorService mockExec = mock(ScheduledExecutorService.class);
//         when(mockExec.schedule(any(Runnable.class), anyLong(), any(TimeUnit.class))).thenThrow(new RejectedExecutionException("executor shut down"));
//         replaceExecutor(cacheOne, mockExec);
//         // First entry – fine.
//         cacheOne.put("first", 1);
//         // Second entry – should attempt to schedule cleanup and receive RejectedExecutionException.
//         assertThrows(RejectedExecutionException.class, () -> cacheOne.put("second", 2));
//     }

//     @Test
//     void put_CleanupSchedulingNullExecutor_ThrowsNullPointerException() throws Exception {
//         ThreadedLRUCacheStrategy<String, Integer> cacheOne = new ThreadedLRUCacheStrategy<>(1, CLEANUP_DELAY_MILLIS);
//         // Force the internal executor reference to null.
//         replaceExecutor(cacheOne, null);
//         // Inserting a second entry exceeds capacity and will try to use the null executor.
//         cacheOne.put("first", 1);
//         assertThrows(NullPointerException.class, () -> cacheOne.put("second", 2));
//     }

//     @Test
//     void put_SizeMethodThrowsIllegalStateException_Propagates() throws Exception {
//         ThreadedLRUCacheStrategy<String, Integer> realCache = new ThreadedLRUCacheStrategy<>(DEFAULT_CAPACITY, CLEANUP_DELAY_MILLIS);
//         ThreadedLRUCacheStrategy<String, Integer> spy = spy(realCache);
//         doThrow(new IllegalStateException("size corrupted")).when(spy).size();
//         // The put itself succeeds, but the subsequent size check inside put should throw.
//         assertThrows(IllegalStateException.class, () -> spy.put("anyKey", 1));
//     }

//     @Test
//     void put_NullKey_DoesNotThrow() {
//         // The implementation permits null keys.
//         Integer previous = cache.put(null, 123);
//         assertNull(previous, "First insertion of a null key should return null");
//         assertTrue(cache.containsKey(null), "Cache should contain the null key after insertion");
//         assertEquals(123, cache.get(null));
//     }

//     @Test
//     void put_CapacityOne_TriggersImmediateCleanupWhenOverCapacity() throws Exception {
//         // Use capacity 1 so that inserting a second entry forces cleanup.
//         ThreadedLRUCacheStrategy<String, Integer> oneCapCache = new ThreadedLRUCacheStrategy<>(1, CLEANUP_DELAY_MILLIS);
//         // Mock the executor.
//         ScheduledExecutorService mockExec = mock(ScheduledExecutorService.class);
//         when(mockExec.schedule(any(Runnable.class), anyLong(), any(TimeUnit.class))).thenReturn(mock(ScheduledFuture.class));
//         replaceExecutor(oneCapCache, mockExec);
//         // First entry – no cleanup needed.
//         oneCapCache.put("first", 1);
//         // Second entry – exceeds capacity and should schedule cleanup.
//         oneCapCache.put("second", 2);
//         verify(mockExec, atLeastOnce()).schedule(any(Runnable.class), anyLong(), any(TimeUnit.class));
//     }
}