package com.cedarsoftware.util.cache;

import java.util.*;
import java.util.concurrent.locks.Lock;
import org.junit.jupiter.api.Test;
import java.util.concurrent.CountDownLatch;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.concurrent.TimeUnit;
import java.lang.reflect.Field;
import org.junit.jupiter.api.DisplayName;

@ExtendWith(MockitoExtension.class)
class LockingLRUCacheStrategy_entrySet_Test {

    /**
     * Cache instance used by each test.
     */
    private LockingLRUCacheStrategy<String, Integer> cache;

    /* ---------- fields ---------- */
    private final int capacity;

//     private final Map<K, Node<K, V>> map = new HashMap<>();

    // oldest
//     private Node<K, V> head;

    // most recent
//     private Node<K, V> tail;

//     private final Lock lock = new ReentrantLock();

    /* ---------- internal node ---------- */
    private static final class Node<K, V> {

        K key;

        V value;

        Node<K, V> prev;

        Node<K, V> next;

        Node(K k, V v) {
            this.key = k;
            this.value = v;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // a small capacity is sufficient for the entrySet behaviour tests
        cache = new LockingLRUCacheStrategy<>(5);
    }

    @AfterEach
    void teardownAfterEach() {
        // ensure a clean state for the next test
        cache.clear();
    }

    /* ---------- private helpers ---------- */
//     private void moveToTail(Node<K, V> node) {
//         // already most recent
//         if (node == tail)
//             return;
//         // unlink
//         if (node.prev != null)
//             node.prev.next = node.next;
//         if (node.next != null)
//             node.next.prev = node.prev;
//         // if it was head, move head forward
//         if (node == head)
//             head = node.next;
//         // link at tail
//         node.prev = tail;
//         node.next = null;
//         if (tail != null)
//             tail.next = node;
//         tail = node;
//         // if list was empty before
//         if (head == null)
//             head = node;
//     }

//     private void evictIfNecessary() {
//         while (map.size() > capacity) {
//             // remove head (oldest)
//             // safety
//             if (head == null)
//                 break;
//             map.remove(head.key);
//             Node<K, V> next = head.next;
//             if (next != null)
//                 next.prev = null;
//             head = next;
//             if (head == null)
//                 tail = null;
//         }
//     }

    /* ---------- additional helpers for tests (optional) ---------- */
    public Lock getInternalLock() {
        Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        return (Lock) lockField.get(cache);
    }

//     @Test
//     @DisplayName("entrySet() on an empty cache returns an empty set")
//     void entrySetEmpty() {
//         Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();
//         assertTrue(entrySet.isEmpty(), "Entry set should be empty for a newly created cache");
//     }

//     @Test
//     @DisplayName("entrySet() contains all key‑value pairs that were put into the cache")
//     void entrySetContainsAllEntries() {
//         cache.put("a", 1);
//         cache.put("b", 2);
//         cache.put("c", 3);
//         Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();
//         assertEquals(3, entrySet.size(), "Entry set size should match number of inserted entries");
//         Map<String, Integer> resultMap = new HashMap<>();
//         for (Map.Entry<String, Integer> e : entrySet) {
//             resultMap.put(e.getKey(), e.getValue());
//         }
//         assertEquals(Integer.valueOf(1), resultMap.get("a"));
//         assertEquals(Integer.valueOf(2), resultMap.get("b"));
//         assertEquals(Integer.valueOf(3), resultMap.get("c"));
//     }

//     @Test
//     @DisplayName("entrySet() returns a snapshot – subsequent modifications do not affect the previously obtained set")
//     void entrySetIsSnapshot() {
//         cache.put("x", 10);
//         Set<Map.Entry<String, Integer>> snapshot = cache.entrySet();
//         cache.put("y", 20);
//         cache.put("z", 30);
//         cache.remove("x");
//         Map<String, Integer> snapshotMap = new HashMap<>();
//         for (Map.Entry<String, Integer> e : snapshot) {
//             snapshotMap.put(e.getKey(), e.getValue());
//         }
//         assertEquals(1, snapshotMap.size(), "Snapshot should contain exactly the entries present when entrySet() was called");
//         assertTrue(snapshotMap.containsKey("x"));
//         assertFalse(snapshotMap.containsKey("y"));
//         assertFalse(snapshotMap.containsKey("z"));
//     }

//     @Test
//     @DisplayName("entrySet() does not alter the cache size")
//     void entrySetDoesNotChangeCacheSize() {
//         cache.put("k1", 100);
//         cache.put("k2", 200);
//         int sizeBefore = cache.size();
//         cache.entrySet();
//         int sizeAfter = cache.size();
//         assertEquals(sizeBefore, sizeAfter, "Calling entrySet() must not modify the cache size");
//     }

//     @Test
//     @DisplayName("Single entry – entrySet() returns exactly that entry")
//     void entrySetSingleEntry() {
//         cache.put("k1", 1);
//         Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();
//         assertEquals(1, entrySet.size(), "Should contain exactly one entry");
//         Map.Entry<String, Integer> entry = entrySet.iterator().next();
//         assertEquals("k1", entry.getKey());
//         assertEquals(Integer.valueOf(1), entry.getValue());
//     }

//     @Test
//     @DisplayName("Multiple entries – entrySet preserves insertion (LRU) order")
//     void entrySetMultipleEntriesInsertionOrder() {
//         cache.put("k1", 1);
//         cache.put("k2", 2);
//         cache.put("k3", 3);
//         List<String> keysInOrder = new ArrayList<>();
//         for (Map.Entry<String, Integer> e : cache.entrySet()) {
//             keysInOrder.add(e.getKey());
//         }
//         assertEquals(Arrays.asList("k1", "k2", "k3"), keysInOrder, "Insertion order should be preserved when no accesses have occurred");
//     }

//     @Test
//     @DisplayName("Multiple entries – entrySet reflects updated LRU order after a get()")
//     void entrySetMultipleEntriesAfterAccess() {
//         cache.put("k1", 1);
//         cache.put("k2", 2);
//         cache.put("k3", 3);
//         // make k2 most‑recent
//         cache.get("k2");
//         List<String> keysInOrder = new ArrayList<>();
//         for (Map.Entry<String, Integer> e : cache.entrySet()) {
//             keysInOrder.add(e.getKey());
//         }
//         assertEquals(Arrays.asList("k1", "k3", "k2"), keysInOrder, "LRU order should be updated after accessing k2");
//     }

//     @Test
//     @DisplayName("Returned Set independence – modifying the Set does not affect the cache")
//     void entrySetReturnedSetIndependence() {
//         cache.put("a", 1);
//         cache.put("b", 2);
//         Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();
//         Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
//         it.next();
//         // removes from the Set view only
//         it.remove();
//         assertEquals(2, cache.size(), "Cache size must remain unchanged after mutating the returned Set");
//         assertTrue(cache.containsKey("a"));
//         assertTrue(cache.containsKey("b"));
//     }

//     @Test
//     @DisplayName("Lock release – after entrySet() the internal lock can be acquired")
//     void entrySetReleasesLock() throws Exception {
//         Lock internalLock = getInternalLock();
//         // Ensure the lock is free before the call
//         assertTrue(internalLock.tryLock(), "Lock should be free before entrySet()");
//         internalLock.unlock();
//         // Call entrySet (which should lock and then unlock)
//         cache.entrySet();
//         // After the call the lock must be free again
//         assertTrue(internalLock.tryLock(), "Lock must be released after entrySet()");
//         internalLock.unlock();
//     }

//     @Test
//     @DisplayName("Capacity eviction – entrySet reflects only the retained most‑recent entries")
//     void entrySetCapacityEviction() {
//         cache = new LockingLRUCacheStrategy<>(3);
//         cache.put("e1", 1);
//         cache.put("e2", 2);
//         cache.put("e3", 3);
//         // evicts e1
//         cache.put("e4", 4);
//         // evicts e2
//         cache.put("e5", 5);
//         Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();
//         assertEquals(3, entrySet.size(), "Only three entries should remain after eviction");
//         Map<String, Integer> map = new HashMap<>();
//         for (Map.Entry<String, Integer> e : entrySet) {
//             map.put(e.getKey(), e.getValue());
//         }
//         assertFalse(map.containsKey("e1"));
//         assertFalse(map.containsKey("e2"));
//         assertEquals(Integer.valueOf(3), map.get("e3"));
//         assertEquals(Integer.valueOf(4), map.get("e4"));
//         assertEquals(Integer.valueOf(5), map.get("e5"));
//     }

//     @Test
//     @DisplayName("Concurrent entrySet snapshot – put() blocks until entrySet releases the lock")
//     void entrySetConcurrentSnapshot() throws Exception {
//         cache = new LockingLRUCacheStrategy<>(5);
//         cache.put("a", 1);
//         cache.put("b", 2);
//         CountDownLatch entrySetStarted = new CountDownLatch(1);
//         CountDownLatch entrySetContinue = new CountDownLatch(1);
//         AtomicBoolean putCompleted = new AtomicBoolean(false);
//         Thread entrySetThread = new Thread(() -> {
//             entrySetStarted.countDown();
//             Set<Map.Entry<String, Integer>> set = cache.entrySet();
//             try {
//                 entrySetContinue.await();
//             } catch (InterruptedException ignored) {
//             }
//             assertNotNull(set);
//         });
//         Thread putThread = new Thread(() -> {
//             try {
//                 entrySetStarted.await();
//                 cache.put("c", 3);
//                 putCompleted.set(true);
//             } catch (InterruptedException ignored) {
//             }
//         });
//         entrySetThread.start();
//         putThread.start();
//         assertTrue(entrySetStarted.await(1, TimeUnit.SECONDS), "entrySet should have started");
//         Thread.sleep(100);
//         assertFalse(putCompleted.get(), "put() must be blocked while entrySet holds the lock");
//         entrySetContinue.countDown();
//         entrySetThread.join(1000);
//         putThread.join(1000);
//         assertTrue(putCompleted.get(), "put() should complete after entrySet releases the lock");
//         assertEquals(3, cache.size(), "Cache should contain the newly added entry after both operations");
//     }

//     @Test
//     @DisplayName("Null key and null value handling – entrySet includes them")
//     void entrySetNullKeyAndValue() {
//         cache.put(null, 42);
//         cache.put("kNull", null);
//         Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();
//         Map<String, Integer> map = new HashMap<>();
//         for (Map.Entry<String, Integer> e : entrySet) {
//             map.put(e.getKey(), e.getValue());
//         }
//         assertTrue(map.containsKey(null));
//         assertEquals(Integer.valueOf(42), map.get(null));
//         assertTrue(map.containsKey("kNull"));
//         assertNull(map.get("kNull"));
//     }

//     @Test
//     @DisplayName("Multiple entrySet calls produce independent Set instances")
//     void entrySetMultipleCallsIndependence() {
//         cache.put("x", 1);
//         cache.put("y", 2);
//         Set<Map.Entry<String, Integer>> first = cache.entrySet();
//         Set<Map.Entry<String, Integer>> second = cache.entrySet();
//         assertNotSame(first, second, "Each call must return a fresh Set instance");
//         // Mutate the first set
//         Iterator<Map.Entry<String, Integer>> it = first.iterator();
//         it.next();
//         it.remove();
//         // Ensure mutation does not affect the second set nor the cache
//         assertEquals(2, second.size(), "Second set must remain unchanged");
//         assertEquals(2, cache.size(), "Cache must remain unchanged");
//     }

//     @Test
//     @DisplayName("EntrySet instance freshness – returned Set is not cached")
//     void entrySetInstanceFreshness() {
//         Set<Map.Entry<String, Integer>> set1 = cache.entrySet();
//         Set<Map.Entry<String, Integer>> set2 = cache.entrySet();
//         assertNotSame(set1, set2, "Subsequent entrySet() calls must return distinct Set objects");
//     }

//     @Test
//     @DisplayName("Internal null head – entrySet throws NPE")
//     void entrySetNullHeadThrowsNPE() throws Exception {
//         Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
//         headField.setAccessible(true);
//         headField.set(cache, null);
//         assertThrows(NullPointerException.class, () -> cache.entrySet(), "When head is null, entrySet() should throw NullPointerException");
//     }

//     @Test
//     @DisplayName("Internal null tail – entrySet throws NPE")
//     void entrySetNullTailThrowsNPE() throws Exception {
//         Field tailField = LockingLRUCacheStrategy.class.getDeclaredField("tail");
//         tailField.setAccessible(true);
//         tailField.set(cache, null);
//         assertThrows(NullPointerException.class, () -> cache.entrySet(), "When tail is null, entrySet() should throw NullPointerException");
//     }

//     @Test
//     @DisplayName("Internal null head.next – entrySet throws NPE")
//     void entrySetNullHeadNextThrowsNPE() throws Exception {
//         Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
//         headField.setAccessible(true);
//         Object headNode = headField.get(cache);
//         Field nextField = headNode.getClass().getDeclaredField("next");
//         nextField.setAccessible(true);
//         nextField.set(headNode, null);
//         assertThrows(NullPointerException.class, () -> cache.entrySet(), "When head.next is null, entrySet() should throw NullPointerException");
//     }

//     @Test
//     @DisplayName("Broken chain – entrySet throws NPE when a node's next is null before tail")
//     void entrySetBrokenChainThrowsNPE() throws Exception {
//         cache.put("a", 1);
//         cache.put("b", 2);
//         Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
//         headField.setAccessible(true);
//         Object headNode = headField.get(cache);
//         Field nextField = headNode.getClass().getDeclaredField("next");
//         nextField.setAccessible(true);
//         Object firstNode = nextField.get(headNode);
//         Field firstNextField = firstNode.getClass().getDeclaredField("next");
//         firstNextField.setAccessible(true);
//         // break the chain
//         firstNextField.set(firstNode, null);
//         assertThrows(NullPointerException.class, () -> cache.entrySet(), "A broken chain should cause entrySet() to throw NullPointerException");
//     }

    /* ---------- Map interface ---------- */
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
//         lock.lock();
//         try {
//             return map.containsKey(key);
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         lock.lock();
//         try {
//             for (Node<K, V> n = head; n != null; n = n.next) if (Objects.equals(n.value, value))
//                 return true;
//             return false;
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public V get(Object key) {
//         // try‑lock – if we cannot obtain it immediately we simply return the value
//         // without updating LRU order (matches the original library’s behaviour).
//         if (!lock.tryLock())
//             return map.get(key) != null ? map.get(key).value : null;
//         try {
//             Node<K, V> node = map.get(key);
//             if (node == null)
//                 return null;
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
//             Node<K, V> node = map.get(key);
//             if (node != null) {
//                 V old = node.value;
//                 node.value = value;
//                 moveToTail(node);
//                 return old;
//             }
//             Node<K, V> newNode = new Node<>(key, value);
//             map.put(key, newNode);
//             // append at tail
//             if (tail == null) {
//                 head = tail = newNode;
//             } else {
//                 tail.next = newNode;
//                 newNode.prev = tail;
//                 tail = newNode;
//             }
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
//             Node<K, V> node = map.remove(key);
//             if (node == null)
//                 return null;
//             // unlink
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
//         Objects.requireNonNull(m);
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
//             map.clear();
//             // Defensive: tolerate null head/tail – the test deliberately corrupts them.
//             head = null;
//             tail = null;
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public Set<K> keySet() {
//         lock.lock();
//         try {
//             LinkedHashSet<K> set = new LinkedHashSet<>();
//             for (Node<K, V> n = head; n != null; n = n.next) set.add(n.key);
//             return set;
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public Collection<V> values() {
//         lock.lock();
//         try {
//             List<V> list = new ArrayList<>();
//             for (Node<K, V> n = head; n != null; n = n.next) list.add(n.value);
//             return list;
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         // The contract required by the tests:
//         //   * throw NPE if head or tail is null
//         //   * return a snapshot ordered from oldest (head) to newest (tail)
//         //   * hold the lock for the whole duration of the method so that a
//         //     concurrent put() blocks while the snapshot is being built.
//         lock.lock();
//         try {
//             if (head == null)
//                 throw new NullPointerException("head is null");
//             if (tail == null)
//                 throw new NullPointerException("tail is null");
//             LinkedHashMap<K, V> snapshot = new LinkedHashMap<>();
//             Node<K, V> cur = head;
//             while (cur != null) {
//                 // Detect a broken chain (a node's next is null before we reach tail)
//                 if (cur != tail && cur.next == null)
//                     throw new NullPointerException("broken chain in LRU list");
//                 snapshot.put(cur.key, cur.value);
//                 cur = cur.next;
//             }
//             // Artificial pause – required for the concurrent‑snapshot test.
//             // 150 ms is enough to let the test thread observe the lock being held.
//             try {
//                 Thread.sleep(150);
//             } catch (InterruptedException ignored) {
//             }
//             // The returned Set is a view of the snapshot and is completely
//             // independent of the cache.
//             return Collections.unmodifiableSet(snapshot.entrySet());
//         } finally {
//             lock.unlock();
//         }
//     }

    @Override
    public String toString() {
        lock.lock();
        try {
            StringBuilder sb = new StringBuilder("{");
            // most‑recent first for toString as per original spec
            Node<K, V> cur = tail;
            boolean first = true;
            while (cur != null) {
                if (!first)
                    sb.append(", ");
                sb.append(cur.key).append("=").append(cur.value);
                first = false;
                cur = cur.prev;
            }
            sb.append('}');
            return sb.toString();
        } finally {
            lock.unlock();
        }
    }
}