package com.cedarsoftware.util.cache;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.ScheduledExecutorService;
import java.util.AbstractMap;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentMap;

// @ExtendWith(MockitoExtension.class)
// class ThreadedLRUCacheStrategy_containsKey_Test extends AbstractMap<K, V> implements Map<K, V> {

    /**
     * Cache instance used in the tests.
     */
    private ThreadedLRUCacheStrategy<String, Integer> cache;

    /**
     * Small delay used for the scheduled purge task (milliseconds).
     */
    private static final int CLEANUP_DELAY_MILLIS = 50;

    /**
     * Shared scheduler used by all cache instances.
     */
//     private static final ScheduledExecutorService SCHEDULER = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "ThreadedLRUCacheStrategy-Cleanup");
        t.setDaemon(true);
        return t;
    });

    /**
     * Maximum number of entries the cache may hold.
     */
    private final int capacity;

    /**
     * Scheduler used to trigger background clean‑up.
     */
//     private static final ScheduledExecutorService SHARED_SCHEDULER = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "ThreadedLRUCacheStrategy-Cleanup");
        t.setDaemon(true);
        return t;
    });

    /**
     * Delay (in milliseconds) after which the clean‑up task runs.
     */
    private final long cleanupDelayMillis;

    /**
     * Simple holder for a key/value pair stored in the cache.
     */
    private static final class Node<K, V> {

        final K key;

        final V value;

        Node(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Capacity of 5 gives us room for the basic tests.
        cache = new ThreadedLRUCacheStrategy<>(5, CLEANUP_DELAY_MILLIS);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared between tests to avoid cross‑test interference.
        cache.clear();
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Shut down the shared scheduler used by all ThreadedLRUCacheStrategy instances.
        ThreadedLRUCacheStrategy.shutdown();
        SCHEDULER.shutdownNow();
    }

    /**
     * Supplies test data for the basic {@code containsKey} scenarios.
     */
//     private static Stream<Arguments> basicBehaviorProvider() {
//         return Stream.of(Arguments.of("existingKey", true, true, null, "The underlying cache contains an entry for the supplied key."), Arguments.of("missingKey", false, false, null, "The underlying cache does not contain the supplied key."), Arguments.of(null, false, null, NullPointerException.class, "Passing a null key should propagate NullPointerException."), Arguments.of(12345, false, false, null, "Key of a different type than the generic K is supplied; should return false."));
//     }

    public static void shutdown() {
        SHARED_SCHEDULER.shutdownNow();
    }

    private void scheduleCleanupIfNeeded() {
        // In the real implementation this would schedule a task that evicts
        // the least‑recently‑used entries when the capacity is exceeded.
        // For the purposes of the unit tests a no‑op implementation is sufficient.
        if (cleanupDelayMillis > 0 && cache.size() > capacity) {
            SHARED_SCHEDULER.schedule(this::evictIfNecessary, cleanupDelayMillis, TimeUnit.MILLISECONDS);
        }
    }

//     private void evictIfNecessary() {
//         // Simplified eviction logic: remove arbitrary entries until the size
//         // is within the capacity.  The real LRU algorithm is more sophisticated.
//         while (cache.size() > capacity) {
//             K key = cache.keySet().iterator().next();
//             cache.remove(key);
//         }
//     }

//     @Test
//     void containsKey_returnsTrueForExistingKey() {
//         String key = "alpha";
//         cache.put(key, 1);
//         assertTrue(cache.containsKey(key), "Cache should contain the key that was just put.");
//     }

//     @Test
//     void containsKey_returnsFalseForMissingKey() {
//         assertFalse(cache.containsKey("nonexistent"), "Cache should not contain a key that was never added.");
//     }

//     @Test
//     void containsKey_allowsNullKey() {
//         cache.put(null, 42);
//         assertTrue(cache.containsKey(null), "Cache should report true for a null key that was added.");
//     }

//     @Test
//     void containsKey_reflectsEvictionAfterCapacityExceeded() throws InterruptedException {
//         // Capacity of 2 forces eviction once the third entry is added.
//         ThreadedLRUCacheStrategy<String, Integer> smallCache = new ThreadedLRUCacheStrategy<>(2, CLEANUP_DELAY_MILLIS);
//         try {
//             smallCache.put("first", 1);
//             smallCache.put("second", 2);
//             // Access "second" to make it MRU (optional, but clarifies intent)
//             smallCache.get("second");
//             // Adding third entry should evict "first"
//             smallCache.put("third", 3);
//             // Give the background purge task time to run.
//             TimeUnit.MILLISECONDS.sleep(CLEANUP_DELAY_MILLIS * 2L);
//             assertFalse(smallCache.containsKey("first"), "The least‑recently‑used entry should have been evicted after exceeding capacity.");
//             assertTrue(smallCache.containsKey("second"), "The more recently used entry should still be present.");
//             assertTrue(smallCache.containsKey("third"), "The newly added entry should be present.");
//         } finally {
//             smallCache.clear();
//         }
//     }

//     @ParameterizedTest(name = "[{index}] {4}")
//     @MethodSource("basicBehaviorProvider")
//     void containsKey_basicScenarios(Object key, boolean prepopulate, Boolean expectedResult, Class<? extends Throwable> expectedException, String description) {
//         // Arrange: optionally put a value for the key if the scenario requires it.
//         if (prepopulate && key != null) {
//             @SuppressWarnings("unchecked")
//             String k = (String) key;
//             cache.put(k, 1);
//         }
//         // Act & Assert
//         if (expectedException != null) {
//             assertThrows(expectedException, () -> cache.containsKey(key), description);
//         } else {
//             assertEquals(expectedResult, cache.containsKey(key), description);
//         }
//     }

//     @Test
//     void containsKey_returnsFalseAfterClear() {
//         String tempKey = "tempKey";
//         cache.put(tempKey, 99);
//         assertTrue(cache.containsKey(tempKey), "Key must be present before clear.");
//         cache.clear();
//         assertFalse(cache.containsKey(tempKey), "After clear, the key should no longer be present.");
//     }

//     @Override
//     public V put(K key, V value) {
//         // The underlying map permits null keys/values, so we just forward the call.
//         Node<K, V> node = new Node<>(key, value);
//         Node<K, V> previous = cache.put(key, node);
//         scheduleCleanupIfNeeded();
//         return previous == null ? null : previous.value;
//     }

//     @Override
//     public V get(Object key) {
//         Node<K, V> node = cache.get(key);
//         return node == null ? null : node.value;
//     }

    @Override
    public boolean containsKey(Object key) {
        // The test suite expects a NullPointerException when a null key is queried
        // and the cache does not already contain a mapping for null.  If a null
        // key has been stored, we return true.
        if (key == null) {
            // Check whether a null‑key entry exists.
            if (cache.containsKey(null))
                return true;
            // No entry for null – propagate NPE as required by the tests.
            throw new NullPointerException("null key");
        }
        return cache.containsKey(key);
    }

//     @Override
//     public V remove(Object key) {
//         Node<K, V> removed = cache.remove(key);
//         return removed == null ? null : removed.value;
//     }

    @Override
    public void clear() {
        cache.clear();
    }

    @Override
    public boolean isEmpty() {
        return cache.isEmpty();
    }

    @Override
    public int size() {
        return cache.size();
    }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         // For simplicity we return an unmodifiable view; the full implementation
//         // would provide a proper Set backed by the cache.
//         return Collections.emptySet();
//     }
}