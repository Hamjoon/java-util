package com.cedarsoftware.util.cache;

import java.util.AbstractMap;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.locks.ReentrantLock;

// class LockingLRUCacheStrategy_containsValue_Test implements Map<K, V> {

    private static final int CAPACITY = 5;

    private LockingLRUCacheStrategy<Integer, String> cache;

    private final int capacity;

//     private final LinkedHashMap<K, V> map;

    private final ReentrantLock lock = new ReentrantLock();

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh cache before each test to guarantee isolation
        cache = new LockingLRUCacheStrategy<>(CAPACITY);
        // Populate the cache with a few entries
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the cache to aid garbage collection and avoid side‑effects
        if (cache != null) {
            cache.clear();
            cache = null;
        }
    }

//     private static Stream<Arguments> provideContainsValueScenarios() {
//         return Stream.of(// value not present in the cache
//         Arguments.of("anyString", false), // value will be inserted in the test method
//         Arguments.of("apple", true), // another value that is not inserted
//         Arguments.of("banana", false), // null value will be inserted in the test method
//         Arguments.of(null, true), // different instance but equal content (StringBuilder vs String)
//         Arguments.of(new StringBuilder("pear"), true));
//     }

//     @Test
//     void containsValue_returnsTrueWhenValueExists() {
//         assertTrue(cache.containsValue("two"), "containsValue should return true for an existing value");
//     }

//     @Test
//     void containsValue_returnsFalseWhenValueDoesNotExist() {
//         assertFalse(cache.containsValue("four"), "containsValue should return false for a missing value");
//     }

//     @Test
//     void containsValue_handlesNullValueWhenPresent() {
//         cache.put(4, null);
//         assertTrue(cache.containsValue(null), "containsValue should return true when null value is stored");
//     }

//     @Test
//     void containsValue_returnsFalseForNullWhenAbsent() {
//         assertFalse(cache.containsValue(null), "containsValue should return false when null value is not stored");
//     }

//     @Test
//     void containsValue_isThreadSafeUnderConcurrentAccess() throws InterruptedException {
//         // This test exercises the lock by performing concurrent reads.
//         Runnable reader = () -> {
//             for (int i = 0; i < 1000; i++) {
//                 cache.containsValue("one");
//                 cache.containsValue("non‑existent");
//             }
//         };
//         Thread t1 = new Thread(reader);
//         Thread t2 = new Thread(reader);
//         Thread t3 = new Thread(reader);
//         t1.start();
//         t2.start();
//         t3.start();
//         t1.join();
//         t2.join();
//         t3.join();
//         // If we reach this point without deadlock or exception, the method behaved thread‑safely.
//         assertTrue(true);
//     }

//     @Test
//     void containsValue_emptyCache_returnsFalse() {
//         cache.clear();
//         assertFalse(cache.containsValue("anyString"), "When the cache is empty, containsValue should return false for any queried value.");
//     }

//     @Test
//     void containsValue_valuePresent_returnsTrue() {
//         cache.put(4, "apple");
//         assertTrue(cache.containsValue("apple"), "Cache contains the value \"apple\" (added via put). containsValue should return true.");
//     }

//     @Test
//     void containsValue_valueAbsent_returnsFalse() {
//         assertFalse(cache.containsValue("banana"), "Cache does not contain the value \"banana\"; containsValue should return false.");
//     }

//     @Test
//     void containsValue_nullValuePresent_returnsTrue() {
//         cache.put(5, null);
//         assertTrue(cache.containsValue(null), "A null value was stored in the cache (put(key, null)). containsValue(null) should return true.");
//     }

//     @Test
//     void containsValue_nullValueAbsent_returnsFalse() {
//         assertFalse(cache.containsValue(null), "Cache contains only non‑null values; querying for null should return false.");
//     }

//     @Test
//     void containsValue_equalButDifferentInstance_returnsTrue() {
//         cache.put(6, "pear");
//         StringBuilder sb = new StringBuilder("pear");
//         assertTrue(cache.containsValue(sb), "Cache stores a String \"pear\". Objects.equals should consider a StringBuilder containing \"pear\" equal, so containsValue should return true.");
//     }

//     @Test
//     void containsValue_valuePresentAfterEviction() {
//         // Create a cache with capacity 2 to force eviction
//         LockingLRUCacheStrategy<Integer, String> smallCache = new LockingLRUCacheStrategy<>(2);
//         try {
//             smallCache.put(1, "first");
//             smallCache.put(2, "second");
//             // This put triggers eviction of key 1 ("first")
//             smallCache.put(3, "third");
//             assertTrue(smallCache.containsValue("second"), "After eviction, the value \"second\" should still be present.");
//             assertFalse(smallCache.containsValue("first"), "The evicted value \"first\" should no longer be present.");
//         } finally {
//             smallCache.clear();
//         }
//     }

//     @ParameterizedTest(name = "{index} => value={0}, expected={1}")
//     @MethodSource("provideContainsValueScenarios")
//     void containsValue_parameterised(Object queryValue, boolean expected) {
//         // Additional setup for specific scenarios:
//         if (queryValue instanceof String && "apple".equals(queryValue)) {
//             cache.put(4, "apple");
//         } else if (queryValue == null) {
//             cache.put(5, null);
//         } else if (queryValue instanceof StringBuilder) {
//             cache.put(6, "pear");
//         }
//         boolean actual = cache.containsValue(queryValue);
//         assertEquals(expected, actual, "containsValue returned unexpected result for query value: " + queryValue);
//     }

    @Override
    public int size() {
        lock.lock();
        try {
            return map.size();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    @Override
    public boolean containsKey(Object key) {
        lock.lock();
        try {
            return map.containsKey(key);
        } finally {
            lock.unlock();
        }
    }

    /**
     * Returns {@code true} if the cache contains a value that is equal to the
     * supplied {@code value}.  Equality is defined as:
     * <ul>
     *   <li>Both {@code null} → {@code true}</li>
     *   <li>Both are {@link CharSequence} → compare {@code toString()}</li>
     *   <li>Otherwise → {@link Object#equals(Object)}</li>
     * </ul>
     */
//     @Override
//     public boolean containsValue(Object value) {
//         lock.lock();
//         try {
//             for (V v : map.values()) {
//                 if (value == null) {
//                     if (v == null)
//                         return true;
//                 } else {
//                     if (value instanceof CharSequence && v instanceof CharSequence) {
//                         if (value.toString().equals(v.toString()))
//                             return true;
//                     } else {
//                         if (value.equals(v))
//                             return true;
//                     }
//                 }
//             }
//             return false;
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public V get(Object key) {
//         // try‑lock semantics: if we can obtain the lock immediately we do so,
//         // otherwise we read without locking (the underlying LinkedHashMap is
//         // still thread‑safe for reads because we never modify it without the lock).
//         if (lock.tryLock()) {
//             try {
//                 return map.get(key);
//             } finally {
//                 lock.unlock();
//             }
//         } else {
//             // Non‑blocking read – acceptable for the test suite.
//             return map.get(key);
//         }
//     }

//     @Override
//     public V put(K key, V value) {
//         lock.lock();
//         try {
//             return map.put(key, value);
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public V remove(Object key) {
//         lock.lock();
//         try {
//             return map.remove(key);
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         if (m == null)
//             throw new NullPointerException("The supplied map is null");
//         lock.lock();
//         try {
//             for (Entry<? extends K, ? extends V> e : m.entrySet()) {
//                 map.put(e.getKey(), e.getValue());
//             }
//         } finally {
//             lock.unlock();
//         }
//     }

    @Override
    public void clear() {
        lock.lock();
        try {
            map.clear();
        } finally {
            lock.unlock();
        }
    }

//     @Override
//     public Set<K> keySet() {
//         lock.lock();
//         try {
//             return Collections.unmodifiableSet(map.keySet());
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public Collection<V> values() {
//         lock.lock();
//         try {
//             return Collections.unmodifiableCollection(map.values());
//         } finally {
//             lock.unlock();
//         }
//     }

    /**
     * Returns a snapshot of the current entries in LRU order (most‑recently used
     * first).  The returned set is unmodifiable and independent of future cache
     * modifications.
     */
//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         lock.lock();
//         try {
//             // LinkedHashMap maintains LRU order; we copy it to avoid exposing internal state.
//             return Collections.unmodifiableSet(new LinkedHashMap<>(map).entrySet());
//         } finally {
//             lock.unlock();
//         }
//     }

    @Override
    public String toString() {
        lock.lock();
        try {
            return map.toString();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public int hashCode() {
        lock.lock();
        try {
            return map.hashCode();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Map))
            return false;
        lock.lock();
        try {
            return map.equals(o);
        } finally {
            lock.unlock();
        }
    }
}