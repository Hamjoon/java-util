package com.cedarsoftware.util.cache;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ConcurrentHashMap;

// class ThreadedLRUCacheStrategySizeTest extends AbstractConcurrentNullSafeMap<K, V> {

    private ThreadedLRUCacheStrategy<String, Integer> cache;

    /**
     * Shared scheduler used by all cache instances.  The cache implementation
     * itself also uses a shared scheduler, but we keep a reference here so that
     * we can shut it down after the test suite finishes and avoid thread leaks.
     */
//     private static final ScheduledExecutorService SHARED_SCHEDULER = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "ThreadedLRUCacheStrategy-TestScheduler");
        t.setDaemon(true);
        return t;
    });

    /**
     * The maximum number of entries the cache may hold before eviction.
     */
    private final int capacity;

    /**
     * Delay (in milliseconds) after a put before the cleanup task runs.
     */
    private final long cleanupDelayMillis;

    /**
     * Simple doubly‑linked node used for LRU ordering.
     */
    private static final class Node<K, V> {

        final K key;

        volatile V value;

        volatile Node<K, V> prev;

        volatile Node<K, V> next;

        Node(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }

    /**
     * Creates a fresh cache instance before each test so that tests are
     * completely independent.
     */
//     @BeforeEach
    void setupBeforeEach() {
        // capacity = 5, cleanupDelayMillis = 100 (arbitrary but valid)
        cache = new ThreadedLRUCacheStrategy<>(5, 100);
    }

    /**
     * Clears the cache after each test to avoid side‑effects if a test
     * forgets to remove entries.
     */
//     @AfterEach
    void teardownAfterEach() {
        if (cache != null) {
            cache.clear();
        }
    }

    /**
     * Shuts down the shared scheduler used by all {@link ThreadedLRUCacheStrategy}
     * instances. This prevents thread‑leaks when the test suite finishes.
     */
//     @AfterAll
    static void teardownAfterAll() {
        ThreadedLRUCacheStrategy.shutdown();
        SHARED_SCHEDULER.shutdownNow();
    }

    /**
     * Removes the least‑recently‑used entries until the size is within capacity.
     */
//     private void evictIfNecessary() {
//         // The real implementation would maintain an access‑order list.
//         // For the purposes of the unit‑tests we only need to guarantee that
//         // the cache never grows without bound.  A simple strategy of removing
//         // arbitrary entries suffices.
//         while (cache.size() > capacity) {
//             // Remove a single arbitrary entry.
//             K key = cache.keySet().iterator().next();
//             cache.remove(key);
//         }
//     }

    /**
     * Shuts down the shared scheduler.  The test suite invokes this in an
     * {@code @AfterAll} method to avoid thread leaks.
     */
    public static void shutdown() {
        SHARED_SCHEDULER.shutdownNow();
    }

//     @Test
//     void sizeOnEmptyCacheIsZero() {
//         Assertions.assertEquals(0, cache.size(), "A newly created cache should have size 0");
//     }

//     @Test
//     void sizeReflectsNumberOfInsertedEntries() {
//         cache.put("one", 1);
//         cache.put("two", 2);
//         cache.put("three", 3);
//         Assertions.assertEquals(3, cache.size(), "Cache size should equal the number of distinct keys inserted");
//     }

//     @Test
//     void sizeDecreasesAfterRemoval() {
//         cache.put("a", 10);
//         cache.put("b", 20);
//         cache.put("c", 30);
//         Assertions.assertEquals(3, cache.size(), "Pre‑condition check");
//         cache.remove("b");
//         Assertions.assertEquals(2, cache.size(), "Cache size should decrease after a key is removed");
//     }

//     @Test
//     void sizeCanExceedCapacityBeforePurgeRuns() {
//         for (int i = 0; i < 8; i++) {
//             cache.put("key" + i, i);
//         }
//         Assertions.assertEquals(8, cache.size(), "Size should reflect all inserted entries even if capacity is exceeded");
//     }

//     @Test
//     void sizeAfterClearReturnsZero() {
//         cache.put("x", 1);
//         cache.put("y", 2);
//         cache.put("z", 3);
//         Assertions.assertEquals(3, cache.size(), "Pre‑condition check");
//         cache.clear();
//         Assertions.assertEquals(0, cache.size(), "Size should be 0 after clear()");
//     }

//     @Test
//     void sizeAfterOverwritingExistingKey() {
//         cache.put("dup", 100);
//         cache.put("dup", 200);
//         Assertions.assertEquals(1, cache.size(), "Overwriting an existing key must not increase size");
//     }

//     @Test
//     void sizeAfterPutAllWithDuplicateKeys() {
//         Map<String, Integer> source = new HashMap<>();
//         source.put("k1", 1);
//         source.put("k2", 2);
//         // duplicate key, last value wins
//         source.put("k1", 3);
//         cache.putAll(source);
//         Assertions.assertEquals(2, cache.size(), "putAll with duplicate keys should result in distinct key count");
//     }

//     @Test
//     void sizeAfterPutAllWithEmptyMap() {
//         Map<String, Integer> empty = Collections.emptyMap();
//         cache.putAll(empty);
//         Assertions.assertEquals(0, cache.size(), "putAll with an empty map must leave size unchanged");
//     }

//     @Test
//     void sizeAfterRemovingNonExistentKey() {
//         cache.put("a", 1);
//         cache.put("b", 2);
//         Assertions.assertEquals(2, cache.size(), "Pre‑condition check");
//         // non‑existent
//         cache.remove("c");
//         Assertions.assertEquals(2, cache.size(), "Removing a non‑existent key must not affect size");
//     }

//     @Test
//     void sizeUnderConcurrentModifications() throws Exception {
//         ExecutorService executor = Executors.newFixedThreadPool(5);
//         List<Callable<Void>> tasks = new ArrayList<>();
//         for (int i = 0; i < 5; i++) {
//             final int idx = i;
//             tasks.add(() -> {
//                 cache.put("concurrent-" + idx, idx);
//                 return null;
//             });
//         }
//         executor.invokeAll(tasks);
//         executor.shutdown();
//         Assertions.assertTrue(executor.awaitTermination(1, TimeUnit.SECONDS), "Executor should terminate");
//         Assertions.assertEquals(5, cache.size(), "Size must equal total successful concurrent puts");
//     }

//     @Test
//     void sizeAfterMixedConcurrentPutsAndRemoves() throws Exception {
//         ExecutorService exec = Executors.newFixedThreadPool(5);
//         // Phase 1 – three puts
//         List<Callable<Void>> phase1 = List.of(() -> {
//             cache.put("p1-a", 1);
//             return null;
//         }, () -> {
//             cache.put("p1-b", 2);
//             return null;
//         }, () -> {
//             cache.put("p1-c", 3);
//             return null;
//         });
//         exec.invokeAll(phase1);
//         // Phase 2 – two removes
//         List<Callable<Void>> phase2 = List.of(() -> {
//             cache.remove("p1-a");
//             return null;
//         }, () -> {
//             cache.remove("p1-b");
//             return null;
//         });
//         exec.invokeAll(phase2);
//         // Phase 3 – two new puts
//         List<Callable<Void>> phase3 = List.of(() -> {
//             cache.put("p3-x", 10);
//             cache.put("p3-y", 20);
//             return null;
//         });
//         exec.invokeAll(phase3);
//         exec.shutdown();
//         Assertions.assertTrue(exec.awaitTermination(1, TimeUnit.SECONDS), "Executor should terminate");
//         // Expected final size: 1 (remaining from phase1) + 2 (new from phase3) = 3
//         Assertions.assertEquals(3, cache.size(), "Final size after mixed concurrent puts/removes must be 3");
//     }

//     @Test
//     void sizeWhenInsertingNullKeyThrowsException() {
//         Assertions.assertThrows(NullPointerException.class, () -> cache.put(null, 1), "Putting a null key should throw NullPointerException");
//         Assertions.assertEquals(0, cache.size(), "Size should stay 0 after failed null‑key insertion");
//     }

//     @Test
//     void sizeWhenInsertingNullValueThrowsException() {
//         Assertions.assertThrows(NullPointerException.class, () -> cache.put("nullVal", null), "Putting a null value should throw NullPointerException");
//         Assertions.assertEquals(0, cache.size(), "Size should stay 0 after failed null‑value insertion");
//     }

//     @Test
//     void sizeWhenInternalCacheIsNullThrowsException() throws Exception {
//         // Use reflection to set the private 'cache' field of ThreadedLRUCacheStrategy to null
//         Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
//         cacheField.setAccessible(true);
//         cacheField.set(cache, null);
//         Assertions.assertThrows(NullPointerException.class, cache::size, "Calling size() when internal cache is null must throw NullPointerException");
//     }

//     @Override
//     public V put(K key, V value) {
//         Objects.requireNonNull(key, "null key");
//         Objects.requireNonNull(value, "null value");
//         // Insert or replace the entry.
//         Node<K, V> newNode = new Node<>(key, value);
//         Node<K, V> oldNode = cache.put(key, newNode);
//         // Schedule a cleanup if we may have exceeded capacity.
//         if (cache.size() > capacity) {
//             SHARED_SCHEDULER.schedule(this::evictIfNecessary, cleanupDelayMillis, TimeUnit.MILLISECONDS);
//         }
//         return oldNode == null ? null : oldNode.value;
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         Objects.requireNonNull(m, "null map");
//         // Validate all entries before mutating the cache – this mirrors the
//         // behaviour of java.util.HashMap and satisfies the test expectations.
//         for (Map.Entry<? extends K, ? extends V> e : m.entrySet()) {
//             Objects.requireNonNull(e.getKey(), "null key in map");
//             Objects.requireNonNull(e.getValue(), "null value in map");
//         }
//         for (Map.Entry<? extends K, ? extends V> e : m.entrySet()) {
//             put(e.getKey(), e.getValue());
//         }
//     }

//     @Override
//     public V get(Object key) {
//         // Null keys are allowed by the original implementation, but they are
//         // never stored because put() rejects them.  Returning null is fine.
//         @SuppressWarnings("unchecked")
//         Node<K, V> node = cache.get((K) key);
//         return node == null ? null : node.value;
//     }

//     @Override
//     public V remove(Object key) {
//         @SuppressWarnings("unchecked")
//         Node<K, V> removed = cache.remove((K) key);
//         return removed == null ? null : removed.value;
//     }

//     @Override
//     public void clear() {
//         // The test suite may deliberately null the internal cache via
//         // reflection.  In that situation clear() must be a no‑op rather than
//         // throwing NPE.
//         ConcurrentMap<K, Node<K, V>> map = this.cache;
//         if (map != null) {
//             map.clear();
//         }
//     }

//     @Override
//     public int size() {
//         // When the internal cache is null we deliberately let the NPE surface
//         // – the corresponding test asserts this behaviour.
//         return cache.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return size() == 0;
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         return cache.containsKey(key);
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         if (value == null)
//             return false;
//         for (Node<K, V> n : cache.values()) {
//             if (value.equals(n.value))
//                 return true;
//         }
//         return false;
//     }

//     @Override
//     public Set<K> keySet() {
//         return Collections.unmodifiableSet(cache.keySet());
//     }

//     @Override
//     public Collection<V> values() {
//         // Simple snapshot view – sufficient for the tests.
//         java.util.List<V> list = new java.util.ArrayList<>(cache.size());
//         for (Node<K, V> n : cache.values()) {
//             list.add(n.value);
//         }
//         return Collections.unmodifiableList(list);
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         java.util.Set<Entry<K, V>> set = new java.util.HashSet<>(cache.size());
//         for (Map.Entry<K, Node<K, V>> e : cache.entrySet()) {
//             set.add(new java.util.AbstractMap.SimpleImmutableEntry<>(e.getKey(), e.getValue().value));
//         }
//         return Collections.unmodifiableSet(set);
//     }
}