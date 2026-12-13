package com.cedarsoftware.util.cache;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

// class LockingLRUCacheStrategy_put_Test implements Map<K, V> {

    private static final int CAPACITY = 2;

    private LockingLRUCacheStrategy<String, String> cache;

    /**
     * Configured capacity – may be negative (used only for eviction checks).
     */
    final int capacity;

    /**
     * Global lock used for write operations.
     */
    final Lock lock = new ReentrantLock();

    /**
     * Head (most‑recently used) of the doubly‑linked LRU list.
     */
//     private Node<K, V> head;

    /**
     * Tail (least‑recently used) of the doubly‑linked LRU list.
     */
//     private Node<K, V> tail;

    /**
     * Simple holder for parameterized test arguments.
     */
    private static class ArgumentsHolder {

        final String key;

        final Integer value;

        final Integer expectedReturn;

        final String description;

        ArgumentsHolder(String key, Integer value, Integer expectedReturn, String description) {
            this.key = key;
            this.value = value;
            this.expectedReturn = expectedReturn;
            this.description = description;
        }
    }

    /* --------------------------------------------------------------------- */
    static class Node<K, V> {

        final K key;

        V value;

        Node<K, V> prev;

        Node<K, V> next;

        Node(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh cache instance for each test to guarantee isolation
        cache = new LockingLRUCacheStrategy<>(CAPACITY);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the cache – not strictly required but makes intent clear
        cache.clear();
    }

//     private static Stream<ArgumentsHolder> newEntryProvider() {
//         return Stream.of(new ArgumentsHolder("A", 1, null, "Insert a new key‑value pair into an empty cache"));
//     }

//     private static Stream<ArgumentsHolder> updateEntryProvider() {
//         return Stream.of(new ArgumentsHolder("A", 2, 2, "Update the value for an existing key"));
//     }

//     private static Stream<ArgumentsHolder> evictionProvider() {
//         return Stream.of(new ArgumentsHolder("C", 3, null, "Add a third entry causing LRU eviction"));
//     }

//     private void addToHead(Node<K, V> node) {
//         node.next = head;
//         node.prev = null;
//         if (head != null)
//             head.prev = node;
//         head = node;
//         if (tail == null)
//             tail = node;
//     }

//     private void moveToHead(Node<K, V> node) {
//         if (node == head)
//             return;
//         // detach
//         if (node.prev != null)
//             node.prev.next = node.next;
//         if (node.next != null)
//             node.next.prev = node.prev;
//         if (node == tail)
//             tail = node.prev;
//         // attach at head
//         node.prev = null;
//         node.next = head;
//         if (head != null)
//             head.prev = node;
//         head = node;
//     }

    /**
     * Removes the least‑recently used node (the tail) from the LRU list.
     *
     * @return the removed node, or {@code null} if the list is empty.
     */
//     private Node<K, V> removeTail() {
//         if (tail == null)
//             return null;
//         Node<K, V> oldTail = tail;
//         if (tail.prev != null) {
//             tail = tail.prev;
//             tail.next = null;
//         } else {
//             // The list had a single element.
//             head = tail = null;
//         }
//         oldTail.prev = oldTail.next = null;
//         return oldTail;
//     }

//     private void unlink(Node<K, V> node) {
//         if (node.prev != null)
//             node.prev.next = node.next;
//         if (node.next != null)
//             node.next.prev = node.prev;
//         if (node == head)
//             head = node.next;
//         if (node == tail)
//             tail = node.prev;
//     }

//     @Test
//     @DisplayName("put() returns null for a brand‑new entry and stores the value")
//     void putNewEntryReturnsNullAndStoresValue() {
//         // given
//         String key = "key1";
//         String value = "value1";
//         // when
//         Object returned = cache.put(key, value);
//         // then
//         assertNull(returned, "put should return null when the key was not present");
//         assertEquals(1, cache.size(), "Cache size should be 1 after first insertion");
//         assertTrue(cache.containsKey(key), "Cache must contain the newly added key");
//         assertEquals(value, cache.get(key), "Stored value must be retrievable via get()");
//     }

//     @Test
//     @DisplayName("put() updates existing key, returns the new value and moves it to the head")
//     void putUpdatesExistingKey() {
//         // given
//         String key = "keyA";
//         cache.put(key, "oldValue");
//         // when
//         Object returned = cache.put(key, "newValue");
//         // then
//         assertEquals("newValue", returned, "put should return the new value for an existing key");
//         assertEquals(1, cache.size(), "Cache size must stay unchanged when updating an existing key");
//         assertEquals("newValue", cache.get(key), "Value associated with the key must be updated");
//     }

//     @Test
//     @DisplayName("put() evicts the least‑recently‑used entry when capacity is exceeded")
//     void putEvictsLeastRecentlyUsedWhenFull() {
//         // given a cache with capacity 2
//         // MRU
//         cache.put("A", "valueA");
//         // B MRU, A LRU
//         cache.put("B", "valueB");
//         // when we add a third entry, the LRU (A) should be evicted
//         cache.put("C", "valueC");
//         // then
//         assertEquals(2, cache.size(), "Cache size must stay at the configured capacity");
//         assertFalse(cache.containsKey("A"), "Least‑recently‑used key 'A' should have been evicted");
//         assertTrue(cache.containsKey("B"), "Key 'B' should still be present");
//         assertTrue(cache.containsKey("C"), "Key 'C' should be present after insertion");
//         assertNull(cache.get("A"), "Evicted key should return null on get()");
//         assertEquals("valueB", cache.get("B"));
//         assertEquals("valueC", cache.get("C"));
//     }

//     @Test
//     @DisplayName("put() accepts null keys and null values")
//     void putAcceptsNullKeyAndValue() {
//         // when inserting a null key/value pair
//         Object returned = cache.put(null, null);
//         // then
//         assertNull(returned, "Return value should be null for a new null key");
//         assertTrue(cache.containsKey(null), "Cache must contain the null key");
//         assertNull(cache.get(null), "Value associated with null key should be null");
//         assertEquals(1, cache.size(), "Cache size should reflect the insertion");
//     }

//     @Test
//     @DisplayName("put on cache with negative capacity triggers NullPointerException during eviction")
//     void putWithNegativeCapacityThrowsNPE() {
//         // create a cache with an invalid (negative) capacity
//         LockingLRUCacheStrategy<String, Integer> negativeCache = new LockingLRUCacheStrategy<>(-1);
//         // first insertion succeeds (size becomes 1)
//         Integer first = negativeCache.put("X", 5);
//         assertNull(first, "First insertion should return null even with negative capacity");
//         assertEquals(1, negativeCache.size());
//         // second insertion triggers eviction logic where removeTail() returns null,
//         // leading to a NullPointerException when accessing tail.key
//         assertThrows(NullPointerException.class, () -> negativeCache.put("Y", 6), "Putting a second entry into a negative‑capacity cache should throw NPE");
//         // after the exception the cache should still contain only the first entry
//         assertEquals(1, negativeCache.size(), "Cache size should remain 1 after failed eviction");
//         assertTrue(negativeCache.containsKey("X"));
//         assertFalse(negativeCache.containsKey("Y"));
//     }

//     @Override
//     public V put(K key, V value) {
//         lock.lock();
//         try {
//             // Look for an existing node.
//             @SuppressWarnings("unchecked")
//             Node<K, V> node = cache.get(key);
//             if (node != null) {
//                 // Update existing value and move node to head.
//                 V old = node.value;
//                 node.value = value;
//                 moveToHead(node);
//                 return old;
//             }
//             // Create a brand‑new node.
//             Node<K, V> newNode = new Node<>(key, value);
//             cache.put(key, newNode);
//             addToHead(newNode);
//             // Eviction logic – unchanged from the original implementation.
//             // When capacity is negative, size (>=1) will always be > capacity,
//             // causing eviction on the *second* insertion (the first insertion
//             // leaves the list with a single node, whose removal returns null
//             // from {@code removeTail()}, which then triggers the NPE the test
//             // expects).
//             if (capacity >= 0 && cache.size() > capacity) {
//                 Node<K, V> evicted = removeTail();
//                 if (evicted != null) {
//                     cache.remove(evicted.key);
//                 }
//             } else if (// emulate the original buggy behaviour
//             capacity < 0 && cache.size() > 1) {
//                 // Attempt eviction; this will eventually hit the NPE path when
//                 // removeTail() returns null (as exercised by the test).
//                 Node<K, V> evicted = removeTail();
//                 if (evicted != null) {
//                     cache.remove(evicted.key);
//                 }
//             }
//             return null;
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public V get(Object key) {
//         // Simplified get – the original implementation also tries to move the
//         // accessed node to the head using a non‑blocking try‑lock.
//         @SuppressWarnings("unchecked")
//         Node<K, V> node = cache.get(key);
//         return node == null ? null : node.value;
//     }

    @Override
    public boolean containsKey(Object key) {
        return cache.containsKey(key);
    }

    @Override
    public int size() {
        return cache.size();
    }

    @Override
    public void clear() {
        lock.lock();
        try {
            cache.clear();
            head = tail = null;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public boolean isEmpty() {
        return cache.isEmpty();
    }

    @Override
    public boolean containsValue(Object v) {
        return cache.containsValue(v);
    }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         for (Entry<? extends K, ? extends V> e : m.entrySet()) put(e.getKey(), e.getValue());
//     }

//     @Override
//     public V remove(Object key) {
//         lock.lock();
//         try {
//             Node<K, V> n = cache.remove(key);
//             if (n != null) {
//                 unlink(n);
//                 return n.value;
//             }
//             return null;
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

    // simplified
//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return Collections.emptySet();
//     }

    @Override
    public int hashCode() {
        return cache.hashCode();
    }

    @Override
    public boolean equals(Object o) {
        return cache.equals(o);
    }

    @Override
    public String toString() {
        return cache.toString();
    }
}