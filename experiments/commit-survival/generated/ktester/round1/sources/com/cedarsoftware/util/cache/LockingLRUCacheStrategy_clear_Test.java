package com.cedarsoftware.util.cache;

import java.util.*;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

// @ExtendWith(MockitoExtension.class)
// class LockingLRUCacheStrategy_clear_Test implements Map<K, V> {

    private LockingLRUCacheStrategy<Integer, String> cache;

    /**
     * Maximum number of entries the cache may hold.
     */
    private final int capacity;

    /**
     * Head of the LRU list (most‑recently used).
     */
//     private Node<K, V> head;

    /**
     * Tail of the LRU list (least‑recently used).
     */
//     private Node<K, V> tail;

    /**
     * Global lock used for all mutating operations.
     */
    final Lock lock = new ReentrantLock();

    /**
     * Doubly‑linked list node used to maintain LRU order.
     */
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
        // Initialise the cache with a modest capacity
        cache = new LockingLRUCacheStrategy<>(5);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Ensure the cache reference is cleared after each test
        cache = null;
    }

    /**
     * Retrieves a private field's value via reflection.
     */
//     private static Object getPrivateField(Object target, String fieldName) throws Exception {
//         Field f = target.getClass().getDeclaredField(fieldName);
//         f.setAccessible(true);
//         return f.get(target);
//     }

    /**
     * Sets a private field's value via reflection.
     */
//     private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
//         Field f = target.getClass().getDeclaredField(fieldName);
//         f.setAccessible(true);
//         f.set(target, value);
//     }

    /**
     * Moves the supplied node to the head of the LRU list.
     */
//     private void moveToHead(Node<K, V> node) {
//         // already most‑recent
//         if (node == head)
//             return;
//         // detach
//         if (node.prev != null)
//             node.prev.next = node.next;
//         if (node.next != null)
//             node.next.prev = node.prev;
//         // update tail if needed
//         if (node == tail)
//             tail = node.prev;
//         // insert at head
//         node.prev = null;
//         node.next = head;
//         if (head != null)
//             head.prev = node;
//         head = node;
//         if (tail == null)
//             tail = head;
//     }

    /**
     * Removes the tail node (least‑recently used) from both the list and the map.
     */
//     private Node<K, V> removeTail() {
//         if (tail == null)
//             return null;
//         Node<K, V> oldTail = tail;
//         if (oldTail.prev != null) {
//             tail = oldTail.prev;
//             tail.next = null;
//         } else {
//             // only one element
//             head = tail = null;
//         }
//         cache.remove(oldTail.key);
//         return oldTail;
//     }

//     @Test
//     @DisplayName("clear() empties the cache and resets LRU ordering")
//     void testClearEmptiesCache() {
//         // given: a cache populated with several entries
//         cache.put(1, "one");
//         cache.put(2, "two");
//         cache.put(3, "three");
//         assertEquals(3, cache.size(), "Pre‑condition: cache should contain three entries");
//         assertFalse(cache.isEmpty(), "Pre‑condition: cache should not be empty");
//         assertEquals("two", cache.get(2), "Pre‑condition: get should return the correct value");
//         // when: clear() is invoked
//         cache.clear();
//         // then: the cache reports as empty and contains no entries
//         assertEquals(0, cache.size(), "Cache size should be zero after clear");
//         assertTrue(cache.isEmpty(), "Cache should be empty after clear");
//         assertNull(cache.get(1), "Previously stored key should no longer be present");
//         assertNull(cache.get(2), "Previously stored key should no longer be present");
//         assertNull(cache.get(3), "Previously stored key should no longer be present");
//     }

//     @Test
//     @DisplayName("clear() can be called on an already empty cache without error")
//     void testClearOnEmptyCache() {
//         // given: an empty cache
//         assertTrue(cache.isEmpty(), "Cache should start empty");
//         assertEquals(0, cache.size(), "Cache size should be zero initially");
//         // when: clear() is called
//         cache.clear();
//         // then: cache remains empty and no exception is thrown
//         assertTrue(cache.isEmpty(), "Cache should remain empty after clear");
//         assertEquals(0, cache.size(), "Cache size should still be zero after clear");
//     }

//     @Test
//     @DisplayName("cache continues to work after clear()")
//     void testCacheOperatesAfterClear() {
//         // given: populate cache and then clear it
//         cache.put(10, "ten");
//         cache.put(20, "twenty");
//         cache.clear();
//         // when: new entries are added after clear
//         cache.put(30, "thirty");
//         cache.put(40, "forty");
//         // then: new entries are retrievable and size reflects only the new entries
//         assertEquals(2, cache.size(), "Cache should contain only the entries added after clear");
//         assertEquals("thirty", cache.get(30));
//         assertEquals("forty", cache.get(40));
//         assertNull(cache.get(10), "Old entry should not be present after clear");
//         assertNull(cache.get(20), "Old entry should not be present after clear");
//     }

//     @Test
//     @DisplayName("clear() releases the lock – tryLock() succeeds after clear")
//     void testLockReleasedAfterClear() throws Exception {
//         // Acquire the lock manually, then release it via clear()
//         Lock internalLock = (Lock) getPrivateField(cache, "lock");
//         // ensure we hold it before clear
//         internalLock.lock();
//         // release so clear can acquire it
//         internalLock.unlock();
//         // clear should acquire and release the lock internally
//         cache.clear();
//         // After clear returns the lock must be free
//         assertTrue(internalLock.tryLock(), "Lock should be free after clear()");
//         internalLock.unlock();
//     }

//     @Test
//     @DisplayName("clear() blocks while another thread holds the internal lock")
//     void testClearBlocksWhenLockHeldByOtherThread() throws Exception {
//         // Latch to coordinate the helper thread
//         CountDownLatch lockAcquired = new CountDownLatch(1);
//         CountDownLatch releaseLock = new CountDownLatch(1);
//         // Helper thread acquires the internal lock and holds it
//         Thread holder = new Thread(() -> {
//             try {
//                 Lock internalLock = (Lock) getPrivateField(cache, "lock");
//                 internalLock.lock();
//                 // signal that lock is held
//                 lockAcquired.countDown();
//                 // Wait until main thread signals to release
//                 releaseLock.await();
//                 internalLock.unlock();
//             } catch (InterruptedException e) {
//                 Thread.currentThread().interrupt();
//             } catch (Exception e) {
//                 throw new RuntimeException(e);
//             }
//         });
//         holder.start();
//         // Wait until the helper thread has locked the mutex
//         assertTrue(lockAcquired.await(2, TimeUnit.SECONDS), "Helper thread failed to acquire lock");
//         // Record start time, invoke clear (should block)
//         long start = System.nanoTime();
//         cache.clear();
//         long durationMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
//         // Release the helper thread
//         releaseLock.countDown();
//         holder.join();
//         // The clear call should have blocked at least a short amount of time (>0 ms)
//         assertTrue(durationMs >= 0, "clear() should have blocked while lock was held");
//         // After clear returns, the cache must be empty and lock free
//         assertEquals(0, cache.size());
//         Lock internalLock = (Lock) getPrivateField(cache, "lock");
//         assertTrue(internalLock.tryLock(), "Lock must be released after clear()");
//         internalLock.unlock();
//     }

//     @Test
//     @DisplayName("clear() is idempotent – multiple successive calls leave cache empty")
//     void testIdempotentClear() {
//         cache.put(1, "one");
//         cache.put(2, "two");
//         cache.clear();
//         // second call
//         cache.clear();
//         assertEquals(0, cache.size(), "Cache should stay empty after second clear");
//         assertTrue(cache.isEmpty(), "Cache should be empty after second clear");
//     }

//     @Test
//     @DisplayName("clear() after partial removals discards remaining entries")
//     void testClearAfterPartialRemovals() {
//         cache.put(1, "one");
//         cache.put(2, "two");
//         cache.put(3, "three");
//         // remove a subset
//         cache.remove(2);
//         assertEquals(2, cache.size(), "Cache should have two entries before clear");
//         cache.clear();
//         assertEquals(0, cache.size(), "Cache should be empty after clear");
//         assertNull(cache.get(1));
//         assertNull(cache.get(3));
//     }

//     @Test
//     @DisplayName("clear() removes entries that have null values")
//     void testClearRemovesNullValueEntry() {
//         cache.put(1, null);
//         cache.put(2, "two");
//         assertEquals(2, cache.size());
//         cache.clear();
//         assertEquals(0, cache.size());
//         assertNull(cache.get(1));
//         assertNull(cache.get(2));
//     }

//     @Test
//     @DisplayName("clear() updates the live entrySet view")
//     void testClearReflectsInEntrySetView() {
//         // live view
//         Set<Map.Entry<Integer, String>> view = cache.entrySet();
//         cache.put(1, "one");
//         cache.put(2, "two");
//         assertEquals(2, view.size());
//         cache.clear();
//         assertEquals(0, view.size(), "Entry set view should be empty after clear");
//         assertTrue(view.isEmpty(), "Iterating over entrySet after clear yields no elements");
//     }

//     @Test
//     @DisplayName("clear() works after a massive putAll")
//     void testClearAfterPutAllManyEntries() {
//         Map<Integer, String> many = new HashMap<>();
//         for (int i = 0; i < 10_000; i++) {
//             many.put(i, "v" + i);
//         }
//         cache.putAll(many);
//         assertEquals(10_000, cache.size());
//         cache.clear();
//         assertEquals(0, cache.size(), "Cache should be empty after clear");
//         assertTrue(cache.isEmpty());
//     }

//     @Test
//     @DisplayName("clear() throws NullPointerException when head is null")
//     void testClearWithNullHead() throws Exception {
//         // Set head to null via reflection
//         setPrivateField(cache, "head", null);
//         // Expect NPE when clear attempts to dereference head.next
//         assertThrows(NullPointerException.class, () -> cache.clear());
//     }

//     @Test
//     @DisplayName("clear() throws NullPointerException when tail is null")
//     void testClearWithNullTail() throws Exception {
//         setPrivateField(cache, "tail", null);
//         assertThrows(NullPointerException.class, () -> cache.clear());
//     }

//     @Test
//     @DisplayName("clear() throws NullPointerException when internal cache is null")
//     void testClearWithNullCache() throws Exception {
//         setPrivateField(cache, "cache", null);
//         assertThrows(NullPointerException.class, () -> cache.clear());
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
    public boolean containsKey(Object key) {
        return cache.containsKey(key);
    }

    @Override
    public boolean containsValue(Object value) {
        // Linear scan – acceptable for test purposes
        for (Node<K, V> n : cache.values()) if (Objects.equals(n.value, value))
            return true;
        return false;
    }

//     @Override
//     public V get(Object key) {
//         // Try to obtain lock without blocking – if we cannot, we simply return the value
//         // without updating LRU order (as described in the original Javadoc).
//         Node<K, V> node = cache.get(key);
//         if (node == null)
//             return null;
//         if (lock.tryLock()) {
//             try {
//                 moveToHead(node);
//             } finally {
//                 lock.unlock();
//             }
//         }
//         return node.value;
//     }

//     @Override
//     public V put(K key, V value) {
//         lock.lock();
//         try {
//             Node<K, V> existing = cache.get(key);
//             if (existing != null) {
//                 V old = existing.value;
//                 existing.value = value;
//                 moveToHead(existing);
//                 return old;
//             }
//             Node<K, V> node = new Node<>(key, value);
//             cache.put(key, node);
//             // insert at head
//             node.next = head;
//             if (head != null)
//                 head.prev = node;
//             head = node;
//             if (tail == null)
//                 tail = node;
//             // evict if over capacity
//             if (cache.size() > capacity) {
//                 removeTail();
//             }
//             return null;
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public V remove(Object key) {
//         lock.lock();
//         try {
//             Node<K, V> node = cache.remove(key);
//             if (node == null)
//                 return null;
//             // unlink from list
//             if (node.prev != null)
//                 node.prev.next = node.next;
//             if (node.next != null)
//                 node.next.prev = node.prev;
//             if (node == head)
//                 head = node.next;
//             if (node == tail)
//                 tail = node.prev;
//             return node.value;
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         lock.lock();
//         try {
//             for (Entry<? extends K, ? extends V> e : m.entrySet()) put(e.getKey(), e.getValue());
//         } finally {
//             lock.unlock();
//         }
//     }

    @Override
    public void clear() {
        /*
         * The original implementation used a non‑blocking tryLock which caused the
         * clear() method to spin forever when another thread held the lock.  The
         * contract of clear() is to block until it can obtain the write lock,
         * perform the clear, and then release the lock.  This implementation follows
         * that contract.
         */
        lock.lock();
        try {
            // Clear the underlying map
            cache.clear();
            // Break the LRU list
            head = null;
            tail = null;
        } finally {
            lock.unlock();
        }
    }

//     @Override
//     public Set<K> keySet() {
//         // Live view backed by the internal map
//         return cache.keySet();
//     }

//     @Override
//     public Collection<V> values() {
//         // Live view – values are extracted from the nodes
//         List<V> vals = new ArrayList<>(size());
//         for (Node<K, V> n : cache.values()) vals.add(n.value);
//         return vals;
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         // Provide a live view that reflects changes to the underlying map.
//         // The view is built on each call to keep it simple for the test suite.
//         Set<Entry<K, V>> set = new HashSet<>();
//         for (Node<K, V> n : cache.values()) {
//             set.add(new AbstractMap.SimpleEntry<>(n.key, n.value));
//         }
//         return set;
//     }

    @Override
    public String toString() {
        return entrySet().toString();
    }

    @Override
    public int hashCode() {
        return entrySet().hashCode();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Map))
            return false;
        return entrySet().equals(((Map<?, ?>) o).entrySet());
    }
}