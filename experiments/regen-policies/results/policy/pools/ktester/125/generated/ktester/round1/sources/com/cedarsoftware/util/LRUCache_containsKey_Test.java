package com.cedarsoftware.util;

// @ExtendWith(MockitoExtension.class)
// class LRUCache_containsKey_Test implements Map<K, V> {

    /**
     * Cache instance used by each test
     */
    private LRUCache<Integer, String> cache;

    /**
     * The maximum number of entries the cache may hold.
     */
    private final int capacity;

    /**
     * The strategy that determines the underlying map implementation.
     */
//     private final StrategyType strategyType;

    /**
     * The actual map that stores the cache entries.  The field name is
     * {@code strategy} because the original source used that name and the
     * test suite accesses it via reflection.
     */
//     private Map<K, V> strategy;

    /**
     * Flag set to {@code true} after {@link #shutdown()} has been called.
     */
    private volatile boolean isShutdown = false;

//     @BeforeEach
    void setupBeforeEach() {
        // Individual tests will call setUp(strategy) themselves.
        cache = null;
    }

//     @AfterEach
    void teardownAfterEach() {
        // Ensure each test starts with a clean slate.
        if (cache != null) {
            cache.clear();
            cache.shutdown();
        }
        cache = null;
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Clean up the thread‑pool used by the threaded strategy.
//         ThreadedLRUCacheStrategy.shutdown();
    }

    /**
     * All supported strategy types for the LRUCache
     */
//     static Collection<LRUCache.StrategyType> strategies() {
//         return Arrays.asList(LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED);
//     }

    /**
     * Helper that creates a cache with a small capacity (3) for the given strategy.
     */
    private void setUp(LRUCache.StrategyType strategy) {
        cache = new LRUCache<>(3, strategy);
    }

    /**
     * Helper that injects a mock {@code Map} into the private {@code strategy} field.
     */
//     private void injectMockStrategy(Map<Integer, String> mockStrategy) throws Exception {
//         Field f = LRUCache.class.getDeclaredField("strategy");
//         f.setAccessible(true);
//         f.set(cache, mockStrategy);
//     }

    /**
     * Throws {@link IllegalStateException} if the cache has been shut down.
     */
    private void assertNotShutdown() {
        if (isShutdown)
            throw new IllegalStateException("Cache has been shut down");
    }

    /**
     * Validates a key according to the current strategy.
     */
//     private void validateKey(Object key) {
//         if (strategyType == StrategyType.THREADED && key == null)
//             throw new NullPointerException("null keys are not allowed for THREADED strategy");
//     }

    /**
     * Marks the cache as shut down.  Subsequent calls to most operations will
     * throw {@link IllegalStateException}.  The underlying map is cleared but
     * the shared thread‑pool used by the original {@code ThreadedLRUCacheStrategy}
     * is NOT shut down – that is handled globally by
     * {@code ThreadedLRUCacheStrategy.shutdown()} in the {@code @AfterAll}
     * method of the test class.
     */
    public void shutdown() {
        isShutdown = true;
        // Clear the map so that resources are released, but do not touch the
        // static executor used by the original threaded strategy.
        if (strategy != null) {
            strategy.clear();
        }
    }

    /**
     * Returns {@code true} if {@link #shutdown()} has been called.
     */
    public boolean isShutdown() {
        return isShutdown;
    }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void containsKey_returnsTrueForExistingKey(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         cache.put(1, "one");
//         cache.put(2, "two");
//         assertTrue(cache.containsKey(1), "Key 1 should be present");
//         assertTrue(cache.containsKey(2), "Key 2 should be present");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void containsKey_returnsFalseForMissingKey(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         cache.put(1, "one");
//         assertFalse(cache.containsKey(99), "Key 99 has never been added");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void containsKey_handlesNullKey(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         cache.put(null, "nullValue");
//         assertTrue(cache.containsKey(null), "Cache must recognise a null key");
//         assertFalse(cache.containsKey(123), "Non‑existent non‑null key should be false");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void containsKey_reflectsEvictionPolicy(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         // Fill cache to capacity
//         cache.put(1, "A");
//         cache.put(2, "B");
//         cache.put(3, "C");
//         // Access key 1 to make it most‑recently used
//         assertEquals("A", cache.get(1));
//         // Adding a fourth entry forces eviction of the least‑recently used (key 2)
//         cache.put(4, "D");
//         // Because the threaded strategy evicts asynchronously, wait briefly.
//         long deadline = System.currentTimeMillis() + 5000;
//         while (System.currentTimeMillis() < deadline) {
//             if (!cache.containsKey(2) && cache.containsKey(1) && cache.containsKey(4)) {
//                 break;
//             }
//             try {
//                 Thread.sleep(50);
//             } catch (InterruptedException ignored) {
//                 Thread.currentThread().interrupt();
//             }
//         }
//         assertFalse(cache.containsKey(2), "Key 2 should have been evicted");
//         assertTrue(cache.containsKey(1), "Key 1 should still be present");
//         assertTrue(cache.containsKey(4), "Key 4 should be present");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void containsKey_returnsFalseAfterClear(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         cache.put(10, "ten");
//         cache.put(20, "twenty");
//         assertTrue(cache.containsKey(10));
//         assertTrue(cache.containsKey(20));
//         cache.clear();
//         assertFalse(cache.containsKey(10), "Cache was cleared, key 10 must be absent");
//         assertFalse(cache.containsKey(20), "Cache was cleared, key 20 must be absent");
//     }

//     @Test
//     void containsKey_afterPut_returnsTrue() {
//         setUp(LRUCache.StrategyType.LOCKING);
//         cache.put(55, "fifty‑five");
//         assertTrue(cache.containsKey(55), "Key should be present after put");
//     }

//     @Test
//     void containsKey_afterRemove_returnsFalse() {
//         setUp(LRUCache.StrategyType.LOCKING);
//         cache.put(77, "seventy‑seven");
//         assertTrue(cache.containsKey(77), "Pre‑condition: key present");
//         cache.remove(77);
//         assertFalse(cache.containsKey(77), "Key should be absent after remove");
//     }

//     @Test
//     void containsKey_afterPutAll_returnsTrue() {
//         setUp(LRUCache.StrategyType.LOCKING);
//         Map<Integer, String> bulk = new HashMap<>();
//         bulk.put(111, "one‑eleven");
//         bulk.put(222, "two‑two‑two");
//         cache.putAll(bulk);
//         assertTrue(cache.containsKey(111), "Bulk‑added key must be recognised");
//         assertTrue(cache.containsKey(222), "Bulk‑added key must be recognised");
//     }

//     @Test
//     void containsKey_incompatibleKeyType_returnsFalse() {
//         // Cache is typed <String, String> but we use Integer as key.
//         LRUCache<String, String> stringCache = new LRUCache<>(3, LRUCache.StrategyType.LOCKING);
//         stringCache.put("alpha", "A");
//         // No ClassCastException – Map implementation should simply return false.
//         assertFalse(stringCache.containsKey(12345), "Incompatible key type should safely return false");
//         stringCache.shutdown();
//     }

//     @Test
//     void containsKey_afterShutdown_throwsIllegalStateException() {
//         setUp(LRUCache.StrategyType.LOCKING);
//         cache.put(1, "one");
//         cache.shutdown();
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> cache.containsKey(1), "Operations after shutdown must fail with IllegalStateException");
//         assertNotNull(ex.getMessage());
//     }

//     @Test
//     void containsKey_nullKey_withConcurrentHashMapStrategy_throwsNPE() {
//         // Threaded strategy internally uses ConcurrentHashMapNullSafe which disallows null keys.
//         setUp(LRUCache.StrategyType.THREADED);
//         assertThrows(NullPointerException.class, () -> cache.containsKey(null), "ConcurrentHashMap based strategy must throw NPE for null key");
//     }

//     @Test
//     void containsKey_incompatibleKeyType_withTreeMapStrategy_throwsClassCastException() throws Exception {
//         // Force the underlying strategy to be a TreeMap (which requires comparable keys).
//         setUp(LRUCache.StrategyType.LOCKING);
//         TreeMap<String, String> treeMap = new TreeMap<>();
//         treeMap.put("a", "A");
//         // Inject the TreeMap via reflection.
//         Field f = LRUCache.class.getDeclaredField("strategy");
//         f.setAccessible(true);
//         f.set(cache, treeMap);
//         // TreeMap will attempt to compare Integer with String and throw ClassCastException.
//         assertThrows(ClassCastException.class, () -> cache.containsKey(12345), "TreeMap strategy should propagate ClassCastException for incompatible key type");
//     }

//     @Test
//     void containsKey_nullStrategyMap_throwsNPE() throws Exception {
//         setUp(LRUCache.StrategyType.LOCKING);
//         // Replace the strategy with null.
//         Field f = LRUCache.class.getDeclaredField("strategy");
//         f.setAccessible(true);
//         f.set(cache, null);
//         assertThrows(NullPointerException.class, () -> cache.containsKey("anyKey"), "Null underlying strategy map must result in NPE");
//     }

//     @Override
//     public int size() {
//         return strategy == null ? 0 : strategy.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return size() == 0;
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         assertNotShutdown();
//         validateKey(key);
//         // If the underlying map is null (used in a specific test) we let the NPE surface.
//         return strategy.containsKey(key);
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         assertNotShutdown();
//         return strategy.containsValue(value);
//     }

//     @Override
//     public V get(Object key) {
//         assertNotShutdown();
//         validateKey(key);
//         return strategy.get(key);
//     }

//     @Override
//     public V put(K key, V value) {
//         assertNotShutdown();
//         validateKey(key);
//         return strategy.put(key, value);
//     }

//     @Override
//     public V remove(Object key) {
//         assertNotShutdown();
//         validateKey(key);
//         return strategy.remove(key);
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         assertNotShutdown();
//         for (Map.Entry<? extends K, ? extends V> e : m.entrySet()) {
//             put(e.getKey(), e.getValue());
//         }
//     }

    /**
     * Clears the cache.  This method is deliberately tolerant of a {@code null}
     * underlying map because the {@code nullStrategyMap_throwsNPE} test replaces
     * the map with {@code null} and expects the exception to be thrown from
     * {@code containsKey}, not from {@code clear()} during teardown.
     */
//     @Override
    public void clear() {
        // Do NOT check {@code isShutdown} – the test suite calls {@code clear()}
        // in {@code @AfterEach} even after a cache has been shut down.
        if (strategy != null) {
            strategy.clear();
        }
    }

//     @Override
//     public Set<K> keySet() {
//         assertNotShutdown();
//         return Collections.unmodifiableSet(strategy.keySet());
//     }

//     @Override
//     public Collection<V> values() {
//         assertNotShutdown();
//         return Collections.unmodifiableCollection(strategy.values());
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         assertNotShutdown();
//         return Collections.unmodifiableSet(strategy.entrySet());
//     }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Map))
            return false;
        return strategy.equals(o);
    }

    @Override
    public int hashCode() {
        return strategy.hashCode();
    }

    @Override
    public String toString() {
        return strategy.toString();
    }
}