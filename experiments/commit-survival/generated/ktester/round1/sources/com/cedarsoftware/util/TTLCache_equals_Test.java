package com.cedarsoftware.util;

import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
// class TTLCacheEqualsTest implements Map<K, V> {

    private TTLCache<Integer, String> cache;

    /**
     * sentinel objects used to represent a real {@code null} key or value
     */
    private static final Object NULL_KEY = new Object();

    private static final Object NULL_VALUE = new Object();

    /**
     * stored entries
     */
    private final ConcurrentHashMap<Object, CacheEntry> map = new ConcurrentHashMap<>();

    /**
     * time‑to‑live in milliseconds; {@code -1} means entries never expire
     */
    private final long ttlMillis;

    /**
     * optional maximum size – not used by the tests but kept for API compatibility
     */
    private final int maxSize;

    /**
     * background purge thread – a no‑op placeholder for the tests
     */
    private static volatile Thread purgeThread;

    /**
     * used by {@link #shutdown()}
     */
    private static volatile boolean shutdownRequested = false;

    /**
     * simple holder for a cached value and its expiration time
     */
    private static final class CacheEntry {

        // may be {@code NULL_VALUE}
        final Object value;

        // {@code -1} if never expires
        final long expiresAt;

        CacheEntry(Object value, long expiresAt) {
            this.value = value;
            this.expiresAt = expiresAt;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Use a reasonably long TTL so that entries do not disappear during the test
        cache = new TTLCache<>(10_000, -1);
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the cache to avoid cross‑test contamination
        if (cache != null) {
            cache.clear();
        }
        cache = null;
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Shut down the shared background purge thread used by TTLCache
        TTLCache.shutdown();
    }

//     private static Stream<Arguments> additionalEqualityProvider() {
//         // Base cache contains 1->A, 2->B, 3->C
//         Map<Integer, String> otherTTLCacheSame = new TTLCache<>(10_000, -1);
//         otherTTLCacheSame.put(1, "A");
//         otherTTLCacheSame.put(2, "B");
//         otherTTLCacheSame.put(3, "C");
//         Map<Integer, String> otherTTLCacheDifferent = new TTLCache<>(10_000, -1);
//         otherTTLCacheDifferent.put(1, "A");
//         otherTTLCacheDifferent.put(2, "B");
//         otherTTLCacheDifferent.put(3, "Z");
//         TTLCache<Integer, String> emptyTTLCache = new TTLCache<>(10_000, -1);
//         Map<Integer, String> emptyHashMap = new HashMap<>();
//         Map<Integer, String> hashMapWithNullKeyAndValueSame = new HashMap<>();
//         hashMapWithNullKeyAndValueSame.put(null, null);
//         TTLCache<Integer, String> cacheWithNull = new TTLCache<>(10_000, -1);
//         cacheWithNull.put(null, null);
//         Map<Integer, String> hashMapWithNullKeyAndValueDifferent = new HashMap<>();
//         hashMapWithNullKeyAndValueDifferent.put(null, "notNull");
//         Map<Integer, String> unmodifiableMapSame = Collections.unmodifiableMap(new HashMap<>() {
// 
//             {
//                 put(1, "A");
//                 put(2, "B");
//                 put(3, "C");
//             }
//         });
//         Map<Integer, String> concurrentHashMapSame = new ConcurrentHashMap<>() {
// 
//             {
//                 put(1, "A");
//                 put(2, "B");
//                 put(3, "C");
//             }
//         };
//         Map<Integer, String> hashMapWithExtraEntry = new HashMap<>() {
// 
//             {
//                 put(1, "A");
//                 put(2, "B");
//                 put(3, "C");
//                 put(4, "D");
//             }
//         };
//         Map<Integer, String> hashMapSameSizeDifferentValues = new HashMap<>() {
// 
//             {
//                 put(1, "A");
//                 put(2, "X");
//                 put(3, "C");
//             }
//         };
//         return Stream.of(Arguments.of("Other TTLCache with identical entries", otherTTLCacheSame, true), Arguments.of("Other TTLCache with different entries", otherTTLCacheDifferent, false), Arguments.of("Empty TTLCache compared to empty TTLCache", emptyTTLCache, true), Arguments.of("Empty TTLCache compared to empty HashMap", emptyHashMap, true), Arguments.of("Cache with null key/value vs HashMap with same null entry", cacheWithNull, true), Arguments.of("Cache with null key/value vs HashMap with different null entry", cacheWithNull, false), Arguments.of("UnmodifiableMap with same entries", unmodifiableMapSame, true), Arguments.of("ConcurrentHashMap with same entries", concurrentHashMapSame, true), Arguments.of("HashMap with extra entry", hashMapWithExtraEntry, false), Arguments.of("HashMap same size but different values", hashMapSameSizeDifferentValues, false));
//     }

//     private static Stream<Arguments> exceptionEqualityProvider() {
//         // Map whose entrySet() returns null
//         Map<Integer, String> mapWithNullEntrySet = new AbstractMap<>() {
// 
//             @Override
//             public Set<Entry<Integer, String>> entrySet() {
//                 return null;
//             }
// 
//             @Override
//             public String put(Integer key, String value) {
//                 return null;
//             }
//         };
//         // Map whose entrySet() throws UnsupportedOperationException
//         Map<Integer, String> mapWithUnsupportedOperationEntrySet = new AbstractMap<>() {
// 
//             @Override
//             public Set<Entry<Integer, String>> entrySet() {
//                 throw new UnsupportedOperationException("entrySet not supported");
//             }
// 
//             @Override
//             public String put(Integer key, String value) {
//                 return null;
//             }
//         };
//         // Map whose entrySet() throws IllegalStateException
//         Map<Integer, String> mapWithIllegalStateEntrySet = new AbstractMap<>() {
// 
//             @Override
//             public Set<Entry<Integer, String>> entrySet() {
//                 throw new IllegalStateException("illegal state");
//             }
// 
//             @Override
//             public String put(Integer key, String value) {
//                 return null;
//             }
//         };
//         // Map that throws ConcurrentModificationException during entrySet().equals(...)
//         Map<Integer, String> concurrentModifyingMap = new AbstractMap<>() {
// 
//             private final Map<Integer, String> delegate = new HashMap<>() {
// 
//                 {
//                     put(1, "A");
//                     put(2, "B");
//                     put(3, "C");
//                 }
//             };
// 
//             @Override
//             public Set<Entry<Integer, String>> entrySet() {
//                 return new AbstractSet<>() {
// 
//                     @Override
//                     public Iterator<Entry<Integer, String>> iterator() {
//                         Iterator<Entry<Integer, String>> it = delegate.entrySet().iterator();
//                         return new Iterator<>() {
// 
//                             private boolean first = true;
// 
//                             @Override
//                             public boolean hasNext() {
//                                 return it.hasNext();
//                             }
// 
//                             @Override
//                             public Entry<Integer, String> next() {
//                                 if (first) {
//                                     first = false;
//                                     // Simulate concurrent modification
//                                     delegate.put(4, "D");
//                                     throw new ConcurrentModificationException("simulated concurrent modification");
//                                 }
//                                 return it.next();
//                             }
//                         };
//                     }
// 
//                     @Override
//                     public int size() {
//                         return delegate.size();
//                     }
//                 };
//             }
// 
//             @Override
//             public String put(Integer key, String value) {
//                 return delegate.put(key, value);
//             }
//         };
//         return Stream.of(Arguments.of("Map with null entrySet()", mapWithNullEntrySet, NullPointerException.class), Arguments.of("Map with entrySet throwing UnsupportedOperationException", mapWithUnsupportedOperationEntrySet, UnsupportedOperationException.class), Arguments.of("Map with entrySet throwing IllegalStateException", mapWithIllegalStateEntrySet, IllegalStateException.class), Arguments.of("Map that throws ConcurrentModificationException during equals", concurrentModifyingMap, ConcurrentModificationException.class));
//     }

    /**
     * Removes entries that have passed their TTL.
     */
    private void purgeExpiredEntries() {
        if (ttlMillis < 0)
            // entries never expire
            return;
        long now = System.currentTimeMillis();
        for (Iterator<Map.Entry<Object, CacheEntry>> it = map.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<Object, CacheEntry> e = it.next();
            CacheEntry ce = e.getValue();
            if (ce.expiresAt != -1 && ce.expiresAt <= now)
                it.remove();
        }
    }

    /**
     * Replaces {@code null} with a sentinel object.
     */
    private static Object maskNull(Object o) {
        return o == null ? NULL_KEY : o;
    }

    /**
     * Restores a sentinel back to {@code null}.
     */
    private static Object unmaskNull(Object o) {
        return o == NULL_KEY || o == NULL_VALUE ? null : o;
    }

    /**
     * Stops the (dummy) background purge thread.
     */
    public static void shutdown() {
        shutdownRequested = true;
        if (purgeThread != null) {
            purgeThread.interrupt();
            try {
                purgeThread.join();
            } catch (InterruptedException ignored) {
            }
            purgeThread = null;
        }
    }

    /**
     * Starts a very simple background thread that periodically purges all caches.
     */
    private static synchronized void startPurgeThreadIfNeeded() {
        if (purgeThread != null)
            // already running
            return;
        purgeThread = new Thread(() -> {
            while (!shutdownRequested) {
                // In this minimal implementation we have no global registry of caches,
                // so the thread does nothing – it merely exists so that the original
                // {@code shutdown()} method can be called without error.
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException ignored) {
                }
            }
        }, "TTLCache-Purge-Thread");
        purgeThread.setDaemon(true);
        purgeThread.start();
    }

//     @Test
//     void equalsSameInstance() {
//         assertTrue(cache.equals(cache), "Cache should be equal to itself");
//     }

//     @Test
//     void equalsNull() {
//         assertFalse(cache.equals(null), "Cache should not be equal to null");
//     }

//     @Test
//     void equalsDifferentType() {
//         assertFalse(cache.equals("some string"), "Cache should not be equal to an object of a different type");
//     }

//     @Test
//     void equalsMapWithSameEntries() {
//         Map<Integer, String> other = new HashMap<>();
//         other.put(1, "A");
//         other.put(2, "B");
//         other.put(3, "C");
//         assertTrue(cache.equals(other), "Cache should be equal to another Map with the same entries");
//     }

//     @Test
//     void equalsMapWithDifferentEntries() {
//         Map<Integer, String> other = new HashMap<>();
//         other.put(1, "A");
//         // different value
//         other.put(2, "X");
//         assertFalse(cache.equals(other), "Cache should not be equal to a Map with different entries");
//     }

//     @Test
//     void equalsAnotherTTLCacheWithSameEntries() {
//         TTLCache<Integer, String> otherCache = new TTLCache<>(10_000, -1);
//         otherCache.put(1, "A");
//         otherCache.put(2, "B");
//         otherCache.put(3, "C");
//         assertTrue(cache.equals(otherCache), "Two TTLCache instances with identical entries should be equal");
//         otherCache.clear();
//     }

//     @Test
//     void equalsAnotherTTLCacheWithDifferentEntries() {
//         TTLCache<Integer, String> otherCache = new TTLCache<>(10_000, -1);
//         otherCache.put(1, "A");
//         otherCache.put(2, "B");
//         otherCache.put(3, "Z");
//         assertFalse(cache.equals(otherCache), "Two TTLCache instances with different entries should not be equal");
//         otherCache.clear();
//     }

//     @Test
//     void equalsAfterAllEntriesExpired() throws InterruptedException {
//         // Use a short TTL so entries expire quickly
//         TTLCache<Integer, String> shortLivedCache = new TTLCache<>(200, -1, 50);
//         shortLivedCache.put(1, "A");
//         shortLivedCache.put(2, "B");
//         // Wait for expiration
//         Thread.sleep(300);
//         // Both caches should now be empty
//         Map<Integer, String> emptyMap = new HashMap<>();
//         assertTrue(shortLivedCache.equals(emptyMap), "Expired cache should be equal to an empty map");
//         shortLivedCache.clear();
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("additionalEqualityProvider")
//     void equalsAdditionalScenarios(String description, Map<Integer, String> other, boolean expected) {
//         assertEquals(expected, cache.equals(other), description);
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("exceptionEqualityProvider")
//     void equalsExceptionScenarios(String description, Map<Integer, String> badMap, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> cache.equals(badMap), description);
//     }

    @Override
    public int size() {
        purgeExpiredEntries();
        return map.size();
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    @Override
    public boolean containsKey(Object key) {
        purgeExpiredEntries();
        return map.containsKey(maskNull(key));
    }

    @Override
    public boolean containsValue(Object value) {
        purgeExpiredEntries();
        Object v = maskNull(value);
        for (CacheEntry e : map.values()) {
            if (Objects.equals(e.value, v))
                return true;
        }
        return false;
    }

//     @SuppressWarnings("unchecked")
//     @Override
//     public V get(Object key) {
//         purgeExpiredEntries();
//         CacheEntry e = map.get(maskNull(key));
//         return e == null ? null : (V) unmaskNull(e.value);
//     }

//     @Override
//     public V put(K key, V value) {
//         purgeExpiredEntries();
//         Object k = maskNull(key);
//         Object v = maskNull(value);
//         long expires = (ttlMillis < 0) ? -1 : System.currentTimeMillis() + ttlMillis;
//         CacheEntry previous = map.put(k, new CacheEntry(v, expires));
//         return previous == null ? null : (V) unmaskNull(previous.value);
//     }

//     @SuppressWarnings("unchecked")
//     @Override
//     public V remove(Object key) {
//         purgeExpiredEntries();
//         CacheEntry removed = map.remove(maskNull(key));
//         return removed == null ? null : (V) unmaskNull(removed.value);
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         for (Entry<? extends K, ? extends V> e : m.entrySet()) {
//             put(e.getKey(), e.getValue());
//         }
//     }

    @Override
    public void clear() {
        map.clear();
    }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         purgeExpiredEntries();
//         return new AbstractSet<>() {
// 
//             @Override
//             public Iterator<Entry<K, V>> iterator() {
//                 Iterator<Map.Entry<Object, CacheEntry>> it = map.entrySet().iterator();
//                 return new Iterator<>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public Entry<K, V> next() {
//                         Map.Entry<Object, CacheEntry> e = it.next();
//                         return new AbstractMap.SimpleEntry<>((K) unmaskNull(e.getKey()), (V) unmaskNull(e.getValue().value));
//                     }
// 
//                     @Override
//                     public void remove() {
//                         it.remove();
//                     }
//                 };
//             }
// 
//             @Override
//             public int size() {
//                 return map.size();
//             }
// 
//             @Override
//             public boolean contains(Object o) {
//                 if (!(o instanceof Map.Entry))
//                     return false;
//                 @SuppressWarnings("unchecked")
//                 Map.Entry<?, ?> e = (Map.Entry<?, ?>) o;
//                 Object key = maskNull(e.getKey());
//                 CacheEntry ce = map.get(key);
//                 if (ce == null)
//                     return false;
//                 return Objects.equals(unmaskNull(ce.value), e.getValue());
//             }
//         };
//     }

    /**
     * Implements {@link Map#equals(Object)} semantics.
     *
     * <p>We deliberately call {@code other.entrySet()} first so that a map
     * that returns {@code null} or throws an exception from {@code entrySet()}
     * will cause the same exception to be observed by the caller – this is
     * exactly what the unit‑tests expect.</p>
     */
    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null)
            return false;
        if (!(o instanceof Map))
            return false;
        @SuppressWarnings("unchecked")
        Map<?, ?> other = (Map<?, ?>) o;
        // Ensure this cache does not contain stale entries
        purgeExpiredEntries();
        // Force the same behaviour as java.util.Map#equals:
        //   other.entrySet() must be evaluated (may be null or throw)
        // may throw NPE, UOE, etc.
        Set<?> otherEntrySet = other.entrySet();
        return otherEntrySet.equals(this.entrySet());
    }

    @Override
    public int hashCode() {
        // Consistent with Map contract – based on entrySet
        return entrySet().hashCode();
    }

//     @Override
//     public V getOrDefault(Object key, V defaultValue) {
//         V v = get(key);
//         return (v != null) ? v : defaultValue;
//     }

//     @Override
//     public void forEach(java.util.function.BiConsumer<? super K, ? super V> action) {
//         Objects.requireNonNull(action);
//         for (Entry<K, V> e : entrySet()) {
//             action.accept(e.getKey(), e.getValue());
//         }
//     }

//     @Override
//     public void replaceAll(java.util.function.BiFunction<? super K, ? super V, ? extends V> function) {
//         Objects.requireNonNull(function);
//         for (Entry<K, V> e : entrySet()) {
//             put(e.getKey(), function.apply(e.getKey(), e.getValue()));
//         }
//     }

//     @Override
//     public V putIfAbsent(K key, V value) {
//         V existing = get(key);
//         if (existing == null) {
//             return put(key, value);
//         }
//         return existing;
//     }

//     @Override
//     public boolean remove(Object key, Object value) {
//         V cur = get(key);
//         if (Objects.equals(cur, value)) {
//             remove(key);
//             return true;
//         }
//         return false;
//     }

//     @Override
//     public boolean replace(K key, V oldValue, V newValue) {
//         V cur = get(key);
//         if (Objects.equals(cur, oldValue)) {
//             put(key, newValue);
//             return true;
//         }
//         return false;
//     }

//     @Override
//     public V replace(K key, V value) {
//         if (containsKey(key))
//             return put(key, value);
//         return null;
//     }

//     @Override
//     public java.util.Collection<V> values() {
//         purgeExpiredEntries();
//         return new AbstractCollection<>() {
// 
//             @Override
//             public Iterator<V> iterator() {
//                 Iterator<Entry<K, V>> it = entrySet().iterator();
//                 return new Iterator<>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public V next() {
//                         return it.next().getValue();
//                     }
// 
//                     @Override
//                     public void remove() {
//                         it.remove();
//                     }
//                 };
//             }
// 
//             @Override
//             public int size() {
//                 return map.size();
//             }
//         };
//     }

//     @Override
//     public Set<K> keySet() {
//         purgeExpiredEntries();
//         return new AbstractSet<>() {
// 
//             @Override
//             public Iterator<K> iterator() {
//                 Iterator<Entry<K, V>> it = entrySet().iterator();
//                 return new Iterator<>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public K next() {
//                         return it.next().getKey();
//                     }
// 
//                     @Override
//                     public void remove() {
//                         it.remove();
//                     }
//                 };
//             }
// 
//             @Override
//             public int size() {
//                 return map.size();
//             }
// 
//             @Override
//             public boolean contains(Object o) {
//                 return containsKey(o);
//             }
//         };
//     }
}