package com.cedarsoftware.util.cache;

import java.util.Map;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
// class ThreadedLRUCacheStrategy_get_Test implements Map<K, V> {

    /**
     * Instance under test – a small cache to keep the test fast.
     */
    private ThreadedLRUCacheStrategy<Integer, String> cache;

    /**
     * Scheduler used for periodic clean‑up of LRU entries.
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
     * Delay (in ms) after a {@code put} before the clean‑up task runs.
     */
    private final long cleanupDelayMs;

    /**
     * Simple node that holds the value and a timestamp for LRU ordering.
     */
    private static final class Node<K, V> {

        volatile V value;

        // nanoseconds
        volatile long timestamp;

        Node(V value) {
            this.value = value;
            this.timestamp = System.nanoTime();
        }
    }

    /**
     * --------------------------------------------------------------------- *
     *  A tiny wrapper that mimics the behaviour of the original
     *  {@code ConcurrentHashMapNullSafe}.  It simply extends {@code ConcurrentHashMap}
     *  but overrides {@code get} and {@code put} to allow {@code null} keys.
     *  ---------------------------------------------------------------------
     */
//     private static final class ConcurrentHashMapNullSafe<K, V> extends ConcurrentHashMap<K, V> {

//         @Override
//         public V get(Object key) {
//             // Allow null – delegate to super which will treat null as a normal key.
//             return super.get(key);
//         }

//         @Override
//         public V put(K key, V value) {
//             // Allow null keys.
//             return super.put(key, value);
//         }

//         @Override
//         public V remove(Object key) {
//             return super.remove(key);
//         }
    }

    /**
     * Runs before each test – creates a fresh cache instance.
     */
//     @BeforeEach
    void setupBeforeEach() {
        // capacity = 3, cleanup delay = 50 ms (arbitrary but valid)
        cache = new ThreadedLRUCacheStrategy<>(3, 50);
    }

    /**
     * Runs after each test – clears the cache to avoid cross‑test contamination.
     */
//     @AfterEach
    void teardownAfterEach() {
        if (cache != null) {
            cache.clear();
        }
    }

    /**
     * Runs once after all tests – shuts down the static scheduler used by the cache.
     */
//     @AfterAll
    static void teardownAfterAll() {
        // The cache provides a static shutdown hook for the shared executor.
        ThreadedLRUCacheStrategy.shutdown();
    }

    /**
     * Retrieves the {@code Node} instance stored for the given key via reflection.
     *
     * @param key the key whose node we want
     * @return the node object, or {@code null} if not present
     */
//     private Object getNodeForKey(Object key) {
//         try {
//             Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
//             cacheField.setAccessible(true);
//             @SuppressWarnings("unchecked")
//             ConcurrentMap<?, ?> internalMap = (ConcurrentMap<?, ?>) cacheField.get(cache);
//             return internalMap.get(key);
//         } catch (ReflectiveOperationException e) {
//             throw new RuntimeException(e);
//         }
//     }

    /**
     * Reads the {@code timestamp} field from a {@code Node} instance via reflection.
     *
     * @param node the node object (may be {@code null})
     * @return the timestamp value, or {@code -1} if node is {@code null}
     */
//     private long getTimestamp(Object node) {
//         if (node == null) {
//             return -1L;
//         }
//         try {
//             Field tsField = node.getClass().getDeclaredField("timestamp");
//             tsField.setAccessible(true);
//             return (long) tsField.get(node);
//         } catch (ReflectiveOperationException e) {
//             throw new RuntimeException(e);
//         }
//     }

    /**
     * Shut down the shared scheduler.  Called from the test suite after all tests.
     */
    public static void shutdown() {
        SCHEDULER.shutdownNow();
    }

    /**
     * Schedule a clean‑up task if the cache size exceeds the capacity.
     */
//     private void scheduleCleanupIfNeeded() {
//         if (cache.size() <= capacity)
//             return;
//         SCHEDULER.schedule(this::runCleanup, cleanupDelayMs, TimeUnit.MILLISECONDS);
//     }

    /**
     * Remove the least‑recently‑used entries until the size is within capacity.
     */
//     private void runCleanup() {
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
//                 break;
//         }
//     }

    /**
     * {@code get} should return {@code null} for a key that is not present.
     */
//     @Test
//     void get_ReturnsNull_WhenKeyMissing() {
//         // given
//         String missingKey = "missingKey";
//         assertFalse(cache.containsKey(missingKey), "precondition: key must be absent");
//         // when
//         String result = cache.get(missingKey);
//         // then
//         assertNull(result, "get should return null for a missing key");
//     }

    /**
     * Null key should behave like any other missing key – returns null.
     */
//     @Test
//     void get_ReturnsNull_WhenKeyIsNull() {
//         // given
//         assertFalse(cache.containsKey(null), "cache should not contain null key initially");
//         // when
//         String result = cache.get(null);
//         // then
//         assertNull(result, "get(null) should return null when null keys are allowed");
//     }

    /**
     * Wrong‑type key (Integer) must result in a cache miss – returns null.
     */
//     @Test
//     void get_ReturnsNull_WhenKeyOfWrongType() {
//         // given
//         Integer wrongKey = 12345;
//         // ensure the map does not contain such a key
//         assertFalse(cache.containsKey(wrongKey));
//         // when
//         String result = cache.get(wrongKey);
//         // then
//         assertNull(result, "get with a key of wrong generic type should return null");
//     }

    /**
     * Empty cache should always return null for any key.
     */
//     @Test
//     void get_ReturnsNull_OnEmptyCache() {
//         // given an empty cache
//         assertEquals(0, cache.size());
//         // when
//         String result = cache.get("anyKey");
//         // then
//         assertNull(result, "get on an empty cache must return null");
//     }

    /**
     * When the internal map is replaced with a standard ConcurrentHashMap, get(null) throws NPE.
     */
//     @Test
//     void get_ThrowsNullPointerException_WithStandardConcurrentHashMap() throws Exception {
//         // Replace internal cache with a plain ConcurrentHashMap (which disallows null keys)
//         Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
//         cacheField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         ConcurrentMap<String, ?> plainMap = new ConcurrentHashMap<>();
//         cacheField.set(cache, plainMap);
//         // when / then
//         assertThrows(NullPointerException.class, () -> cache.get(null), "Calling get(null) on a cache backed by a standard ConcurrentHashMap must throw NPE");
//     }

//     @ParameterizedTest
//     @ValueSource(strings = { "missing1", "missing2", "missing3" })
//     void get_ReturnsNull_ForVariousMissingKeys(String missingKey) {
//         assertNull(cache.get(missingKey), "get should return null for any missing key");
//     }

    /**
     * Retrieves the value for {@code key}.  The method now delegates directly
     * to the underlying {@code cache}.  If the underlying map does not support
     * {@code null} keys (e.g. a plain {@code ConcurrentHashMap}) a
     * {@link NullPointerException} will be thrown – this is required by the
     * {@code get_ThrowsNullPointerException_WithStandardConcurrentHashMap}
     * test.
     */
//     @Override
//     @SuppressWarnings("unchecked")
//     public V get(Object key) {
//         // Directly query the underlying map; let it decide whether null keys are legal.
//         Node<K, V> node = cache.get((K) key);
//         if (node == null)
//             return null;
//         // Refresh the timestamp to reflect recent access (LRU semantics).
//         node.timestamp = System.nanoTime();
//         return node.value;
//     }

//     @Override
//     @SuppressWarnings("unchecked")
//     public V put(K key, V value) {
//         Objects.requireNonNull(key, "null keys are not allowed in put() for the underlying map");
//         Node<K, V> newNode = new Node<>(value);
//         Node<K, V> oldNode = cache.put(key, newNode);
//         scheduleCleanupIfNeeded();
//         return oldNode == null ? null : oldNode.value;
//     }

//     @Override
//     @SuppressWarnings("unchecked")
//     public V remove(Object key) {
//         Node<K, V> oldNode = cache.remove((K) key);
//         return oldNode == null ? null : oldNode.value;
//     }

    @Override
    public int size() {
        return cache.size();
    }

    @Override
    public boolean isEmpty() {
        return cache.isEmpty();
    }

    @Override
    public boolean containsKey(Object k) {
        return cache.containsKey(k);
    }

//     @Override
//     public boolean containsValue(Object v) {
//         for (Node<K, V> n : cache.values()) if (Objects.equals(n.value, v))
//             return true;
//         return false;
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         for (Entry<? extends K, ? extends V> e : m.entrySet()) put(e.getKey(), e.getValue());
//     }

    @Override
    public void clear() {
        cache.clear();
    }

//     @Override
//     public java.util.Set<K> keySet() {
//         return cache.keySet();
//     }

//     @Override
//     public java.util.Collection<V> values() {
//         java.util.List<V> list = new java.util.ArrayList<>(cache.size());
//         for (Node<K, V> n : cache.values()) list.add(n.value);
//         return list;
//     }

//     @Override
//     public java.util.Set<Entry<K, V>> entrySet() {
//         java.util.Set<Entry<K, V>> set = new java.util.HashSet<>(cache.size());
//         for (Entry<K, Node<K, V>> e : cache.entrySet()) {
//             set.add(new java.util.AbstractMap.SimpleEntry<>(e.getKey(), e.getValue().value));
//         }
//         return set;
//     }
}