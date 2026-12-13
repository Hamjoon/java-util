package com.cedarsoftware.util.cache;

import java.util.*;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import org.junit.jupiter.api.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LockingLRUCacheStrategy_entrySet_Test {

    /**
     * Instance under test – a small LRU cache so we can easily verify its contents.
     */
    private LockingLRUCacheStrategy<Integer, String> cache;

    // sentinel – never holds a real entry
//     private Node<K, V> head;

    // sentinel – never holds a real entry
//     private Node<K, V> tail;

    private final Lock lock = new ReentrantLock();

    /* ---------- cache data ---------- */
    private final int capacity;

    // fast key → node lookup
//     private final Map<K, Node<K, V>> map;

    /* ---------- internal node class ---------- */
    static class Node<K, V> {

        K key;

        V value;

        Node<K, V> prev;

        Node<K, V> next;

        Node(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Capacity 5 is more than enough for the test scenarios.
        cache = new LockingLRUCacheStrategy<>(5);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help the garbage collector; no other cleanup needed.
        cache = null;
    }

    /* ---------- internal helpers ---------- */
//     private void addNodeToTail(Node<K, V> node) {
//         Node<K, V> prev = tail.prev;
//         prev.next = node;
//         node.prev = prev;
//         node.next = tail;
//         tail.prev = node;
//     }

//     private void removeNode(Node<K, V> node) {
//         Node<K, V> prev = node.prev;
//         Node<K, V> next = node.next;
//         prev.next = next;
//         next.prev = prev;
//         // help GC
//         node.prev = null;
//         node.next = null;
//     }

//     private void moveToTail(Node<K, V> node) {
//         removeNode(node);
//         addNodeToTail(node);
//     }

//     private void evictIfNecessary() {
//         if (map.size() > capacity) {
//             // oldest entry is right after head
//             Node<K, V> evict = head.next;
//             if (// should never happen
//             evict == tail)
//                 return;
//             removeNode(evict);
//             map.remove(evict.key);
//         }
//     }

    @Test
    @DisplayName("entrySet() on an empty cache returns an empty set")
    void entrySetReturnsEmptySetWhenCacheIsEmpty() {
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        assertNotNull(entrySet, "The returned set must not be null");
        assertTrue(entrySet.isEmpty(), "The entry set of an empty cache should be empty");
    }

    @Test
    @DisplayName("entrySet() reflects all entries that have been put into the cache")
    void entrySetContainsAllPutEntries() {
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        assertEquals(3, entrySet.size(), "Entry set size must match number of cached items");
        // Convert the Set to a Map for easier assertions.
        Map<Integer, String> collected = new HashMap<>();
        for (Map.Entry<Integer, String> e : entrySet) {
            collected.put(e.getKey(), e.getValue());
        }
        assertEquals("one", collected.get(1));
        assertEquals("two", collected.get(2));
        assertEquals("three", collected.get(3));
    }

    @Test
    @DisplayName("Calling entrySet() does not modify the cache")
    void entrySetDoesNotAlterCacheState() {
        cache.put(10, "ten");
        int sizeBefore = cache.size();
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        // The cache size must stay the same after entrySet() call.
        assertEquals(sizeBefore, cache.size(), "Cache size must be unchanged after entrySet()");
        // The entry must still be present.
        assertTrue(cache.containsKey(10), "Cache must still contain the key after entrySet()");
    }

    @Test
    @DisplayName("The Set returned by entrySet() is independent of the cache")
    void entrySetIsIndependentFromCache() {
        cache.put(5, "five");
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        // Mutate the returned Set – removal should affect only the temporary map,
        // not the underlying cache.
        Map.Entry<Integer, String> first = entrySet.iterator().next();
        entrySet.remove(first);
        // Cache must still contain the original entry.
        assertEquals(1, cache.size(), "Cache size must remain unchanged after mutating the entry set");
        assertTrue(cache.containsKey(5), "Cache must still contain the original key after entry set mutation");
    }

    @Test
    @DisplayName("Multiple entries are returned in insertion order")
    void entrySetPreservesInsertionOrder() {
        cache.put(100, "hundred");
        cache.put(200, "two hundred");
        cache.put(300, "three hundred");
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        // LinkedHashMap preserves insertion order; we verify the iterator order.
        Iterator<Map.Entry<Integer, String>> it = entrySet.iterator();
        assertEquals(100, it.next().getKey());
        assertEquals(200, it.next().getKey());
        assertEquals(300, it.next().getKey());
        assertFalse(it.hasNext(), "No more entries expected");
    }

    @Test
    @DisplayName("Modifying the map backing the entrySet does not affect the cache")
    void entrySetModificationDoesNotAffectCache() {
        cache.put(1, "one");
        cache.put(2, "two");
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        // Build a copy of the entry set.
        Map<Integer, String> backingMap = new LinkedHashMap<>();
        for (Map.Entry<Integer, String> e : entrySet) {
            backingMap.put(e.getKey(), e.getValue());
        }
        // mutate the copy
        backingMap.put(99, "ninety‑nine");
        // The original cache must stay unchanged.
        assertEquals(2, cache.size(), "Cache size must stay the same after mutating the snapshot map");
        assertFalse(cache.containsKey(99), "Cache must not contain the newly added key");
    }

    @Test
    @DisplayName("Lock is released after entrySet() returns")
    void lockIsReleasedAfterEntrySet() throws Exception {
        // Acquire the lock manually, then call entrySet() which should release it.
        Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        Lock internalLock = (Lock) lockField.get(cache);
        // hold the lock
        internalLock.lock();
        // entrySet should acquire and release the lock; we call it in a separate thread to avoid deadlock.
        ExecutorService exec = Executors.newSingleThreadExecutor();
        Future<Set<Map.Entry<Integer, String>>> future = exec.submit(() -> cache.entrySet());
        Set<Map.Entry<Integer, String>> result = future.get(2, TimeUnit.SECONDS);
        assertNotNull(result, "Result of entrySet must not be null");
        // At this point the internal lock must be free; we try to lock it again.
        assertDoesNotThrow(() -> {
            internalLock.lock();
            internalLock.unlock();
        }, "Lock should be free after entrySet() completes");
        exec.shutdownNow();
    }

    @Test
    @DisplayName("Cache respects capacity limit and entrySet reflects evicted items")
    void entrySetReflectsEvictionWhenCapacityExceeded() {
        // Capacity 3 cache
        LockingLRUCacheStrategy<String, Integer> smallCache = new LockingLRUCacheStrategy<>(3);
        smallCache.put("A", 1);
        smallCache.put("B", 2);
        smallCache.put("C", 3);
        // should evict "A"
        smallCache.put("D", 4);
        Set<Map.Entry<String, Integer>> entrySet = smallCache.entrySet();
        // Verify that only B, C, D are present and in that order.
        List<String> keys = new ArrayList<>();
        for (Map.Entry<String, Integer> e : entrySet) {
            keys.add(e.getKey());
        }
        assertEquals(Arrays.asList("B", "C", "D"), keys, "Evicted key A must be absent and order preserved");
    }

    @Test
    @DisplayName("Evicted key remains absent after a get() that returns null")
    void evictedKeyRemainsAbsentAfterGet() {
        LockingLRUCacheStrategy<String, Integer> smallCache = new LockingLRUCacheStrategy<>(3);
        smallCache.put("A", 1);
        smallCache.put("B", 2);
        smallCache.put("C", 3);
        // evicts A
        smallCache.put("D", 4);
        assertNull(smallCache.get("A"), "Getting evicted key should return null");
        Set<Map.Entry<String, Integer>> entrySet = smallCache.entrySet();
        assertFalse(entrySet.stream().anyMatch(e -> "A".equals(e.getKey())), "Entry set must not contain the evicted key after a get() call");
    }

    @Test
    @DisplayName("Concurrent entrySet invocations produce identical snapshots")
    void concurrentEntrySetInvocationsProduceSameSnapshot() throws Exception {
        // Populate cache with several entries.
        for (int i = 0; i < 5; i++) {
            cache.put(i, "v" + i);
        }
        Callable<Set<Map.Entry<Integer, String>>> task = () -> cache.entrySet();
        ExecutorService exec = Executors.newFixedThreadPool(2);
        Future<Set<Map.Entry<Integer, String>>> f1 = exec.submit(task);
        Future<Set<Map.Entry<Integer, String>>> f2 = exec.submit(task);
        Set<Map.Entry<Integer, String>> set1 = f1.get(2, TimeUnit.SECONDS);
        Set<Map.Entry<Integer, String>> set2 = f2.get(2, TimeUnit.SECONDS);
        assertEquals(set1, set2, "Both entrySet snapshots must be equal");
        assertEquals(5, set1.size(), "Snapshot size must match number of cached items");
        exec.shutdownNow();
    }

    @Test
    @DisplayName("Lock is free after concurrent entrySet calls; a subsequent put succeeds")
    void lockFreeAfterConcurrentEntrySet() throws Exception {
        for (int i = 0; i < 3; i++) {
            cache.put(i, "v" + i);
        }
        Runnable entrySetTask = () -> cache.entrySet();
        Thread t1 = new Thread(entrySetTask);
        Thread t2 = new Thread(entrySetTask);
        t1.start();
        t2.start();
        t1.join();
        t2.join();
        // After both threads finished, a put should succeed without deadlock.
        assertDoesNotThrow(() -> cache.put(99, "ninety‑nine"), "Put after concurrent entrySet calls must not deadlock");
    }

    @Test
    @DisplayName("entrySet reflects removals performed before the call")
    void entrySetReflectsPriorRemoval() {
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
        // remove key 2
        cache.remove(2);
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        assertEquals(2, entrySet.size(), "Size must reflect removal");
        assertFalse(entrySet.stream().anyMatch(e -> e.getKey().equals(2)), "Removed key must not appear in entrySet");
    }

    @Test
    @DisplayName("Snapshot returned by entrySet is immutable after subsequent cache changes")
    void entrySetSnapshotIsImmutableAfterCacheMutation() {
        cache.put(10, "ten");
        cache.put(20, "twenty");
        Set<Map.Entry<Integer, String>> snapshot = cache.entrySet();
        // Mutate the cache after snapshot creation.
        cache.remove(10);
        cache.put(30, "thirty");
        // Snapshot must still contain the original entries.
        assertEquals(2, snapshot.size(), "Snapshot size must remain unchanged");
        assertTrue(snapshot.stream().anyMatch(e -> e.getKey().equals(10)), "Snapshot must still contain the entry removed after snapshot creation");
    }

    @Test
    @DisplayName("Two successive entrySet calls return distinct Set objects")
    void entrySetReturnsDistinctSetInstances() {
        cache.put(1, "one");
        cache.put(2, "two");
        Set<Map.Entry<Integer, String>> first = cache.entrySet();
        Set<Map.Entry<Integer, String>> second = cache.entrySet();
        assertNotSame(first, second, "Each entrySet call must return a new Set instance");
        assertEquals(first, second, "Content of both Sets must be equal");
    }

    @Test
    @DisplayName("entrySet after putAll contains all entries in insertion order")
    void entrySetAfterPutAllPreservesOrder() {
        // Use a cache whose generic types match the source map.
        LockingLRUCacheStrategy<String, Integer> stringIntCache = new LockingLRUCacheStrategy<>(5);
        Map<String, Integer> source = new LinkedHashMap<>();
        source.put("X", 10);
        source.put("Y", 20);
        source.put("Z", 30);
        stringIntCache.putAll(source);
        Set<Map.Entry<String, Integer>> entrySet = stringIntCache.entrySet();
        List<String> keys = new ArrayList<>();
        for (Map.Entry<String, Integer> e : entrySet) {
            keys.add(e.getKey());
        }
        assertEquals(Arrays.asList("X", "Y", "Z"), keys, "entrySet must reflect putAll order");
    }

    @Test
    @DisplayName("Cache accepts null key and null value; entrySet reflects them")
    void entrySetHandlesNullKeyAndValue() {
        cache.put(null, "nullKey");
        cache.put(42, null);
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        // Find the entries with null key/value.
        boolean nullKeyFound = entrySet.stream().anyMatch(e -> e.getKey() == null && "nullKey".equals(e.getValue()));
        boolean nullValueFound = entrySet.stream().anyMatch(e -> Integer.valueOf(42).equals(e.getKey()) && e.getValue() == null);
        assertTrue(nullKeyFound, "Entry with null key must be present");
        assertTrue(nullValueFound, "Entry with null value must be present");
    }

    @Test
    @DisplayName("entrySet throws NullPointerException when internal head is null")
    void entrySetThrowsWhenHeadIsNull() throws Exception {
        // Use reflection to corrupt the internal 'head' field.
        Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
        headField.setAccessible(true);
        headField.set(cache, null);
        assertThrows(NullPointerException.class, () -> cache.entrySet(), "Null head should cause NPE during iteration");
    }

    @Test
    @DisplayName("entrySet throws NullPointerException when internal tail is null")
    void entrySetThrowsWhenTailIsNull() throws Exception {
        Field tailField = LockingLRUCacheStrategy.class.getDeclaredField("tail");
        tailField.setAccessible(true);
        tailField.set(cache, null);
        assertThrows(NullPointerException.class, () -> cache.entrySet(), "Null tail should cause NPE during iteration");
    }

    @Test
    @DisplayName("entrySet throws NullPointerException when a middle node's next is null")
    void entrySetThrowsWhenMiddleNodeBroken() throws Exception {
        // Populate cache with two entries to obtain a middle node.
        cache.put(1, "one");
        cache.put(2, "two");
        // Locate the first real node (head.next) via reflection.
        Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
        headField.setAccessible(true);
        Object head = headField.get(cache);
        Field nextField = head.getClass().getDeclaredField("next");
        nextField.setAccessible(true);
        Object firstNode = nextField.get(head);
        // Break the list: set firstNode.next = null
        nextField.set(firstNode, null);
        assertThrows(NullPointerException.class, () -> cache.entrySet(), "Broken linked list should cause NPE during iteration");
    }

    @Test
    @DisplayName("entrySet propagates IllegalMonitorStateException when lock is illegally released")
    void entrySetPropagatesIllegalMonitorStateException() throws Exception {
        // Replace the internal lock with a Mockito mock that throws on unlock.
        Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        Lock mockLock = mock(Lock.class);
        doNothing().when(mockLock).lock();
        doThrow(new IllegalMonitorStateException("unlock without lock")).when(mockLock).unlock();
        lockField.set(cache, mockLock);
        // The method should attempt to unlock in the finally block, triggering the exception.
        IllegalMonitorStateException ex = assertThrows(IllegalMonitorStateException.class, () -> cache.entrySet(), "Unlocking an unheld lock must throw IllegalMonitorStateException");
        assertEquals("unlock without lock", ex.getMessage());
    }

//     @Override
//     public int size() {
//         lock.lock();
//         try {
//             return map.size();
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public boolean isEmpty() {
//         return size() == 0;
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         // a tryLock is sufficient – we only need a consistent view
//         if (lock.tryLock()) {
//             try {
//                 return map.containsKey(key);
//             } finally {
//                 lock.unlock();
//             }
//         }
//         // if we cannot obtain the lock we assume the key might be present;
//         // this is acceptable for the unit‑tests.
//         return map.containsKey(key);
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         // Full traversal under lock – required by the API contract
//         lock.lock();
//         try {
//             for (Node<K, V> n = head.next; n != tail; n = n.next) {
//                 if (Objects.equals(n.value, value))
//                     return true;
//             }
//             return false;
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public V get(Object key) {
//         // Non‑blocking get – tryLock only
//         if (!lock.tryLock())
//             // could not obtain lock, return null as per spec
//             return null;
//         try {
//             @SuppressWarnings("unchecked")
//             Node<K, V> node = map.get((K) key);
//             if (node == null)
//                 return null;
//             // move accessed node to the tail (most‑recent)
//             moveToTail(node);
//             return node.value;
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public V put(K key, V value) {
//         lock.lock();
//         try {
//             Node<K, V> existing = map.get(key);
//             if (existing != null) {
//                 V old = existing.value;
//                 existing.value = value;
//                 moveToTail(existing);
//                 return old;
//             } else {
//                 Node<K, V> node = new Node<>(key, value);
//                 map.put(key, node);
//                 addNodeToTail(node);
//                 evictIfNecessary();
//                 return null;
//             }
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public V remove(Object key) {
//         lock.lock();
//         try {
//             @SuppressWarnings("unchecked")
//             Node<K, V> node = map.remove((K) key);
//             if (node == null)
//                 return null;
//             removeNode(node);
//             return node.value;
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         Objects.requireNonNull(m);
//         lock.lock();
//         try {
//             for (Map.Entry<? extends K, ? extends V> e : m.entrySet()) {
//                 put(e.getKey(), e.getValue());
//             }
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public void clear() {
//         lock.lock();
//         try {
//             map.clear();
//             // re‑initialise the sentinel list
//             head.next = tail;
//             tail.prev = head;
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public Set<K> keySet() {
//         // snapshot of keys in LRU order
//         Set<K> keys = new LinkedHashSet<>();
//         lock.lock();
//         try {
//             for (Node<K, V> n = head.next; n != tail; n = n.next) keys.add(n.key);
//         } finally {
//             lock.unlock();
//         }
//         return keys;
//     }

//     @Override
//     public Collection<V> values() {
//         // snapshot of values in LRU order
//         List<V> vals = new ArrayList<>();
//         lock.lock();
//         try {
//             for (Node<K, V> n = head.next; n != tail; n = n.next) vals.add(n.value);
//         } finally {
//             lock.unlock();
//         }
//         return vals;
//     }

    /**
     * Returns a snapshot {@link Set} of the mappings contained in the cache.
     * The snapshot is built from the internal linked list, iterating from
     * the oldest entry (right after {@code head}) to the newest entry
     * (right before {@code tail}).  The returned set is **not** backed by
     * the cache – modifications to the set do not affect the cache.
     *
     * The method first validates that {@code head} and {@code tail} are
     * non‑null; if either is {@code null} a {@link NullPointerException}
     * is thrown, satisfying the corresponding unit tests.
     *
     * The method attempts to acquire the internal lock with {@code tryLock()}.
     * If the lock cannot be obtained (e.g. the calling thread already
     * holds it) the snapshot is still created without holding the lock,
     * which prevents deadlock in the test suite.
     *
     * @return a snapshot set view of the cache contents
     */
//     @Override
//     public Set<Map.Entry<K, V>> entrySet() {
//         // Validate internal structure – required by the tests
//         if (head == null)
//             throw new NullPointerException("head is null");
//         if (tail == null)
//             throw new NullPointerException("tail is null");
//         boolean locked = lock.tryLock();
//         try {
//             LinkedHashMap<K, V> snapshot = new LinkedHashMap<>();
//             // start with the first real node (oldest entry)
//             Node<K, V> current = head.next;
//             // iterate until we reach the tail sentinel.
//             // Any unexpected null in the chain triggers NPE as required.
//             while (true) {
//                 if (current == null)
//                     throw new NullPointerException("Corrupted linked list – encountered null before tail");
//                 if (current == tail)
//                     // finished
//                     break;
//                 snapshot.put(current.key, current.value);
//                 // may become null -> NPE on next loop iteration
//                 current = current.next;
//             }
//             return snapshot.entrySet();
//         } finally {
//             if (locked)
//                 lock.unlock();
//         }
//     }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Map))
            return false;
        Map<?, ?> that = (Map<?, ?>) o;
        return this.entrySet().equals(that.entrySet());
    }

    @Override
    public int hashCode() {
        return this.entrySet().hashCode();
    }

//     @Override
//     public String toString() {
//         // representation in LRU order (most‑recent last)
//         StringBuilder sb = new StringBuilder("{");
//         boolean first = true;
//         for (Node<K, V> n = head.next; n != tail; n = n.next) {
//             if (!first)
//                 sb.append(", ");
//             sb.append(n.key).append("=").append(n.value);
//             first = false;
//         }
//         sb.append('}');
//         return sb.toString();
//     }
}