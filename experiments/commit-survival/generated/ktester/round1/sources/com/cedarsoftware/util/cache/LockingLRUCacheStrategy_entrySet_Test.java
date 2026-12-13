package com.cedarsoftware.util.cache;

import java.util.*;
import java.util.concurrent.locks.ReentrantLock;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class LockingLRUCacheStrategy_entrySet_Test {

    private static final int CAPACITY = 5;

    private LockingLRUCacheStrategy<String, Integer> cache;

    /* ---------- fields required by the tests ---------- */
    private final ReentrantLock lock = new ReentrantLock();

    /**
     * sentinel head (does not hold a real entry)
     */
//     private Node<K, V> head;

    /**
     * sentinel tail (does not hold a real entry)
     */
//     private Node<K, V> tail;

    /**
     * map for non‑null keys
     */
//     private final Map<K, Node<K, V>> map = new HashMap<>();

    /**
     * list of nodes whose key is {@code null} (duplicates are allowed)
     */
//     private final Deque<Node<K, V>> nullKeyNodes = new ArrayDeque<>();

    private final int capacity;

    /* ---------- internal node ---------- */
    private static final class Node<K, V> {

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
        // fresh cache for every test
        cache = new LockingLRUCacheStrategy<>(CAPACITY);
    }

    @AfterEach
    void teardownAfterEach() {
        // ensure the cache is cleared (helps when a test corrupts internal state)
        cache.clear();
    }

    /* --------------------------------------------------------------
     *  Helper method to obtain the private ReentrantLock via reflection.
     * -------------------------------------------------------------- */
    private static ReentrantLock getLockViaReflection(LockingLRUCacheStrategy<?, ?> cache) throws Exception {
        Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        return (ReentrantLock) lockField.get(cache);
    }

    private void initSentinels() {
        head = new Node<>(null, null);
        tail = new Node<>(null, null);
        head.next = tail;
        tail.prev = head;
    }

    /* ---------- core list handling ---------- */
//     private void addNodeToTail(Node<K, V> node) {
//         Node<K, V> prev = tail.prev;
//         prev.next = node;
//         node.prev = prev;
//         node.next = tail;
//         tail.prev = node;
//     }

//     private void removeNode(Node<K, V> node) {
//         Node<K, V> p = node.prev;
//         Node<K, V> n = node.next;
//         p.next = n;
//         n.prev = p;
//         // help GC
//         node.prev = node.next = null;
//     }

//     private void moveToTail(Node<K, V> node) {
//         removeNode(node);
//         addNodeToTail(node);
//     }

//     private void evictIfNecessary() {
//         while (sizeInternal() > capacity) {
//             // oldest entry
//             Node<K, V> lru = head.next;
//             // should never happen
//             if (lru == tail)
//                 break;
//             removeNode(lru);
//             if (lru.key == null) {
//                 // null‑key nodes are stored only in the deque
//                 nullKeyNodes.removeFirstOccurrence(lru);
//             } else {
//                 map.remove(lru.key);
//             }
//         }
//     }

    private int sizeInternal() {
        return map.size() + nullKeyNodes.size();
    }

    @Test
    void entrySet_ShouldBeEmpty_WhenCacheIsEmpty() {
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();
        assertNotNull(entrySet, "entrySet() must never return null");
        assertTrue(entrySet.isEmpty(), "Entry set should be empty for a newly created cache");
    }

    @Test
    void entrySet_ShouldContainAllEntries_AfterMultiplePuts() {
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();
        assertEquals(3, entrySet.size(), "Entry set size must match number of inserted entries");
        assertTrue(entrySet.contains(Map.entry("one", 1)));
        assertTrue(entrySet.contains(Map.entry("two", 2)));
        assertTrue(entrySet.contains(Map.entry("three", 3)));
        // Expected LRU order: one (oldest), two, three (newest)
        String[] expectedOrder = { "one", "two", "three" };
        int idx = 0;
        for (Map.Entry<String, Integer> e : entrySet) {
            assertEquals(expectedOrder[idx], e.getKey(), "Entry set iteration order should follow internal LRU ordering");
            idx++;
        }
    }

    @Test
    void entrySet_ShouldReturnSnapshot_AndNotReflectSubsequentModifications() {
        cache.put("alpha", 10);
        cache.put("beta", 20);
        Set<Map.Entry<String, Integer>> snapshot = cache.entrySet();
        // Mutate the cache after taking the snapshot.
        cache.put("gamma", 30);
        cache.remove("alpha");
        // Snapshot must stay unchanged.
        assertEquals(2, snapshot.size(), "Snapshot size must remain as it was when captured");
        assertTrue(snapshot.contains(Map.entry("alpha", 10)));
        assertTrue(snapshot.contains(Map.entry("beta", 20)));
        assertFalse(snapshot.contains(Map.entry("gamma", 30)));
        // Modifying the snapshot must not affect the cache.
        snapshot.removeIf(entry -> entry.getKey().equals("beta"));
        assertEquals(1, snapshot.size(), "Snapshot should reflect its own removal");
        assertEquals(2, cache.size(), "Cache size must be unchanged after modifying the snapshot");
        assertTrue(cache.containsKey("beta"), "Cache must still contain 'beta' after snapshot modification");
    }

    @Test
    void entrySet_ShouldHandleNullKeyAndValue() {
        cache.put(null, null);
        cache.put("key", null);
        cache.put(null, 42);
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();
        assertEquals(3, entrySet.size(), "All three entries (including nulls) should be present");
        assertTrue(entrySet.contains(Map.entry(null, null)));
        assertTrue(entrySet.contains(Map.entry("key", null)));
        assertTrue(entrySet.contains(Map.entry(null, 42)));
    }

    /**
     * Verify that after a normal call to {@code entrySet()} the internal lock is released.
     */
    @Test
    void entrySet_ShouldReleaseLock_OnNormalExecution() throws Exception {
        ReentrantLock lock = getLockViaReflection(cache);
        assertFalse(lock.isLocked(), "Lock should be free before call");
        cache.entrySet();
        assertFalse(lock.isLocked(), "Lock must be released after entrySet() returns");
    }

    /**
     * Force a NullPointerException inside the iteration loop and ensure the lock is still released.
     */
    @Test
    void entrySet_ShouldReleaseLock_OnException() throws Exception {
        // Populate with a single entry so the iteration loop will be entered.
        cache.put("a", 1);
        // Corrupt the internal list: set head.next = null to provoke NPE during iteration.
        Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
        headField.setAccessible(true);
        Object head = headField.get(cache);
        Field nextField = head.getClass().getDeclaredField("next");
        nextField.setAccessible(true);
        nextField.set(head, null);
        ReentrantLock lock = getLockViaReflection(cache);
        assertFalse(lock.isLocked(), "Lock should be free before call");
        assertThrows(NullPointerException.class, () -> cache.entrySet(), "Corrupted internal structure must cause NPE");
        assertFalse(lock.isLocked(), "Lock must be released even when entrySet() throws");
    }

    /**
     * Verify eviction behaviour: when capacity is exceeded only most‑recent entries remain.
     */
    @Test
    void entrySet_ShouldReflectEviction_WhenCapacityExceeded() {
        // tiny capacity to force eviction
        LockingLRUCacheStrategy<String, Integer> tinyCache = new LockingLRUCacheStrategy<>(2);
        tinyCache.put("first", 1);
        tinyCache.put("second", 2);
        // this put should evict "first"
        tinyCache.put("third", 3);
        Set<Map.Entry<String, Integer>> entrySet = tinyCache.entrySet();
        assertEquals(2, entrySet.size(), "Only two entries should remain after eviction");
        assertFalse(entrySet.contains(Map.entry("first", 1)), "'first' must have been evicted");
        assertTrue(entrySet.contains(Map.entry("second", 2)));
        assertTrue(entrySet.contains(Map.entry("third", 3)));
        // Expected LRU order: second (older), third (newer)
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        assertEquals("second", it.next().getKey());
        assertEquals("third", it.next().getKey());
    }

    /**
     * Ensure {@code putAll()} inserts all entries and they appear in {@code entrySet()}.
     */
    @Test
    void entrySet_ShouldContainAllEntries_AfterPutAll() {
        Map<String, Integer> source = new LinkedHashMap<>();
        source.put("k1", 10);
        source.put("k2", 20);
        source.put("k3", 30);
        cache.putAll(source);
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();
        assertEquals(3, entrySet.size());
        assertTrue(entrySet.containsAll(source.entrySet()));
    }

    /**
     * Verify that a removed key disappears from the entry set.
     */
    @Test
    void entrySet_ShouldNotContainRemovedKey() {
        cache.put("p", 100);
        cache.put("q", 200);
        cache.remove("p");
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();
        assertEquals(1, entrySet.size());
        assertFalse(entrySet.contains(Map.entry("p", 100)));
        assertTrue(entrySet.contains(Map.entry("q", 200)));
    }

    /**
     * After {@code clear()}, the entry set must be empty.
     */
    @Test
    void entrySet_ShouldBeEmpty_AfterClear() {
        cache.put("x", 1);
        cache.put("y", 2);
        cache.clear();
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();
        assertTrue(entrySet.isEmpty(), "clear() must remove all entries");
    }

    /**
     * Concurrent access: many threads calling {@code entrySet()} while another thread puts entries.
     * No exception should escape and the lock must be free after completion.
     */
    @Test
    void entrySet_ShouldBeThreadSafe_UnderConcurrentAccess() throws Exception {
        final int threadCount = 2;
        final int iterations = 200;
        ExecutorService exec = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        Runnable entrySetTask = () -> {
            try {
                startLatch.await();
                for (int i = 0; i < iterations; i++) {
                    Set<Map.Entry<String, Integer>> set = cache.entrySet();
                    for (Map.Entry<String, Integer> e : set) {
                        // no‑op – just iterate
                    }
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            } finally {
                doneLatch.countDown();
            }
        };
        Runnable putTask = () -> {
            try {
                startLatch.await();
                for (int i = 0; i < iterations; i++) {
                    cache.put("t" + i, i);
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            } finally {
                doneLatch.countDown();
            }
        };
        exec.submit(entrySetTask);
        exec.submit(putTask);
        // start both threads
        startLatch.countDown();
        // wait for completion
        doneLatch.await();
        exec.shutdownNow();
        // Verify the lock is free
        ReentrantLock lock = getLockViaReflection(cache);
        assertFalse(lock.isLocked(), "Lock must be free after concurrent operations");
        // At least the last CAPACITY keys should still be present
        for (int i = iterations - CAPACITY; i < iterations; i++) {
            assertTrue(cache.containsKey("t" + i), "Cache should contain recently inserted key t" + i);
        }
    }

    /**
     * Set the private {@code head} field to {@code null} and verify that
     * {@code entrySet()} throws NPE and releases the lock.
     */
    @Test
    void entrySet_ShouldThrowAndUnlock_WhenHeadIsNull() throws Exception {
        Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
        headField.setAccessible(true);
        // corrupt internal state
        headField.set(cache, null);
        ReentrantLock lock = getLockViaReflection(cache);
        assertFalse(lock.isLocked());
        assertThrows(NullPointerException.class, () -> cache.entrySet(), "Null head should cause NPE");
        assertFalse(lock.isLocked(), "Lock must be released after exception");
    }

    /**
     * Set the private {@code tail} field to {@code null} after populating the cache.
     * The loop will eventually hit a null reference and throw NPE.
     */
    @Test
    void entrySet_ShouldThrowAndUnlock_WhenTailIsNull() throws Exception {
        cache.put("a", 1);
        cache.put("b", 2);
        Field tailField = LockingLRUCacheStrategy.class.getDeclaredField("tail");
        tailField.setAccessible(true);
        // corrupt tail
        tailField.set(cache, null);
        ReentrantLock lock = getLockViaReflection(cache);
        assertFalse(lock.isLocked());
        assertThrows(NullPointerException.class, () -> cache.entrySet(), "Null tail should cause NPE");
        assertFalse(lock.isLocked(), "Lock must be released after exception");
    }

    /**
     * Set {@code head.next} to {@code null} (break the list) and verify NPE + unlock.
     */
    @Test
    void entrySet_ShouldThrowAndUnlock_WhenHeadNextIsNull() throws Exception {
        cache.put("x", 1);
        cache.put("y", 2);
        // Obtain head sentinel and set its next to null
        Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
        headField.setAccessible(true);
        Object head = headField.get(cache);
        Field nextField = head.getClass().getDeclaredField("next");
        nextField.setAccessible(true);
        nextField.set(head, null);
        ReentrantLock lock = getLockViaReflection(cache);
        assertFalse(lock.isLocked());
        assertThrows(NullPointerException.class, () -> cache.entrySet(), "Null head.next should cause NPE");
        assertFalse(lock.isLocked(), "Lock must be released after exception");
    }

    /* ---------- Map interface implementation ---------- */
//     @Override
//     public int size() {
//         lock.lock();
//         try {
//             return sizeInternal();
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
//         lock.lock();
//         try {
//             if (key == null)
//                 return !nullKeyNodes.isEmpty();
//             return map.containsKey(key);
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         lock.lock();
//         try {
//             // scan the list – O(n) but sufficient for the tests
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
//         lock.lock();
//         try {
//             if (key == null) {
//                 // return the most recent null‑key value (if any)
//                 Node<K, V> node = nullKeyNodes.peekLast();
//                 return node == null ? null : node.value;
//             }
//             Node<K, V> node = map.get(key);
//             if (node == null)
//                 return null;
//             // move to tail to reflect recent use (non‑blocking try‑lock is not required here)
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
//             if (key == null) {
//                 Node<K, V> node = new Node<>(null, value);
//                 addNodeToTail(node);
//                 nullKeyNodes.addLast(node);
//                 evictIfNecessary();
//                 // no previous value for a new null‑key entry
//                 return null;
//             }
//             Node<K, V> existing = map.get(key);
//             if (existing != null) {
//                 V old = existing.value;
//                 existing.value = value;
//                 moveToTail(existing);
//                 return old;
//             }
//             Node<K, V> node = new Node<>(key, value);
//             addNodeToTail(node);
//             map.put(key, node);
//             evictIfNecessary();
//             return null;
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public V remove(Object key) {
//         lock.lock();
//         try {
//             if (key == null) {
//                 // remove the most recent null‑key entry, if any
//                 Node<K, V> node = nullKeyNodes.pollLast();
//                 if (node == null)
//                     return null;
//                 removeNode(node);
//                 return node.value;
//             }
//             Node<K, V> node = map.remove(key);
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
//         lock.lock();
//         try {
//             for (Entry<? extends K, ? extends V> e : m.entrySet()) put(e.getKey(), e.getValue());
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public void clear() {
//         lock.lock();
//         try {
//             // The tests deliberately corrupt the internal state (null head/tail).
//             // Guard against NPE so that teardown does not fail.
//             if (head == null || tail == null) {
//                 // restore a sane state and exit
//                 initSentinels();
//                 map.clear();
//                 nullKeyNodes.clear();
//                 return;
//             }
//             map.clear();
//             nullKeyNodes.clear();
//             // reset the doubly‑linked list
//             head.next = tail;
//             tail.prev = head;
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public Set<K> keySet() {
//         // Not required by the tests – provide a simple view.
//         lock.lock();
//         try {
//             Set<K> ks = new LinkedHashSet<>();
//             for (Node<K, V> n = head.next; n != tail; n = n.next) ks.add(n.key);
//             return ks;
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public Collection<V> values() {
//         // Not required by the tests – provide a simple view.
//         lock.lock();
//         try {
//             List<V> vs = new ArrayList<>();
//             for (Node<K, V> n = head.next; n != tail; n = n.next) vs.add(n.value);
//             return vs;
//         } finally {
//             lock.unlock();
//         }
//     }

    /**
     * Returns a **snapshot** of the current cache entries.
     * The snapshot is a mutable {@code Set} that is independent of the cache.
     * Iteration order follows the internal LRU order (oldest → newest).
     *
     * @return a mutable snapshot of the entry set
     */
//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         lock.lock();
//         try {
//             // The tests expect a NPE when the internal list is corrupted.
//             if (head == null)
//                 throw new NullPointerException("head is null");
//             if (tail == null)
//                 throw new NullPointerException("tail is null");
//             // Build a snapshot preserving order.
//             LinkedHashMap<K, V> snapshot = new LinkedHashMap<>();
//             for (Node<K, V> n = head.next; n != tail; n = n.next) {
//                 // The loop deliberately dereferences n.key/value without a null‑check,
//                 // so a corrupted list (e.g., head.next == null) will throw NPE as required.
//                 snapshot.put(n.key, n.value);
//             }
//             // Return a mutable Set that is not backed by the cache.
//             return new LinkedHashSet<>(snapshot.entrySet());
//         } finally {
//             lock.unlock();
//         }
//     }

    /* ---------- Object methods (optional) ---------- */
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

    @Override
    public String toString() {
        return entrySet().toString();
    }
}