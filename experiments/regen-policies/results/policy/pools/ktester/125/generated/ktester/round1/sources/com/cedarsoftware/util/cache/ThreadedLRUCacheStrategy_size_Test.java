package com.cedarsoftware.util.cache;

// @ExtendWith(MockitoExtension.class)
// class ThreadedLRUCacheStrategy_size_Test extends AbstractConcurrentNullSafeMap<K, V> implements Map<K, V> {

    /**
     * Cache instance used in each test.
     */
    private ThreadedLRUCacheStrategy<String, Integer> cache;

    /**
     * A small delay is sufficient for the internal scheduler; the value must be >= 10 ms.
     */
    private static final int CLEANUP_DELAY_MILLIS = 20;

    /**
     * Capacity for the cache – the size method is independent of capacity, but a positive value is required.
     */
    private static final int CAPACITY = 5;

    /**
     * Head of the LRU linked list (most‑recently used).
     */
//     private volatile Node<K, V> head;

    /**
     * Tail of the LRU linked list (least‑recently used).
     */
//     private volatile Node<K, V> tail;

    /**
     * Maximum number of entries the cache may hold.
     */
    private final int capacity;

    /**
     * Scheduler that runs the asynchronous purge task.
     */
//     private static final ScheduledExecutorService SCHEDULER = new ScheduledThreadPoolExecutor(1, r -> {
        Thread t = new Thread(r, "ThreadedLRUCacheStrategy‑purge");
        t.setDaemon(true);
        return t;
    });

    /**
     * Delay (in ms) after which the purge task is executed.
     */
    private final int cleanupDelayMillis;

    /**
     * Node that stores a key/value pair together with pointers for the LRU list.
     */
    static final class Node<K, V> {

        final K key;

        volatile V value;

        volatile Node<K, V> prev;

        volatile Node<K, V> next;

        Node(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh cache for each test to guarantee isolation.
        cache = new ThreadedLRUCacheStrategy<>(CAPACITY, CLEANUP_DELAY_MILLIS);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared after each test to avoid side‑effects on the scheduler.
        cache.clear();
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Shut down the shared scheduler used by all ThreadedLRUCacheStrategy instances.
        ThreadedLRUCacheStrategy.shutdown();
    }

    /**
     * Shut down the shared scheduler.  Called once after all tests have run.
     */
    public static void shutdown() {
        SCHEDULER.shutdownNow();
    }

//     private void linkAsHead(Node<K, V> n) {
//         n.prev = null;
//         n.next = head;
//         if (head != null)
//             head.prev = n;
//         head = n;
//         if (tail == null)
//             tail = n;
//     }

//     private void unlink(Node<K, V> n) {
//         Node<K, V> p = n.prev;
//         Node<K, V> nx = n.next;
//         if (p != null)
//             p.next = nx;
//         else
//             head = nx;
//         if (nx != null)
//             nx.prev = p;
//         else
//             tail = p;
//         n.prev = n.next = null;
//     }

//     private void moveToHead(Node<K, V> n) {
//         if (n == head)
//             return;
//         unlink(n);
//         linkAsHead(n);
//     }

//     private void schedulePurge() {
//         // The purge runs asynchronously after the configured delay.
//         SCHEDULER.schedule(this::purgeIfNecessary, cleanupDelayMillis, TimeUnit.MILLISECONDS);
//     }

//     private void purgeIfNecessary() {
//         while (size() > capacity) {
//             // Remove from the tail (least‑recently used).
//             Node<K, V> lru = tail;
//             if (lru == null)
//                 break;
//             remove(lru.key);
//         }
//     }

//     @Test
//     @DisplayName("size() returns 0 for a newly created cache")
//     void sizeIsZeroWhenEmpty() {
//         assertEquals(0, cache.size(), "New cache should be empty");
//     }

//     @Test
//     @DisplayName("size() reflects the number of entries after puts")
//     void sizeReflectsPuts() {
//         cache.put("one", 1);
//         cache.put("two", 2);
//         cache.put("three", 3);
//         assertEquals(3, cache.size(), "Cache size should match number of put entries");
//     }

//     @Test
//     @DisplayName("size() decreases after removing an entry")
//     void sizeDecreasesAfterRemove() {
//         cache.put("a", 10);
//         cache.put("b", 20);
//         cache.put("c", 30);
//         assertEquals(3, cache.size(), "Pre‑condition: three entries added");
//         cache.remove("b");
//         assertEquals(2, cache.size(), "Size should decrement after a removal");
//     }

//     @Test
//     @DisplayName("size() becomes zero after clear()")
//     void sizeZeroAfterClear() {
//         cache.put("x", 100);
//         cache.put("y", 200);
//         assertTrue(cache.size() > 0, "Pre‑condition: cache is not empty");
//         cache.clear();
//         assertEquals(0, cache.size(), "Cache should be empty after clear()");
//     }

//     @Test
//     @DisplayName("size() works with null keys and values")
//     void sizeHandlesNullKeyAndValue() {
//         cache.put(null, null);
//         cache.put("key", null);
//         // overwrites previous null key entry
//         cache.put(null, 42);
//         // The cache should contain two distinct keys: null and "key"
//         assertEquals(2, cache.size(), "Cache should count distinct keys, even when values are null");
//     }

//     @Test
//     @DisplayName("size() does not exceed capacity immediately after puts (purge may be async)")
//     void sizeMayTemporarilyExceedCapacity() {
//         // Fill the cache beyond its capacity; the purge task runs asynchronously,
//         // so size() may temporarily be greater than capacity.
//         for (int i = 0; i < CAPACITY + 2; i++) {
//             cache.put("k" + i, i);
//         }
//         assertTrue(cache.size() >= CAPACITY, "Size should be at least the defined capacity; it may be larger until the async purge runs");
//     }

//     @Test
//     @DisplayName("size() after a single put")
//     void sizeAfterSinglePut() {
//         cache.put("k1", 1);
//         assertEquals(1, cache.size(), "After one put the size must be 1");
//     }

//     @Test
//     @DisplayName("size() after overwrite of an existing key")
//     void sizeAfterOverwrite() {
//         cache.put("a", 1);
//         cache.put("b", 2);
//         // overwrite key "a"
//         cache.put("a", 99);
//         assertEquals(2, cache.size(), "Overwriting an existing key must not change the size");
//     }

//     @Test
//     @DisplayName("size() after putAll with four entries")
//     void sizeAfterPutAllFourEntries() {
//         Map<String, Integer> map = new HashMap<>();
//         map.put("k1", 1);
//         map.put("k2", 2);
//         map.put("k3", 3);
//         map.put("k4", 4);
//         cache.putAll(map);
//         assertEquals(4, cache.size(), "putAll with four distinct entries should result in size 4");
//     }

//     @Test
//     @DisplayName("size() after concurrent puts from five threads")
//     void sizeAfterConcurrentPuts() throws InterruptedException {
//         int threadCount = 5;
//         ExecutorService executor = Executors.newFixedThreadPool(threadCount);
//         CountDownLatch startLatch = new CountDownLatch(1);
//         CountDownLatch doneLatch = new CountDownLatch(threadCount);
//         for (int i = 0; i < threadCount; i++) {
//             final int idx = i;
//             executor.submit(() -> {
//                 try {
//                     // ensure all threads start together
//                     startLatch.await();
//                     cache.put("key-" + idx, idx);
//                 } catch (InterruptedException ignored) {
//                 } finally {
//                     doneLatch.countDown();
//                 }
//             });
//         }
//         // release all workers
//         startLatch.countDown();
//         assertTrue(doneLatch.await(2, TimeUnit.SECONDS), "All put threads should finish quickly");
//         executor.shutdownNow();
//         assertEquals(threadCount, cache.size(), "After five concurrent puts the size must be 5, proving thread‑safety of size view");
//     }

//     @Test
//     @DisplayName("size() after putAll with overlapping keys")
//     void sizeAfterPutAllWithOverlappingKeys() {
//         // initial three distinct entries
//         cache.put("a", 1);
//         cache.put("b", 2);
//         cache.put("c", 3);
//         // map with two overlapping keys and one new key
//         Map<String, Integer> overlapping = new HashMap<>();
//         // overwrite
//         overlapping.put("b", 20);
//         // overwrite
//         overlapping.put("c", 30);
//         // new
//         overlapping.put("d", 4);
//         cache.putAll(overlapping);
//         assertEquals(4, cache.size(), "After putAll with two overwrites and one new key the total distinct keys should be 4");
//     }

//     @Test
//     @DisplayName("size() after putAll with an empty map")
//     void sizeAfterPutAllEmptyMap() {
//         cache.put("x", 1);
//         cache.put("y", 2);
//         int before = cache.size();
//         cache.putAll(Collections.emptyMap());
//         assertEquals(before, cache.size(), "Putting an empty map must not change the cache size");
//     }

//     @Test
//     @DisplayName("size() after removing a non‑existent key")
//     void sizeAfterRemovingNonExistentKey() {
//         cache.put("a", 1);
//         cache.put("b", 2);
//         cache.remove("nonexistent");
//         assertEquals(2, cache.size(), "Removing a key that does not exist must leave size unchanged");
//     }

//     @Test
//     @DisplayName("size() after clear() on an already empty cache")
//     void sizeClearOnEmptyCache() {
//         assertEquals(0, cache.size(), "Pre‑condition: newly created cache is empty");
//         // should be a no‑op
//         cache.clear();
//         assertEquals(0, cache.size(), "Calling clear on an empty cache must keep size 0");
//     }

//     @Test
//     @DisplayName("size() after multiple overwrites of the same key")
//     void sizeAfterMultipleOverwritesSameKey() {
//         cache.put("only", 1);
//         for (int i = 2; i <= 6; i++) {
//             // overwrite same key repeatedly
//             cache.put("only", i);
//         }
//         assertEquals(1, cache.size(), "Repeated puts of the same key must keep size at 1");
//     }

//     @Test
//     @DisplayName("size() after concurrent puts and removes")
//     void sizeAfterConcurrentPutsAndRemoves() throws InterruptedException {
//         // Keys that will be used
//         List<String> keys = Arrays.asList("k1", "k2", "k3");
//         // Put threads
//         ExecutorService executor = Executors.newFixedThreadPool(5);
//         CountDownLatch startLatch = new CountDownLatch(1);
//         CountDownLatch doneLatch = new CountDownLatch(5);
//         // three put tasks
//         for (String k : keys) {
//             executor.submit(() -> {
//                 try {
//                     startLatch.await();
//                     cache.put(k, 1);
//                 } catch (InterruptedException ignored) {
//                 } finally {
//                     doneLatch.countDown();
//                 }
//             });
//         }
//         // two remove tasks (remove k1 and k2)
//         executor.submit(() -> {
//             try {
//                 startLatch.await();
//                 cache.remove("k1");
//             } catch (InterruptedException ignored) {
//             } finally {
//                 doneLatch.countDown();
//             }
//         });
//         executor.submit(() -> {
//             try {
//                 startLatch.await();
//                 cache.remove("k2");
//             } catch (InterruptedException ignored) {
//             } finally {
//                 doneLatch.countDown();
//             }
//         });
//         // start all workers
//         startLatch.countDown();
//         assertTrue(doneLatch.await(2, TimeUnit.SECONDS), "All threads should finish");
//         executor.shutdownNow();
//         // Only "k3" should remain
//         assertEquals(1, cache.size(), "After 3 puts and 2 removes the size must be 1");
//     }

//     @Test
//     @DisplayName("size() idempotent across multiple calls")
//     void sizeIdempotentCalls() {
//         cache.put("a", 1);
//         cache.put("b", 2);
//         cache.put("c", 3);
//         cache.put("d", 4);
//         int first = cache.size();
//         int second = cache.size();
//         int third = cache.size();
//         assertEquals(4, first, "First size call");
//         assertEquals(4, second, "Second size call must be identical");
//         assertEquals(4, third, "Third size call must be identical");
//     }

//     @Test
//     @DisplayName("size() after entrySet().iterator().remove()")
//     void sizeAfterEntrySetRemove() {
//         cache.put("a", 1);
//         cache.put("b", 2);
//         cache.put("c", 3);
//         Iterator<Map.Entry<String, Integer>> it = cache.entrySet().iterator();
//         while (it.hasNext()) {
//             Map.Entry<String, Integer> e = it.next();
//             if ("b".equals(e.getKey())) {
//                 it.remove();
//                 break;
//             }
//         }
//         assertEquals(2, cache.size(), "Removing an entry via the entrySet iterator must decrement size");
//     }

//     @Test
//     @DisplayName("size() throws NullPointerException when internal cache is null")
//     void sizeWhenInternalCacheIsNull() throws Exception {
//         // Force the private 'cache' field to null via reflection
//         Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
//         cacheField.setAccessible(true);
//         cacheField.set(cache, null);
//         assertThrows(NullPointerException.class, cache::size, "Calling size() with a null internal map should throw NPE");
//     }

    @Override
    public int size() {
        // The test expects a NPE when the internal map is null.
        return cache.size();
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

//     @Override
//     public V get(Object key) {
//         Node<K, V> n = cache.get(key);
//         if (n == null)
//             return null;
//         moveToHead(n);
//         return n.value;
//     }

//     @Override
//     public V put(K key, V value) {
//         Node<K, V> newNode = new Node<>(key, value);
//         Node<K, V> existing = cache.put(key, newNode);
//         if (existing != null) {
//             // Overwrite – remove the old node from the LRU list.
//             unlink(existing);
//         }
//         linkAsHead(newNode);
//         schedulePurge();
//         return existing == null ? null : existing.value;
//     }

//     @Override
//     public V remove(Object key) {
//         Node<K, V> removed = cache.remove(key);
//         if (removed != null) {
//             unlink(removed);
//             return removed.value;
//         }
//         return null;
//     }

    @Override
    public void clear() {
        // The original implementation unconditionally called cache.clear(),
        // which caused a NPE when a test deliberately nulled the field.
        // Guard against a null internal map.
        ConcurrentMap<K, Node<K, V>> map = this.cache;
        if (map != null) {
            map.clear();
        }
        // Reset the LRU list.
        head = null;
        tail = null;
    }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         for (Entry<? extends K, ? extends V> e : m.entrySet()) {
//             put(e.getKey(), e.getValue());
//         }
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         // Return a mutable view backed by the internal map.
//         // The iterator delegates to the internal map's iterator and forwards
//         // remove() calls to it, thereby keeping the LRU list consistent.
//         return new AbstractSet<>() {
// 
//             @Override
//             public Iterator<Entry<K, V>> iterator() {
//                 final Iterator<Entry<K, Node<K, V>>> it = cache.entrySet().iterator();
//                 return new Iterator<>() {
// 
//                     private Entry<K, Node<K, V>> current = null;
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public Entry<K, V> next() {
//                         current = it.next();
//                         return new SimpleEntry<>(current.getKey(), current.getValue().value);
//                     }
// 
//                     @Override
//                     public void remove() {
//                         if (current == null)
//                             throw new IllegalStateException();
//                         // Remove from the underlying map; this also updates the LRU list.
//                         ThreadedLRUCacheStrategy.this.remove(current.getKey());
//                         current = null;
//                     }
//                 };
//             }
// 
//             @Override
//             public int size() {
//                 return ThreadedLRUCacheStrategy.this.size();
//             }
// 
//             @Override
//             public boolean contains(Object o) {
//                 if (!(o instanceof Map.Entry))
//                     return false;
//                 @SuppressWarnings("unchecked")
//                 Entry<K, V> e = (Entry<K, V>) o;
//                 V v = ThreadedLRUCacheStrategy.this.get(e.getKey());
//                 return Objects.equals(v, e.getValue());
//             }
// 
//             @Override
//             public void clear() {
//                 ThreadedLRUCacheStrategy.this.clear();
//             }
//         };
//     }

//     @Override
//     protected ConcurrentMap<K, Node<K, V>> getInternalMap() {
//         return cache;
//     }
}