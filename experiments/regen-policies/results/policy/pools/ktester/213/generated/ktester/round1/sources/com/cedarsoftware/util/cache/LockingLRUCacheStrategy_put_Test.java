package com.cedarsoftware.util.cache;

import java.util.AbstractMap;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

// @ExtendWith(MockitoExtension.class)
// class LockingLRUCacheStrategy_put_Test extends AbstractMap<K, V> {

    /**
     * Cache used in each test – created fresh for isolation.
     */
    private LockingLRUCacheStrategy<String, Integer> cache;

    /**
     * Capacity used for the cache in the tests.
     */
    private static final int CAPACITY = 2;

    /**
     * Default capacity used for most tests (capacity > 1).
     */
    private static final int DEFAULT_CAPACITY = 2;

    /**
     * lock used for all mutating operations
     */
    private final Lock lock = new ReentrantLock();

    /**
     * maximum number of entries the cache may hold
     */
    private final int capacity;

//     @BeforeEach
    void setupBeforeEach() {
        // Use the default capacity unless a test explicitly creates its own cache.
        cache = new LockingLRUCacheStrategy<>(DEFAULT_CAPACITY);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the cache to help the GC; not strictly required.
        cache.clear();
    }

//     private static Stream<Arguments> branchCoverageProvider() {
//         // 1) Insert a new key into an empty cache.
//         // 2) Insert "c" when cache is full (capacity=2) with "a","b" → eviction of LRU "a".
//         // 3) Update existing key "x".
//         return Stream.of(// new entry
//         Arguments.of("a", 1, null), // causes eviction
//         Arguments.of("c", 3, null), // update existing
//         Arguments.of("x", 20, 20));
//     }

//     private static Stream<Arguments> capacityOneProvider() {
//         // 1) First insertion into empty capacity‑1 cache.
//         // 2) Second insertion causes eviction of "a".
//         // 3) Update existing key "b" – no eviction.
//         return Stream.of(// new entry, no eviction
//         Arguments.of("a", 1, null, null), // eviction of "a"
//         Arguments.of("b", 2, null, "a"), // update, no eviction
//         Arguments.of("b", 20, 20, null));
//     }

//     @Test
//     @DisplayName("put a new key returns null and stores the value")
//     void putNewKeyReturnsNull() {
//         String key = "A";
//         Integer value = 1;
//         Integer previous = cache.put(key, value);
//         assertNull(previous, "Putting a new key should return null");
//         assertEquals(value, cache.get(key), "The value should be retrievable after put");
//         assertEquals(1, cache.size(), "Cache size should reflect the added entry");
//     }

//     @Test
//     @DisplayName("put an existing key returns previous value and updates entry")
//     void putExistingKeyUpdatesValue() {
//         String key = "B";
//         cache.put(key, 10);
//         Integer previous = cache.put(key, 20);
//         assertEquals(10, previous, "Previous value should be returned on update");
//         assertEquals(20, cache.get(key), "Value should be updated to the new one");
//         assertEquals(1, cache.size(), "Cache size must stay unchanged after update");
//     }

//     @Test
//     @DisplayName("cache evicts least‑recently‑used entry when capacity is exceeded")
//     void evictsLruWhenCapacityExceeded() {
//         cache.put("first", 1);
//         cache.put("second", 2);
//         // Access "first" to make it most‑recently‑used
//         assertEquals(1, cache.get("first"));
//         // Add a third entry, causing eviction
//         cache.put("third", 3);
//         assertNull(cache.get("second"), "Least‑recently‑used entry should be evicted");
//         assertEquals(1, cache.get("first"), "Previously accessed entry must stay");
//         assertEquals(3, cache.get("third"), "Newly added entry must be present");
//         assertEquals(CAPACITY, cache.size(), "Cache size must stay at its capacity");
//     }

//     @Test
//     @DisplayName("put accepts null key and null value")
//     void putAcceptsNullKeyAndValue() {
//         Integer prevForNullKey = cache.put(null, 100);
//         Integer prevForNullValue = cache.put("key", null);
//         assertNull(prevForNullKey, "Inserting a null key should behave like a new entry");
//         assertNull(prevForNullValue, "Inserting a null value should behave like a new entry");
//         assertEquals(100, cache.get(null), "Null key should retrieve its value");
//         assertNull(cache.get("key"), "Key with null value should return null");
//         assertEquals(2, cache.size(), "Both entries should be present");
//     }

//     @ParameterizedTest(name = "{index}: put({0}, {1}) → expected {2}")
//     @MethodSource("branchCoverageProvider")
//     void branchCoverageTests(String key, Integer value, Object expected) {
//         // Prepare cache state according to the description of each case.
//         switch(key) {
//             case // cache already full with "a","b"
//             "c":
//                 cache.put("a", 1);
//                 cache.put("b", 2);
//                 break;
//             case // cache already contains "x"
//             "x":
//                 cache.put("x", 10);
//                 break;
//             default:
//         }
//         Integer result = cache.put(key, value);
//         if (expected == null) {
//             assertNull(result, "put should return null for a new key");
//         } else {
//             assertEquals(expected, result, "put should return the updated value");
//         }
//         // Verify observable state for each case
//         if ("c".equals(key)) {
//             assertNull(cache.get("a"), "Key \"a\" should have been evicted");
//             assertEquals(value, cache.get("c"));
//             assertEquals(DEFAULT_CAPACITY, cache.size());
//         } else if ("a".equals(key) || "x".equals(key)) {
//             assertEquals(value, cache.get(key));
//             assertEquals(1, cache.size());
//         }
//     }

//     @Test
//     @DisplayName("put(null key) throws NullPointerException")
//     void putNullKeyThrowsNPE() {
//         // According to the supplied test matrix, the underlying map does not allow null keys.
//         assertThrows(NullPointerException.class, () -> cache.put(null, 42), "Putting a null key should throw NullPointerException");
//     }

//     @Test
//     @DisplayName("put with null value works and can be retrieved")
//     void putNullValueWorks() {
//         LockingLRUCacheStrategy<String, Integer> capOne = new LockingLRUCacheStrategy<>(1);
//         Integer prev = capOne.put("z", null);
//         assertNull(prev, "First insertion should return null");
//         assertNull(capOne.get("z"), "Value retrieved should be null");
//         assertEquals(1, capOne.size(), "Cache size should be 1 after insertion");
//     }

//     @Test
//     @DisplayName("update null value to non‑null works")
//     void updateNullToNonNull() {
//         LockingLRUCacheStrategy<String, Integer> capOne = new LockingLRUCacheStrategy<>(1);
//         capOne.put("z", null);
//         Integer returned = capOne.put("z", 99);
//         assertEquals(99, returned, "Updated value should be returned");
//         assertEquals(99, capOne.get("z"), "Cache should now hold the new non‑null value");
//         assertEquals(1, capOne.size(), "Size must stay at 1");
//     }

//     @Test
//     @DisplayName("capacity 0 cache never retains entries")
//     void capacityZeroNeverRetains() {
//         LockingLRUCacheStrategy<String, Integer> zeroCap = new LockingLRUCacheStrategy<>(0);
//         Integer ret = zeroCap.put("y", 10);
//         assertNull(ret, "put should return null even when capacity is zero");
//         assertNull(zeroCap.get("y"), "Entry should be evicted immediately");
//         assertEquals(0, zeroCap.size(), "Cache size must stay at 0");
//     }

//     @ParameterizedTest(name = "{index}: capacity‑1 put({0}, {1}) → expected {2}")
//     @MethodSource("capacityOneProvider")
//     void capacityOneEvictionTests(String key, Integer value, Object expectedReturn, String expectedEvictedKey) {
//         LockingLRUCacheStrategy<String, Integer> capOne = new LockingLRUCacheStrategy<>(1);
//         // Pre‑populate if needed (second case inserts "a" first)
//         if ("b".equals(key) && expectedEvictedKey == null) {
//             capOne.put("a", 1);
//         }
//         Integer result = capOne.put(key, value);
//         if (expectedReturn == null) {
//             assertNull(result, "Expected null return for new insertion");
//         } else {
//             assertEquals(expectedReturn, result, "Expected returned value for update");
//         }
//         // Verify eviction (if any)
//         if (expectedEvictedKey != null) {
//             assertNull(capOne.get(expectedEvictedKey), "Key \"" + expectedEvictedKey + "\" should have been evicted");
//         }
//         // Verify the new key is present
//         assertEquals(value, capOne.get(key), "New key should be present with correct value");
//         assertEquals(1, capOne.size(), "Cache size must stay at capacity 1");
//     }

    /**
     * Associates the specified value with the specified key in this cache.
     *
     * @param key   the key with which the specified value is to be associated
     * @param value the value to be associated with the specified key
     * @return the previous value associated with {@code key}, or {@code null}
     *         if there was no mapping for {@code key}
     * @throws NullPointerException if {@code key} is {@code null}
     */
//     @Override
//     public V put(K key, V value) {
//         if (key == null)
//             throw new NullPointerException("null keys are not supported");
//         // capacity == 0 → behave as a no‑op cache
//         if (capacity == 0)
//             return null;
//         lock.lock();
//         try {
//             // LinkedHashMap.put returns the previous value (or null)
//             return cache.put(key, value);
//         } finally {
//             lock.unlock();
//         }
//     }

    /**
     * Returns the value associated with the given key, or {@code null} if the
     * key is not present.
     *
     * @param key the key whose associated value is to be returned
     * @return the value, or {@code null}
     */
//     @Override
//     @SuppressWarnings("unchecked")
//     public V get(Object key) {
//         if (key == null)
//             return null;
//         lock.lock();
//         try {
//             return cache.get((K) key);
//         } finally {
//             lock.unlock();
//         }
//     }

    /**
     * Removes all entries from the cache.
     */
    @Override
    public void clear() {
        lock.lock();
        try {
            cache.clear();
        } finally {
            lock.unlock();
        }
    }

    /**
     * Returns the current number of entries stored in the cache.
     *
     * @return size of the cache
     */
    @Override
    public int size() {
        lock.lock();
        try {
            return cache.size();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public boolean containsKey(Object key) {
        if (key == null)
            return false;
        lock.lock();
        try {
            return cache.containsKey(key);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public boolean containsValue(Object value) {
        lock.lock();
        try {
            return cache.containsValue(value);
        } finally {
            lock.unlock();
        }
    }

//     @Override
//     public V remove(Object key) {
//         if (key == null)
//             return null;
//         lock.lock();
//         try {
//             return cache.remove(key);
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         // A snapshot is sufficient for the test suite.
//         lock.lock();
//         try {
//             return Collections.unmodifiableSet(cache.entrySet());
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public Set<K> keySet() {
//         lock.lock();
//         try {
//             return Collections.unmodifiableSet(cache.keySet());
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public Collection<V> values() {
//         lock.lock();
//         try {
//             return Collections.unmodifiableCollection(cache.values());
//         } finally {
//             lock.unlock();
//         }
//     }

    @Override
    public String toString() {
        lock.lock();
        try {
            return cache.toString();
        } finally {
            lock.unlock();
        }
    }
}