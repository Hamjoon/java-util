package com.cedarsoftware.util.cache;

import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

// @ExtendWith(MockitoExtension.class)
// class ThreadedLRUCacheStrategy_put_Test implements Map<K, V> {

    /**
     * Cache instance used in the tests.
     */
    private ThreadedLRUCacheStrategy<String, String> cache;

    /**
     * The capacity is deliberately small so that we can trigger the eviction logic
     * with only a few {@code put} calls.
     */
    private static final int CAPACITY = 2;

    /**
     * The cleanup delay is not relevant for the immediate cleanup that {@code put}
     * triggers when the capacity is exceeded, but it must satisfy the constructor’s
     * validation rules.
     */
    private static final int CLEANUP_DELAY_MILLIS = 100;

    /**
     * Maximum number of entries the cache may hold.
     */
    private final int capacity;

    /**
     * How often (in milliseconds) the background purge task runs.
     */
    private final int cleanupDelayMillis;

    /**
     * Shared scheduler for all cache instances.
     */
    private static volatile ScheduledExecutorService scheduler;

    /**
     * Periodic purge task reference (kept only to allow cancellation on shutdown).
     */
    private static volatile Runnable purgeTask;

    /**
     * Wrapper for a cache entry that stores the value and a timestamp used for
     * LRU ordering.
     */
    static final class Node<K, V> {

        final K key;

        volatile V value;

        // updated on put / get
        volatile long timestamp;

        Node(K key, V value, long timestamp) {
            this.key = key;
            this.value = value;
            this.timestamp = timestamp;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh cache for every test to avoid cross‑test contamination.
        cache = new ThreadedLRUCacheStrategy<>(CAPACITY, CLEANUP_DELAY_MILLIS);
    }

//     @AfterEach
    void teardownAfterEach() {
        if (cache != null) {
            cache.clear();
        }
        // reset the shared scheduler after each test to avoid cross‑test interference
        ThreadedLRUCacheStrategy.shutdown();
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Shut down the shared scheduler used by all ThreadedLRUCacheStrategy instances.
        ThreadedLRUCacheStrategy.shutdown();
    }

    /**
     * Creates a fresh cache with the given capacity and populates it with the supplied entries.
     */
//     private ThreadedLRUCacheStrategy<Object, Object> createCache(int capacity, List<Map.Entry<Object, Object>> initialEntries) {
//         ThreadedLRUCacheStrategy<Object, Object> c = new ThreadedLRUCacheStrategy<>(capacity, CLEANUP_DELAY_MILLIS);
//         if (initialEntries != null) {
//             for (Map.Entry<Object, Object> e : initialEntries) {
//                 c.put(e.getKey(), e.getValue());
//             }
//         }
//         return c;
//     }

    /**
     * Returns a mutable map entry (used for building initial entry lists).
     */
//     private static Map.Entry<Object, Object> entry(Object k, Object v) {
//         return new AbstractMap.SimpleEntry<>(k, v);
//     }

    /**
     * Uses reflection to replace the private {@code cache} field with the supplied value.
     */
//     private void setInternalCache(ThreadedLRUCacheStrategy<?, ?> target, ConcurrentMap<?, ?> newMap) throws Exception {
//         Field f = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
//         f.setAccessible(true);
//         f.set(target, newMap);
//     }

//     private static Stream<Arguments> provideInsertNewKeyWithoutExceedingCapacity() {
//         return Stream.of(Arguments.of(5, List.of(entry("X", 100), entry("Y", 200)), "Z", 300));
//     }

    /**
     * Ensures that {@link #scheduler} exists and is not shut down.
     * The method is synchronized only on the class object to avoid race conditions
     * when multiple cache instances are created concurrently.
     */
    private static synchronized void ensureScheduler() {
        if (scheduler == null || scheduler.isShutdown() || scheduler.isTerminated()) {
            // a single‑threaded daemon executor is enough for the periodic cleanup
            scheduler = new ScheduledThreadPoolExecutor(1, r -> {
                Thread t = new Thread(r);
                t.setDaemon(true);
                t.setName("ThreadedLRUCacheStrategy-PurgeThread");
                return t;
            });
        }
    }

    /**
     * Schedules the periodic purge task.  If the scheduler has been shut down,
     * it is recreated automatically.
     */
    private void schedulePurgeTask() {
        ensureScheduler();
        // we only need one purge task for all caches, so create it lazily
        if (purgeTask == null) {
            purgeTask = this::cleanup;
            // schedule at a fixed rate; the task is cheap, so a small delay is fine
            scheduler.scheduleAtFixedRate(purgeTask, cleanupDelayMillis, cleanupDelayMillis, TimeUnit.MILLISECONDS);
        }
    }

    /**
     * Shuts down the shared scheduler.  After this call the scheduler will be
     * recreated automatically when a new cache instance is constructed.
     */
    public static synchronized void shutdown() {
        if (scheduler != null) {
            scheduler.shutdownNow();
            scheduler = null;
            purgeTask = null;
        }
    }

    /**
     * Removes the least‑recently‑used entries until the cache size is within
     * the configured {@code capacity}.  The method is deliberately simple
     * (linear scan) because the cache sizes used in the unit tests are tiny.
     */
//     private void cleanup() {
//         if (capacity <= 0) {
//             // Capacity zero means the cache must be empty.
//             cache.clear();
//             return;
//         }
//         while (cache.size() > capacity) {
//             // Find the entry with the smallest timestamp.
//             K lruKey = null;
//             long oldest = Long.MAX_VALUE;
//             for (Map.Entry<K, Node<K, V>> e : cache.entrySet()) {
//                 long ts = e.getValue().timestamp;
//                 if (ts < oldest) {
//                     oldest = ts;
//                     lruKey = e.getKey();
//                 }
//             }
//             if (lruKey != null)
//                 cache.remove(lruKey);
//             else
//                 // should never happen, but guard against infinite loop
//                 break;
//         }
//     }

//     @Test
//     @DisplayName("put returns null when the key is new and stores the entry")
//     void putReturnsNullWhenKeyAbsent() {
//         // given
//         String key = "A";
//         String value = "first";
//         // when
//         String returned = (String) cache.put(key, value);
//         // then
//         assertNull(returned, "put should return null for a new key");
//         assertEquals(value, cache.get(key), "The value must be stored in the cache");
//         assertEquals(1, cache.size(), "Cache size should reflect the inserted entry");
//     }

//     @Test
//     @DisplayName("put returns the previous value when the key already exists")
//     void putReturnsOldValueWhenKeyExists() {
//         // given
//         String key = "B";
//         cache.put(key, "old");
//         // when
//         String returned = (String) cache.put(key, "new");
//         // then
//         assertEquals("old", returned, "put should return the previous value for an existing key");
//         assertEquals("new", cache.get(key), "The value must be updated to the new one");
//         assertEquals(1, cache.size(), "Cache size should remain unchanged after replacement");
//     }

//     @Test
//     @DisplayName("put triggers immediate cleanup when capacity is exceeded")
//     void putTriggersEvictionWhenCapacityExceeded() throws InterruptedException {
//         // given: fill the cache up to its capacity
//         cache.put("k1", "v1");
//         cache.put("k2", "v2");
//         // when: inserting a third entry forces eviction
//         cache.put("k3", "v3");
//         // The cleanup may run asynchronously; give it a tiny window to finish.
//         Thread.sleep(50);
//         // then
//         assertEquals(CAPACITY, cache.size(), "Cache size must not exceed the configured capacity after eviction");
//         // The least‑recently‑used entry (k1) should have been evicted.
//         assertNull(cache.get("k1"), "The LRU entry should have been removed");
//         assertEquals("v2", cache.get("k2"), "Remaining entries must stay intact");
//         assertEquals("v3", cache.get("k3"), "The newly added entry must be present");
//     }

//     @Test
//     @DisplayName("Negative capacity causes IllegalArgumentException on construction")
//     void negativeCapacity_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> new ThreadedLRUCacheStrategy<>(-5, CLEANUP_DELAY_MILLIS));
//     }

//     @Override
//     public V put(K key, V value) {
//         // high‑resolution timestamp
//         long now = System.nanoTime();
//         Node<K, V> newNode = new Node<>(key, value, now);
//         Node<K, V> oldNode = cache.put(key, newNode);
//         // update timestamp of the node we just inserted (or replaced)
//         newNode.timestamp = now;
//         // If we have exceeded capacity, clean up synchronously.
//         if (capacity > 0 && cache.size() > capacity)
//             cleanup();
//         return oldNode == null ? null : oldNode.value;
//     }

//     @Override
//     public V get(Object key) {
//         @SuppressWarnings("unchecked")
//         Node<K, V> node = cache.get((K) key);
//         if (node != null) {
//             // Update timestamp to reflect recent access (LRU semantics)
//             node.timestamp = System.nanoTime();
//             return node.value;
//         }
//         return null;
//     }

//     @Override
//     public V remove(Object key) {
//         Node<K, V> removed = cache.remove(key);
//         return removed == null ? null : removed.value;
//     }

//     @Override
//     public void clear() {
//         cache.clear();
//     }

//     @Override
//     public int size() {
//         return cache.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return cache.isEmpty();
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         return cache.containsKey(key);
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         for (Node<K, V> n : cache.values()) {
//             if (value == null ? n.value == null : value.equals(n.value))
//                 return true;
//         }
//         return false;
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         // Build a view that unwraps the internal Node objects.
//         Set<Entry<K, V>> set = Collections.newSetFromMap(new ConcurrentHashMap<>());
//         for (Map.Entry<K, Node<K, V>> e : cache.entrySet()) {
//             set.add(new AbstractMap.SimpleImmutableEntry<>(e.getKey(), e.getValue().value));
//         }
//         return set;
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         for (Map.Entry<? extends K, ? extends V> e : m.entrySet()) put(e.getKey(), e.getValue());
//     }

//     @Override
//     public Set<K> keySet() {
//         return cache.keySet();
//     }

//     @Override
//     public java.util.Collection<V> values() {
//         java.util.Collection<V> col = new java.util.ArrayList<>(cache.size());
//         for (Node<K, V> n : cache.values()) col.add(n.value);
//         return col;
//     }
}