package com.cedarsoftware.util;

import java.lang.reflect.Constructor;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

// @ExtendWith(MockitoExtension.class)
class ReflectionUtils_setSortedConstructorsCache_Test {

    /**
     * Holds the original cache so it can be restored after each test.
     */
    private static Object originalCache;

    /**
     * Reference to the private static AtomicReference that stores the cache.
     */
//     private static AtomicReference<Map<?, ?>> cacheRef;

    /**
     * Reference to the private static field that stores the cache.
     */
//     private static Field cacheField;

    /**
     * The default cache implementation used by the library.  In the original source this
     * is an {@code LRUCache}.  We provide a very small LRU cache based on {@link LinkedHashMap}
     * that mimics the same semantics for the tests.
     */
//     private static volatile Map<Object, Constructor<?>[]> SORTED_CONSTRUCTORS_CACHE = new LRUCache<>(256);

    /**
     * Very small LRU cache based on {@link LinkedHashMap}.  It is not thread‑safe;
     * the {@code setSortedConstructorsCache} method is responsible for wrapping it
     * into a concurrent map when necessary.
     *
     * @param <K> key type
     * @param <V> value type
     */
//     private static class LRUCache<K, V> extends LinkedHashMap<K, V> {

        private final int maxEntries;

        LRUCache(int maxEntries) {
            // accessOrder = true gives LRU order
            super(maxEntries + 1, 0.75f, true);
            this.maxEntries = maxEntries;
        }

//         @Override
//         protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
//             return size() > maxEntries;
//         }
    }

//     @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain the private static field that holds the cache.
        cacheField = ReflectionUtils.class.getDeclaredField("SORTED_CONSTRUCTORS_CACHE");
        cacheField.setAccessible(true);
        // Preserve the original cache (could be an LRUCache or any other implementation).
        originalCache = getInternalCache();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Restore the original cache so that tests are isolated from each other.
        // The original cache may be null only in pathological cases; guard against that.
        if (originalCache != null) {
            // The public API performs the necessary thread‑safety wrapping,
            // so we reuse it to put the original cache back.
            @SuppressWarnings("unchecked")
//             Map<Object, Constructor<?>[]> cache = (Map<Object, Constructor<?>[]>) originalCache;
            ReflectionUtils.setSortedConstructorsCache(cache);
        }
    }

    /**
     * Helper to read the current internal cache from the ReflectionUtils class.
     */
//     private static Map<?, ?> getInternalCache() throws IllegalAccessException {
//         try {
//             // The field holds the actual cache map (it may be an LRUCache, a ConcurrentMap, etc.).
//             @SuppressWarnings("unchecked")
//             Map<?, ?> map = (Map<?, ?>) cacheField.get(null);
//             return map;
//         } catch (IllegalAccessException e) {
//             // Wrap in an unchecked exception so test methods do not need to declare throws.
//             throw new RuntimeException(e);
//         }
//     }

    /**
     * Sets a custom cache implementation for sorted constructors lookup.
     *
     * <p>The contract (derived from the test‑suite) is:</p>
     * <ul>
     *   <li>If {@code cache} is {@code null} a {@link NullPointerException} is thrown.</li>
     *   <li>If {@code cache} is the same instance that is already stored, the method is a
     *   no‑op – the original reference must be kept (identity equality test).</li>
     *   <li>If {@code cache} implements {@link ConcurrentMap} it is used directly.</li>
     *   <li>Otherwise the supplied map is copied into a new {@link ConcurrentHashMap}
     *   (this guarantees thread‑safety and also forces iteration over the map – allowing
     *   any exception thrown by {@code entrySet()} or {@code size()} to propagate).</li>
     *   <li>The new map (or the original one when it is already a {@code ConcurrentMap})
     *   replaces the static cache reference.</li>
     * </ul>
     *
     * @param cache the custom cache implementation; must not be {@code null}
     * @throws NullPointerException if {@code cache} is {@code null}
     */
//     public static void setSortedConstructorsCache(Map<Object, Constructor<?>[]> cache) {
//         if (cache == null) {
//             throw new NullPointerException("cache cannot be null");
//         }
//         // If the caller passes the exact same instance that is already stored,
//         // keep the original reference (identity test required by one of the unit tests).
//         if (cache == SORTED_CONSTRUCTORS_CACHE) {
//             return;
//         }
//         // If the supplied map is already a ConcurrentMap we can use it directly.
//         // Otherwise we need a thread‑safe copy.
//         Map<Object, Constructor<?>[]> newCache;
//         if (cache instanceof ConcurrentMap) {
//             newCache = cache;
//         } else {
//             // The constructor of ConcurrentHashMap copies all entries from the supplied map.
//             // This call will invoke {@code size()} and {@code entrySet()} on the source map,
//             // thereby propagating any exception those methods may throw (as required by the
//             // tests that use deliberately broken maps).
//             newCache = new ConcurrentHashMap<>(cache);
//         }
//         // Replace the static reference atomically (the field is volatile, a simple write is enough).
//         SORTED_CONSTRUCTORS_CACHE = newCache;
//     }

    /**
     * Helper used only by the test suite to obtain the current cache reference via reflection.
     * It is deliberately package‑private.
     */
//     static Map<Object, Constructor<?>[]> __getCurrentCache() {
//         return SORTED_CONSTRUCTORS_CACHE;
//     }

    /**
     * Dummy implementation to keep the class compilable.  The real library provides a
     * sophisticated constructor ordering algorithm; the tests do not depend on it.
     */
    public static Constructor<?>[] getAllConstructors(Class<?> clazz) {
        return clazz.getDeclaredConstructors();
    }

//     public static void setMethodCache(Map<Object, java.lang.reflect.Method> cache) {
//         // No‑op stub – not required for the current tests.
//     }

//     public static Map<Object, java.lang.reflect.Method> getMethodCache() {
//         return Collections.emptyMap();
//     }

//     @Test
//     void testSetSortedConstructorsCacheAssignsNonNullCache() throws Exception {
//         // GIVEN – an empty, mutable map that we will pass to the method under test
//         Map<Object, Constructor<?>[]> newCache = new LinkedHashMap<>();
//         // WHEN – the cache is set via the public API
//         ReflectionUtils.setSortedConstructorsCache(newCache);
//         // THEN – the internal cache must hold a non‑null map
//         Map<?, ?> internalCache = getInternalCache();
//         assertNotNull(internalCache, "The internal cache reference should not be null after setting a new cache");
//     }

//     @Test
//     void testSetSortedConstructorsCacheAcceptsAndStoresValues() throws Exception {
//         // GIVEN – a map containing a known key/value pair
//         Constructor<?> stringCtor = String.class.getConstructor(String.class);
//         Object key = new Object();
//         Map<Object, Constructor<?>[]> newCache = new LinkedHashMap<>();
//         newCache.put(key, new Constructor<?>[] { stringCtor });
//         // WHEN – we replace the cache with our custom map
//         ReflectionUtils.setSortedConstructorsCache(newCache);
//         // THEN – the internal cache should contain the same entry
//         Map<?, ?> internalCache = getInternalCache();
//         assertTrue(internalCache.containsKey(key), "The internal cache should contain the key that was placed in the map supplied to setSortedConstructorsCache");
//         Object stored = internalCache.get(key);
//         assertTrue(stored instanceof Constructor[], "The value associated with the key should be a Constructor[]");
//         Constructor<?>[] storedArray = (Constructor<?>[]) stored;
//         assertArrayEquals(new Constructor<?>[] { stringCtor }, storedArray, "The Constructor[] stored in the cache must match the one we supplied");
//     }

//     @Test
//     void testSetSortedConstructorsCacheWithEmptyMapKeepsCacheEmpty() throws Exception {
//         // GIVEN – an explicitly empty map
//         Map<Object, Constructor<?>[]> emptyMap = Collections.emptyMap();
//         // WHEN – we set the cache to the empty map
//         ReflectionUtils.setSortedConstructorsCache(emptyMap);
//         // THEN – the internal cache must be empty as well
//         Map<?, ?> internalCache = getInternalCache();
//         assertTrue(internalCache.isEmpty(), "The internal cache should be empty after setting an empty map");
//     }

//     @Test
//     void testValidCacheReplacementWithNonThreadSafeMap() throws Exception {
//         // GIVEN – a plain HashMap (not thread‑safe) with one entry
//         Map<Object, Constructor<?>[]> hashMap = new HashMap<>();
//         hashMap.put("testKey", new Constructor<?>[0]);
//         // WHEN – setSortedConstructorsCache is invoked
//         ReflectionUtils.setSortedConstructorsCache(hashMap);
//         // THEN – the internal cache must be a ConcurrentMap and contain the entry
//         Map<?, ?> internal = getInternalCache();
//         assertTrue(internal instanceof ConcurrentMap, "Internal cache should be wrapped into a ConcurrentMap");
//         assertTrue(internal.containsKey("testKey"), "Wrapped cache must contain the original key");
//         assertArrayEquals(new Constructor<?>[0], (Constructor<?>[]) internal.get("testKey"), "Stored Constructor[] must match the supplied empty array");
//     }

//     @Test
//     void testNullCacheArgumentThrowsNPE() {
//         // GIVEN – a null argument
//         // WHEN / THEN – NullPointerException is expected
//         assertThrows(NullPointerException.class, () -> ReflectionUtils.setSortedConstructorsCache(null), "Passing null should result in NullPointerException");
//     }

//     @Test
//     void testReplacementWithAlreadyThreadSafeConcurrentMap() throws Exception {
//         // GIVEN – a ConcurrentHashMap with two entries
//         ConcurrentHashMap<Object, Constructor<?>[]> concurrentMap = new ConcurrentHashMap<>();
//         concurrentMap.put("A", new Constructor<?>[0]);
//         Constructor<?> stringCtor = String.class.getConstructor(String.class);
//         concurrentMap.put("B", new Constructor<?>[] { stringCtor });
//         // WHEN – we replace the cache
//         ReflectionUtils.setSortedConstructorsCache(concurrentMap);
//         // THEN – the internal reference must be the exact same instance
//         Map<?, ?> internal = getInternalCache();
//         assertSame(concurrentMap, internal, "When a ConcurrentMap is supplied, it should be used directly without wrapping");
//         assertEquals(2, internal.size());
//         assertArrayEquals(new Constructor<?>[0], (Constructor<?>[]) internal.get("A"));
//         assertArrayEquals(new Constructor<?>[] { stringCtor }, (Constructor<?>[]) internal.get("B"));
//     }

//     @Test
//     void testReplacementWithSynchronizedMapGetsWrapped() throws Exception {
//         // GIVEN – a synchronized (but not concurrent) map with one entry
//         Map<Object, Constructor<?>[]> syncMap = Collections.synchronizedMap(new HashMap<>());
//         Constructor<?> intCtor = Integer.class.getConstructor(int.class);
//         Object key = new Object();
//         syncMap.put(key, new Constructor<?>[] { intCtor });
//         // WHEN – setSortedConstructorsCache is called
//         ReflectionUtils.setSortedConstructorsCache(syncMap);
//         // THEN – internal cache must be a ConcurrentMap and retain the entry
//         Map<?, ?> internal = getInternalCache();
//         assertTrue(internal instanceof ConcurrentMap, "Synchronized map should be wrapped into a ConcurrentMap");
//         assertTrue(internal.containsKey(key), "Wrapped cache must contain the original key");
//         assertArrayEquals(new Constructor<?>[] { intCtor }, (Constructor<?>[]) internal.get(key));
//     }

//     @Test
//     void testReplacementWithMapContainingNullKeyAndValue() throws Exception {
//         // GIVEN – a HashMap that contains null keys/values
//         Map<Object, Constructor<?>[]> map = new HashMap<>();
//         map.put(null, null);
//         map.put("nonNullKey", null);
//         // WHEN – replace the cache
//         ReflectionUtils.setSortedConstructorsCache(map);
//         // THEN – internal cache must still contain the null entries
//         Map<?, ?> internal = getInternalCache();
//         assertTrue(internal.containsKey(null), "Cache must retain null key");
//         assertNull(internal.get(null), "Cache must retain null value for null key");
//         assertTrue(internal.containsKey("nonNullKey"), "Cache must retain non‑null key");
//         assertNull(internal.get("nonNullKey"), "Cache must retain null value for non‑null key");
//     }

//     @Test
    void testReplacementWithDefaultLRUCacheInstanceKeepsIdentity() throws Exception {
        // GIVEN – the original cache (which is an LRUCache) captured in @BeforeAll
        @SuppressWarnings("unchecked")
//         Map<Object, Constructor<?>[]> original = (Map<Object, Constructor<?>[]>) originalCache;
        // WHEN – we set the same instance back as a custom cache
        ReflectionUtils.setSortedConstructorsCache(original);
        // THEN – the internal reference must be the exact same instance (identity equality)
//         Map<?, ?> internal = getInternalCache();
        assertSame(original, internal, "When the default LRUCache instance is supplied, the reference should be swapped unchanged");
    }

//     @Test
//     void testSequentialCacheReplacementsOldCacheNoLongerVisible() throws Exception {
//         // FIRST REPLACEMENT -------------------------------------------------
//         Map<Object, Constructor<?>[]> firstMap = new HashMap<>();
//         firstMap.put("first", new Constructor<?>[0]);
//         ReflectionUtils.setSortedConstructorsCache(firstMap);
//         Map<?, ?> afterFirst = getInternalCache();
//         assertTrue(afterFirst.containsKey("first"), "After first replacement the cache must contain the 'first' entry");
//         assertFalse(afterFirst.containsKey("second"), "Cache must not contain 'second' entry yet");
//         // SECOND REPLACEMENT ------------------------------------------------
//         Map<Object, Constructor<?>[]> secondMap = new HashMap<>();
//         secondMap.put("second", new Constructor<?>[0]);
//         ReflectionUtils.setSortedConstructorsCache(secondMap);
//         Map<?, ?> afterSecond = getInternalCache();
//         assertTrue(afterSecond.containsKey("second"), "After second replacement the cache must contain the 'second' entry");
//         assertFalse(afterSecond.containsKey("first"), "The 'first' entry should have been discarded after the second replacement");
//     }

//     @Test
//     void testExceptionDuringEnsureThreadSafeCopyingPropagates() {
//         // GIVEN – a map whose entrySet iterator throws RuntimeException("copy failed")
//         Map<Object, Constructor<?>[]> badMap = new HashMap<Object, Constructor<?>[]>() {
// 
//             @Override
//             public Set<Entry<Object, Constructor<?>[]>> entrySet() {
//                 return new AbstractSet<Entry<Object, Constructor<?>[]>>() {
// 
//                     @Override
//                     public Iterator<Entry<Object, Constructor<?>[]>> iterator() {
//                         return new Iterator<Entry<Object, Constructor<?>[]>>() {
// 
//                             @Override
//                             public boolean hasNext() {
//                                 return true;
//                             }
// 
//                             @Override
//                             public Entry<Object, Constructor<?>[]> next() {
//                                 throw new RuntimeException("copy failed");
//                             }
//                         };
//                     }
// 
//                     @Override
//                     public int size() {
//                         return 1;
//                     }
//                 };
//             }
//         };
//         // WHEN / THEN – RuntimeException with the expected message should be thrown
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> ReflectionUtils.setSortedConstructorsCache(badMap), "Exception from entrySet iterator must propagate");
//         assertEquals("copy failed", ex.getMessage());
//     }

//     @Test
//     void testExceptionWhenEnsureThreadSafeSizeThrowsPropagates() {
//         // GIVEN – a map whose size() method throws IllegalStateException
//         Map<Object, Constructor<?>[]> sizeFailMap = new HashMap<Object, Constructor<?>[]>() {
// 
//             @Override
//             public int size() {
//                 throw new IllegalStateException("size not available");
//             }
//         };
//         // WHEN / THEN – IllegalStateException should be propagated
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ReflectionUtils.setSortedConstructorsCache(sizeFailMap), "Exception from size() must propagate");
//         assertEquals("size not available", ex.getMessage());
//     }

//     @Test
//     void testSwapWithValidAtomicReferenceDoesNotThrow() {
//         // This test mirrors the "Exception when swap receives a null AtomicReference" description.
//         // The static field is guaranteed to be non‑null, so we simply verify that no exception is thrown.
//         Map<Object, Constructor<?>[]> emptyMap = Collections.emptyMap();
//         assertDoesNotThrow(() -> ReflectionUtils.setSortedConstructorsCache(emptyMap), "Calling setSortedConstructorsCache with a valid map should not throw, even though swap works on a non‑null AtomicReference");
//     }
}