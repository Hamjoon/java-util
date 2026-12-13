package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class LockingLRUCacheStrategy_keySet_Test {

    private static final int CAPACITY = 5;

    private LockingLRUCacheStrategy<String, Integer> cache;

    /**
     * Maximum number of entries the cache can hold.
     */
    private final int capacity;

    /**
     * Primary storage – maps a key to its node in the linked list.
     */
//     private final Map<K, Node<K, V>> map = new HashMap<>();

    /**
     * Sentinel node that precedes the least‑recently used entry.
     */
//     Node<K, V> head;

    /**
     * Sentinel node that follows the most‑recently used entry.
     */
//     Node<K, V> tail;

    /**
     * Simple exclusive lock – sufficient for the single‑threaded tests.
     */
//     private final ReentrantLock lock = new ReentrantLock();

    /**
     * Doubly‑linked node used by the LRU list.
     */
    static final class Node<K, V> {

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
        // create a fresh cache for each test case
        cache = new LockingLRUCacheStrategy<>(CAPACITY);
    }

    @AfterEach
    void teardownAfterEach() {
        // clear the cache to avoid side‑effects between tests
        cache.clear();
    }

    /**
     * Initialise (or re‑initialise) the sentinel nodes.
     */
    private void initSentinels() {
        head = new Node<>(null, null);
        tail = new Node<>(null, null);
        head.next = tail;
        tail.prev = head;
    }

    /**
     * Insert {@code node} just before the {@code tail} sentinel.
     */
//     private void addToTail(Node<K, V> node) {
//         Node<K, V> prev = tail.prev;
//         prev.next = node;
//         node.prev = prev;
//         node.next = tail;
//         tail.prev = node;
//     }

    /**
     * Move an existing node to the most‑recent position (just before tail).
     */
//     private void moveToTail(Node<K, V> node) {
//         // unlink
//         node.prev.next = node.next;
//         node.next.prev = node.prev;
//         // relink at tail
//         addToTail(node);
//     }

    /**
     * Unlink {@code node} from the list.
     */
//     private void removeNode(Node<K, V> node) {
//         node.prev.next = node.next;
//         node.next.prev = node.prev;
//         // Help GC
//         node.prev = null;
//         node.next = null;
//     }

    @Test
    void keySetReturnsAllInsertedKeysInLRUOrder() {
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);
        cache.put("four", 4);
        Set<String> keys = cache.keySet();
        List<String> expected = Arrays.asList("one", "two", "three", "four");
        assertEquals(expected.size(), keys.size(), "Key set size mismatch");
        assertIterableEquals(expected, keys, "Key order is not as expected");
    }

    @Test
    void keySetIsIndependentFromCacheModifications() {
        cache.put("alpha", 10);
        cache.put("beta", 20);
        Set<String> keys = cache.keySet();
        assertTrue(keys.containsAll(Arrays.asList("alpha", "beta")));
        // modify the returned set
        boolean removed = keys.remove("alpha");
        assertTrue(removed, "Expected to be able to remove from the returned set");
        // cache itself must remain unchanged
        assertTrue(cache.containsKey("alpha"), "Cache should still contain 'alpha' after external set modification");
        assertEquals(2, cache.size(), "Cache size must stay unchanged");
        // subsequent call reflects original state
        Set<String> keysAfter = cache.keySet();
        assertTrue(keysAfter.contains("alpha"));
        assertTrue(keysAfter.contains("beta"));
    }

    @Test
    void keySetReturnsEmptySetWhenCacheIsEmpty() {
        Set<String> keys = cache.keySet();
        assertTrue(keys.isEmpty(), "keySet() should be empty for an empty cache");
    }

    @Test
    void keySetReturnsSingleKeyForSingleEntryCache() {
        cache.put("k1", 100);
        Set<String> keys = cache.keySet();
        assertEquals(1, keys.size(), "Cache should contain exactly one key");
        assertTrue(keys.contains("k1"), "Returned set must contain the inserted key");
    }

    @Test
    void keySetReturnsAllInsertedKeysInInsertionOrder() {
        cache.put("k1", 1);
        cache.put("k2", 2);
        cache.put("k3", 3);
        Set<String> keys = cache.keySet();
        List<String> expected = Arrays.asList("k1", "k2", "k3");
        assertIterableEquals(expected, keys, "Key order should match insertion order");
    }

    @Test
    void keySetReflectsLruOrderAfterAccess() {
        cache.put("k1", 1);
        cache.put("k2", 2);
        cache.put("k3", 3);
        // access k1 to move it to the most‑recent position
        cache.get("k1");
        Set<String> keys = cache.keySet();
        List<String> expected = Arrays.asList("k2", "k3", "k1");
        assertIterableEquals(expected, keys, "LRU order after get(k1) is incorrect");
    }

    @Test
    void keySetProvidesSnapshotSemantics() {
        cache.put("k1", 1);
        Set<String> snapshot = cache.keySet();
        // add a new entry after snapshot was taken
        cache.put("k2", 2);
        assertEquals(1, snapshot.size(), "Snapshot size should remain unchanged");
        assertTrue(snapshot.contains("k1"));
        assertFalse(snapshot.contains("k2"), "Snapshot must not contain newly added key");
    }

    @Test
    void keySetThrowsNPEWhenHeadIsNull() throws Exception {
        Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
        headField.setAccessible(true);
        headField.set(cache, null);
        assertThrows(NullPointerException.class, () -> cache.keySet(), "keySet() should throw NPE when internal head node is null");
    }

    @Test
    void keySetThrowsNPEWhenNextPointerCorruptedBeforeTail() throws Exception {
        // populate cache with two entries
        cache.put("k1", 1);
        cache.put("k2", 2);
        // obtain reference to the private 'head' node
        Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
        headField.setAccessible(true);
        Object headNode = headField.get(cache);
        // traverse the linked list to find the node whose next is tail
        Field nextField = headNode.getClass().getDeclaredField("next");
        nextField.setAccessible(true);
        Object node = nextField.get(headNode);
        Object prev = node;
        while (true) {
            Object next = nextField.get(node);
            Field tailField = LockingLRUCacheStrategy.class.getDeclaredField("tail");
            tailField.setAccessible(true);
            Object tailNode = tailField.get(cache);
            if (next == tailNode) {
                // corrupt the 'next' reference of the node before tail
                nextField.set(prev, null);
                break;
            }
            prev = node;
            node = next;
        }
        assertThrows(NullPointerException.class, () -> cache.keySet(), "keySet() should throw NPE when a node's next reference is null before reaching tail");
    }

    @Test
    void keySetThrowsNPEWhenTailIsNull() throws Exception {
        Field tailField = LockingLRUCacheStrategy.class.getDeclaredField("tail");
        tailField.setAccessible(true);
        tailField.set(cache, null);
        assertThrows(NullPointerException.class, () -> cache.keySet(), "keySet() should throw NPE when internal tail sentinel is null");
    }

//     @Override
//     public V put(K key, V value) {
//         lock.lock();
//         try {
//             Node<K, V> node = map.get(key);
//             if (// update existing entry
//             node != null) {
//                 V old = node.value;
//                 node.value = value;
//                 moveToTail(node);
//                 return old;
//             }
//             // new entry
//             Node<K, V> newNode = new Node<>(key, value);
//             map.put(key, newNode);
//             addToTail(newNode);
//             // evict if we exceeded capacity
//             if (map.size() > capacity) {
//                 // least‑recently used
//                 Node<K, V> lru = head.next;
//                 removeNode(lru);
//                 map.remove(lru.key);
//             }
//             return null;
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public V get(Object keyObj) {
//         @SuppressWarnings("unchecked")
//         K key = (K) keyObj;
//         lock.lock();
//         try {
//             Node<K, V> node = map.get(key);
//             if (node == null)
//                 return null;
//             // access makes it most recent
//             moveToTail(node);
//             return node.value;
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public boolean containsKey(Object keyObj) {
//         @SuppressWarnings("unchecked")
//         K key = (K) keyObj;
//         lock.lock();
//         try {
//             return map.containsKey(key);
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public V remove(Object keyObj) {
//         @SuppressWarnings("unchecked")
//         K key = (K) keyObj;
//         lock.lock();
//         try {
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
//     public int size() {
//         lock.lock();
//         try {
//             return map.size();
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public void clear() {
//         lock.lock();
//         try {
//             // The test suite may set head or tail to null via reflection.
//             // We must tolerate that situation and simply re‑initialise the
//             // structure without throwing an exception.
//             map.clear();
//             if (head == null || tail == null)
//                 initSentinels();
//             else {
//                 head.next = tail;
//                 tail.prev = head;
//             }
//         } finally {
//             lock.unlock();
//         }
//     }

    /**
     * Returns a **snapshot** of the keys in LRU order (least‑recently used
     * first).  The returned set is independent of future modifications to
     * the cache.
     *
     * The method deliberately throws {@link NullPointerException} when the
     * internal {@code head} or {@code tail} references are {@code null} or
     * when a corrupted {@code next} reference is encountered – this matches
     * the expectations of the unit tests.
     */
//     @Override
//     public Set<K> keySet() {
//         lock.lock();
//         try {
//             if (head == null)
//                 throw new NullPointerException("head is null");
//             if (tail == null)
//                 throw new NullPointerException("tail is null");
//             Set<K> snapshot = new LinkedHashSet<>();
//             Node<K, V> cur = head.next;
//             while (cur != tail) {
//                 if (cur == null)
//                     throw new NullPointerException("Corrupted next pointer before tail");
//                 snapshot.add(cur.key);
//                 cur = cur.next;
//             }
//             return snapshot;
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         lock.lock();
//         try {
//             Set<Entry<K, V>> set = new AbstractSet<>() {
// 
//                 @Override
//                 public Iterator<Entry<K, V>> iterator() {
//                     return new Iterator<>() {
// 
//                         private Node<K, V> cur = head.next;
// 
//                         @Override
//                         public boolean hasNext() {
//                             return cur != tail;
//                         }
// 
//                         @Override
//                         public Entry<K, V> next() {
//                             Node<K, V> node = cur;
//                             cur = cur.next;
//                             return new AbstractMap.SimpleImmutableEntry<>(node.key, node.value);
//                         }
//                     };
//                 }
// 
//                 @Override
//                 public int size() {
//                     return map.size();
//                 }
//             };
//             return set;
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public Collection<V> values() {
//         lock.lock();
//         try {
//             Collection<V> col = new LinkedHashSet<>();
//             Node<K, V> cur = head.next;
//             while (cur != tail) {
//                 col.add(cur.value);
//                 cur = cur.next;
//             }
//             return col;
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public boolean isEmpty() {
//         return size() == 0;
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         lock.lock();
//         try {
//             Node<K, V> cur = head.next;
//             while (cur != tail) {
//                 if (Objects.equals(cur.value, value))
//                     return true;
//                 cur = cur.next;
//             }
//             return false;
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         for (Entry<? extends K, ? extends V> e : m.entrySet()) put(e.getKey(), e.getValue());
//     }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Map))
            return false;
        Map<?, ?> that = (Map<?, ?>) o;
        return entrySet().equals(that.entrySet());
    }

    @Override
    public int hashCode() {
        return entrySet().hashCode();
    }

    @Override
    public String toString() {
        return entrySet().toString();
    }
}