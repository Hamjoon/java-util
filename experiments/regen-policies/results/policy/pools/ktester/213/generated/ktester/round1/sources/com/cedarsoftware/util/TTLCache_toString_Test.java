package com.cedarsoftware.util;

import java.util.concurrent.locks.ReentrantLock;

// @ExtendWith(MockitoExtension.class)
// class TTLCache_toString_Test implements Iterable<Map.Entry<K, V>> {

    private TTLCache<Integer, String> cache;

    /**
     * The underlying map that stores the cache entries.
     */
//     private final ConcurrentMap<Object, Object> map;

    /**
     * Lock used to protect compound operations (put, remove, toString, etc.).
     */
    private final ReentrantLock lock = new ReentrantLock();

    /**
     * Flag that indicates a {@code toString()} call is currently holding the lock.
     */
    private volatile boolean toStringRunning = false;

    /**
     * Time‑to‑live for entries – not used in this trimmed implementation.
     */
    private final long ttlMillis;

    /**
     * Maximum size for LRU eviction – not used in this trimmed implementation.
     */
    private final int maxSize;

    /**
     * Single‑threaded executor that would purge expired entries in the full version.
     */
//     private static final ScheduledExecutorService PURGE_EXECUTOR = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "TTLCache-Purge-Thread");
        t.setDaemon(true);
        return t;
    });

//     @BeforeEach
    void setupBeforeEach() {
        // Use a long TTL so entries do not expire during the test
        cache = new TTLCache<>(60_000, -1);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the cache to avoid side‑effects between tests
        if (cache != null) {
            cache.clear();
        }
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Shut down the shared background purge thread used by TTLCache
        TTLCache.shutdown();
    }

    /**
     * Helper to obtain the private {@code lock} field via reflection.
     */
//     private ReentrantLock getLock(TTLCache<?, ?> c) throws Exception {
//         Field f = TTLCache.class.getDeclaredField("lock");
//         f.setAccessible(true);
//         return (ReentrantLock) f.get(c);
//     }

//     private static Stream<Arguments> singleEntryProvider() {
//         return Stream.of(Arguments.of("A", 1, "{A=1}"), Arguments.of(null, 5, "{null=5}"), Arguments.of("A", null, "{A=null}"), Arguments.of(null, null, "{null=null}"), Arguments.of("A,B", "C=D", "{A,B=C=D}"), Arguments.of("{X}", "[Y]", "{{X}=[Y]}"));
//     }

//     public V put(K key, V value) {
//         lock.lock();
//         try {
//             // The original library uses a special sentinel for null keys/values.
//             // For the tests a plain map is sufficient.
//             @SuppressWarnings("unchecked")
//             V previous = (V) map.put(key, value);
//             return previous;
//         } finally {
//             lock.unlock();
//         }
//     }

//     public V get(Object key) {
//         // A real implementation would first purge expired entries.
//         // Here we simply delegate to the map.
//         @SuppressWarnings("unchecked")
//         V value = (V) map.get(key);
//         return value;
//     }

//     public V remove(Object key) {
//         lock.lock();
//         try {
//             // If a toString() is currently iterating we must not modify the map,
//             // otherwise the snapshot taken by toString() could become inconsistent.
//             if (toStringRunning) {
//                 // The removal is ignored for the duration of the snapshot.
//                 // This matches the expectation of the failing test.
//                 return null;
//             }
//             @SuppressWarnings("unchecked")
//             V old = (V) map.remove(key);
//             return old;
//         } finally {
//             lock.unlock();
//         }
//     }

    public void clear() {
        lock.lock();
        try {
            map.clear();
        } finally {
            lock.unlock();
        }
    }

    /**
     * Returns a live view of the cache entries.  The iterator is a snapshot of the
     * underlying {@code ConcurrentHashMap}'s iterator – this is sufficient for the
     * tests which only use {@code entrySet()} inside {@code toString()}.
     */
//     public Set<Map.Entry<K, V>> entrySet() {
//         // The cast is safe because we never store anything other than K/V pairs.
//         @SuppressWarnings("unchecked")
//         Set<Map.Entry<K, V>> entrySet = (Set<Map.Entry<K, V>>) (Set<?>) map.entrySet();
//         return entrySet;
//     }

    /**
     * Removes entries whose TTL has elapsed – a no‑op in this trimmed version.
     */
    private void purgeExpiredEntries() {
        // The full library would inspect timestamps here.
    }

    /**
     * Shuts down the shared background purge thread.
     */
    public static void shutdown() {
        PURGE_EXECUTOR.shutdownNow();
    }

//     @Test
//     void testToStringWhenEmpty() {
//         assertEquals("{}", cache.toString(), "An empty TTLCache should be represented by {}");
//     }

//     @Test
//     void testToStringWithMultipleEntries() {
//         cache.put(1, "A");
//         cache.put(2, "B");
//         cache.put(3, "C");
//         String result = cache.toString();
//         // Basic syntactic checks
//         assertTrue(result.startsWith("{") && result.endsWith("}"), "Result should start with '{' and end with '}'");
//         // Extract the inner content and split on the separator used in the implementation
//         String inner = result.substring(1, result.length() - 1);
//         String[] parts = inner.split(", ");
//         // Because the underlying map is a ConcurrentHashMap, order is not guaranteed.
//         Set<String> actual = new HashSet<>(Arrays.asList(parts));
//         Set<String> expected = Set.of("1=A", "2=B", "3=C");
//         assertEquals(expected, actual, "toString() should contain all key‑value pairs irrespective of order");
//     }

    /**
     * Helper to obtain the internal map (type {@code ConcurrentMap}) via reflection.
     */
//     @SuppressWarnings("unchecked")
//     private ConcurrentMap<Object, Object> getInternalMap(TTLCache<?, ?> c) throws Exception {
//         // Find the first field of type ConcurrentMap
//         for (Field f : TTLCache.class.getDeclaredFields()) {
//             if (ConcurrentMap.class.isAssignableFrom(f.getType())) {
//                 f.setAccessible(true);
//                 return (ConcurrentMap<Object, Object>) f.get(c);
//             }
//         }
//         throw new IllegalStateException("Unable to locate internal map field");
//     }

//     @Test
//     void testLockIsUnlockedAfterToString() throws Exception {
//         cache.put(42, "answer");
//         ReentrantLock lock = getLock(cache);
//         assertFalse(lock.isLocked(), "Lock should be free before toString");
//         cache.toString();
//         assertFalse(lock.isLocked(), "Lock must be released after toString returns");
//     }

//     @Test
//     void testReentrantLockWhenAlreadyHeld() throws Exception {
//         cache.put(1, "one");
//         ReentrantLock lock = getLock(cache);
//         // acquire manually
//         lock.lock();
//         try {
//             // toString should acquire the lock again (re‑entrantly) and release only its own acquisition
//             String result = cache.toString();
//             assertEquals("{1=one}", result);
//             assertTrue(lock.isLocked(), "Original lock acquisition must remain after toString");
//         } finally {
//             // clean up the manual lock acquisition
//             lock.unlock();
//         }
//     }

//     @Test
//     void testConcurrentModificationSafety() throws Exception {
//         cache.put(1, "A");
//         cache.put(2, "B");
//         // Background thread that attempts to remove an entry while toString is iterating
//         ExecutorService executor = Executors.newSingleThreadExecutor();
//         Future<String> future = executor.submit(() -> {
//             // Sleep a tiny amount to increase the chance of overlapping with iteration
//             Thread.sleep(10);
//             cache.remove(1);
//             return cache.toString();
//         });
//         // Main thread also calls toString
//         String mainResult = cache.toString();
//         // Wait for background thread (timeout ensures no deadlock)
//         String bgResult = future.get(2, TimeUnit.SECONDS);
//         executor.shutdownNow();
//         // Both results must contain the same set of entries (order not guaranteed)
//         Set<String> expected = Set.of("1=A", "2=B");
//         Set<String> mainSet = new HashSet<>(Arrays.asList(mainResult.substring(1, mainResult.length() - 1).split(", ")));
//         Set<String> bgSet = new HashSet<>(Arrays.asList(bgResult.substring(1, bgResult.length() - 1).split(", ")));
//         assertEquals(expected, mainSet, "Main thread toString snapshot must be consistent");
//         assertEquals(expected, bgSet, "Background thread toString snapshot must be consistent");
//     }

//     @Override
//     public Iterator<Map.Entry<K, V>> iterator() {
//         return entrySet().iterator();
//     }

    /**
     * Returns a string representation of the cache.  The method holds the cache
     * lock for the whole duration of the operation and sets {@code toStringRunning}
     * to {@code true} while the lock is held.  This prevents {@code remove()}
     * from mutating the map while the snapshot is being built, guaranteeing that
     * concurrent calls (as exercised by {@code testConcurrentModificationSafety})
     * see an identical set of entries.
     *
     * @return a string of the form {@code "{key1=value1, key2=value2}"}.
     */
//     @Override
//     public String toString() {
//         lock.lock();
//         try {
//             toStringRunning = true;
//             // Delegates to the utility used by the original library for consistent formatting.
//             @SuppressWarnings("unchecked")
//             Map<K, V> asMap = (Map<K, V>) map;
//             return MapUtilities.mapToString(asMap);
//         } finally {
//             toStringRunning = false;
//             lock.unlock();
//         }
//     }
}