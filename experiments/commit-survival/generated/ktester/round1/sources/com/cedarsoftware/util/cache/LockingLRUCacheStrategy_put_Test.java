package com.cedarsoftware.util.cache;

import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

// class LockingLRUCacheStrategy_put_Test implements Map<K, V> {

    private static final int CAPACITY = 3;

    private LockingLRUCacheStrategy<Integer, String> cache;

    private static final int DEFAULT_CAPACITY = 3;

    /**
     * Lock used for all write operations.
     */
    private final Lock lock = new ReentrantLock();

    /**
     * Maximum number of entries the cache may hold.
     */
    private final int capacity;

//     @BeforeEach
    void setupBeforeEach() {
        // Fresh cache with default capacity before each test
        cache = new LockingLRUCacheStrategy<>(DEFAULT_CAPACITY);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the cache to ensure no residual state
        cache.clear();
    }

    /**
     * Evicts the eldest entry if the cache size exceeds the configured capacity.
     */
//     private void evictIfNecessary() {
//         if (capacity == 0) {
//             cache.clear();
//             return;
//         }
//         while (cache.size() > capacity) {
//             Iterator<Map.Entry<K, V>> it = cache.entrySet().iterator();
//             if (it.hasNext()) {
//                 it.next();
//                 it.remove();
//             }
//         }
//     }

//     @Test
//     void putNewKeyReturnsNullAndStoresEntry() {
//         // given
//         Integer key = 1;
//         String value = "one";
//         // when
//         Object returned = cache.put(key, value);
//         // then
//         assertNull(returned, "put should return null when inserting a new key");
//         assertEquals(value, cache.get(key), "Cache should contain the inserted value");
//         assertEquals(1, cache.size(), "Cache size should be 1 after one insertion");
//     }

//     @Test
//     void putExistingKeyUpdatesValueAndReturnsNewValue() {
//         // given
//         Integer key = 2;
//         String firstValue = "first";
//         String secondValue = "second";
//         // initial insertion
//         cache.put(key, firstValue);
//         // when
//         Object returned = cache.put(key, secondValue);
//         // then
//         assertEquals(secondValue, returned, "put should return the new value when key already exists");
//         assertEquals(secondValue, cache.get(key), "Cache should contain the updated value");
//         assertEquals(1, cache.size(), "Cache size should remain unchanged after updating an existing key");
//     }

//     @Test
//     void putBeyondCapacityEvictsLeastRecentlyUsedEntry() {
//         // given: fill cache to capacity
//         cache.put(1, "one");
//         cache.put(2, "two");
//         cache.put(3, "three");
//         // Access key 2 to make it most recently used (LRU order: 1,3,2)
//         assertEquals("two", cache.get(2));
//         // when: add one more entry, causing eviction
//         cache.put(4, "four");
//         // then: size should stay at capacity
//         assertEquals(CAPACITY, cache.size(), "Cache size should stay at defined capacity after eviction");
//         // key 1 should have been evicted (it was the least recently used)
//         assertNull(cache.get(1), "Least recently used entry should be evicted");
//         // other keys should still be present
//         assertEquals("two", cache.get(2), "Recently accessed entry should remain");
//         assertEquals("three", cache.get(3), "Middle entry should remain");
//         assertEquals("four", cache.get(4), "Newly added entry should be present");
//     }

//     @Test
//     void evictionWhenCapacityIsExceeded() {
//         // Use a cache with capacity 2 for this scenario
//         LockingLRUCacheStrategy<String, Integer> smallCache = new LockingLRUCacheStrategy<>(2);
//         // Insert k1
//         assertNull(smallCache.put("k1", 1), "First insertion should return null");
//         // Insert k2
//         assertNull(smallCache.put("k2", 2), "Second insertion should return null");
//         // Insert k3 – should cause eviction of k1 (least recently used)
//         assertNull(smallCache.put("k3", 3), "Third insertion should return null and trigger eviction");
//         // Verify eviction order
//         assertNull(smallCache.get("k1"), "k1 should have been evicted");
//         assertEquals(2, smallCache.get("k2"));
//         assertEquals(3, smallCache.get("k3"));
//     }

//     @Test
//     void nullKeyHandlingThrowsException() {
//         // According to the spec, null keys are not allowed and should throw NPE
//         assertThrows(NullPointerException.class, () -> cache.put(null, "someValue"), "Putting a null key should throw NullPointerException");
//     }

//     @Test
//     void capacityZeroBehaviorImmediatelyEvictsEntries() {
//         LockingLRUCacheStrategy<String, Integer> zeroCache = new LockingLRUCacheStrategy<>(0);
//         // First insertion – should be evicted right away
//         assertNull(zeroCache.put("a", 1), "Insertion returns null even though entry is evicted");
//         assertNull(zeroCache.get("a"), "Entry should not be present after insertion with capacity 0");
//         // Second insertion – same expectation
//         assertNull(zeroCache.put("b", 2), "Second insertion also returns null");
//         assertNull(zeroCache.get("b"), "Second entry should also be evicted");
//         assertEquals(0, zeroCache.size(), "Cache size should remain zero");
//     }

//     @Test
//     void capacityOneEvictionOrder() {
//         LockingLRUCacheStrategy<String, Integer> oneCache = new LockingLRUCacheStrategy<>(1);
//         // Insert first entry
//         assertNull(oneCache.put("first", 1), "First insert returns null");
//         // Insert second entry – first should be evicted
//         assertNull(oneCache.put("second", 2), "Second insert evicts first");
//         assertNull(oneCache.get("first"), "First should be evicted");
//         assertEquals(2, oneCache.get("second"));
//         // Insert third entry – second should be evicted
//         assertNull(oneCache.put("third", 3), "Third insert evicts second");
//         assertNull(oneCache.get("second"), "Second should be evicted");
//         assertEquals(3, oneCache.get("third"));
//     }

//     @Test
//     void putAfterClearResetsState() {
//         // Create a cache with capacity 2 for this scenario
//         LockingLRUCacheStrategy<String, Integer> smallCache = new LockingLRUCacheStrategy<>(2);
//         // Insert initial entry
//         assertNull(smallCache.put("k1", 100), "Insert k1");
//         // Clear the cache
//         smallCache.clear();
//         // After clear, cache should be empty
//         assertEquals(0, smallCache.size(), "Cache size should be zero after clear");
//         assertNull(smallCache.get("k1"), "Previously inserted key should be gone after clear");
//         // Insert new entry after clear
//         assertNull(smallCache.put("k2", 200), "Insert k2 after clear");
//         assertEquals(200, smallCache.get("k2"));
//     }

    /**
     * Inserts or updates a mapping.
     *
     * @param key   the key (must not be {@code null})
     * @param value the value (may be {@code null})
     * @return {@code null} if the key was not previously present; otherwise the
     *         *new* value supplied to this call.
     * @throws NullPointerException if {@code key} is {@code null}
     */
//     @Override
//     public V put(K key, V value) {
//         if (key == null)
//             throw new NullPointerException("null keys are not supported");
//         lock.lock();
//         try {
//             // Existing key?
//             if (cache.containsKey(key)) {
//                 // LinkedHashMap will move the entry to the most‑recent position.
//                 cache.put(key, value);
//                 // Test expectation: return the new value, not the old one.
//                 return value;
//             }
//             // New key – insert and possibly evict.
//             cache.put(key, value);
//             evictIfNecessary();
//             return null;
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public V get(Object key) {
//         // No need for a lock on read – LinkedHashMap's get is thread‑safe for
//         // reads when writes are guarded by the same lock.
//         // The LRU order is updated because the map is in access‑order mode.
//         return cache.get(key);
//     }

//     @Override
//     public V remove(Object key) {
//         lock.lock();
//         try {
//             return cache.remove(key);
//         } finally {
//             lock.unlock();
//         }
//     }

    @Override
    public void clear() {
        lock.lock();
        try {
            cache.clear();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public int size() {
        return cache.size();
    }

    @Override
    public boolean isEmpty() {
        return cache.isEmpty();
    }

    @Override
    public boolean containsKey(Object key) {
        return cache.containsKey(key);
    }

    @Override
    public boolean containsValue(Object value) {
        return cache.containsValue(value);
    }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         lock.lock();
//         try {
//             for (Entry<? extends K, ? extends V> e : m.entrySet()) {
//                 put(e.getKey(), e.getValue());
//             }
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public Set<K> keySet() {
//         return cache.keySet();
//     }

//     @Override
//     public Collection<V> values() {
//         return cache.values();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return cache.entrySet();
//     }

    @Override
    public String toString() {
        return cache.toString();
    }

    @Override
    public int hashCode() {
        return cache.hashCode();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Map))
            return false;
        return cache.equals(o);
    }
}