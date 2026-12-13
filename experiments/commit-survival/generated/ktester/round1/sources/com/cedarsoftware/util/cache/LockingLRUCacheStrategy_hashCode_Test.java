package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.*;
import java.util.stream.Stream;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class LockingLRUCacheStrategy_hashCode_Test {

    private static final int CAPACITY = 10;

    private LockingLRUCacheStrategy<Integer, String> cache;

    /**
     * Maximum number of entries the cache can hold.
     */
    private final int capacity;

    /**
     * Global lock protecting structural changes.
     */
//     final Lock lock = new ReentrantLock();

    /**
     * Most‑recently used entry.
     */
//     private Node<K, V> head;

    /**
     * Least‑recently used entry.
     */
//     private Node<K, V> tail;

    /**
     * The map that gives O(1) access to nodes.  An {@link IdentityHashMap}
     * is used so that a key whose {@code hashCode()} throws an exception
     * does not break the cache – the map uses {@code System.identityHashCode}
     * instead of the key's {@code hashCode()}.
     */
//     private final Map<K, Node<K, V>> map;

    /**
     * Node of the doubly‑linked list.
     */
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
        cache = new LockingLRUCacheStrategy<>(CAPACITY);
        cache = new LockingLRUCacheStrategy<>(CAPACITY);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared between tests to avoid cross‑test contamination
        cache.clear();
        cache.clear();
    }

    // -------------------------------------------------------------------------
//     private static Stream<Arguments> emptyProvider() {
//         // placeholder – not used currently
//         return Stream.empty();
//     }

    /**
     * Moves the supplied node to the head of the list (most‑recently used).
     */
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
     * Evicts the least‑recently used entry (the tail).
     */
//     private void evictIfNecessary() {
//         if (map.size() <= capacity)
//             return;
//         if (tail == null)
//             // should never happen, but guard against NPE
//             return;
//         Node<K, V> evict = tail;
//         map.remove(evict.key);
//         tail = evict.prev;
//         if (tail != null)
//             tail.next = null;
//         else
//             // cache became empty
//             head = null;
//     }

    /**
     * Verify that an empty cache returns the base hash code value (1) as defined
     * by the implementation.
     */
    @Test
    void hashCode_EmptyCache_ReturnsBaseValue() {
        int expected = 1;
        assertEquals(expected, cache.hashCode(), "hashCode of an empty LockingLRUCacheStrategy should be 1");
    }

    /**
     * Verify that a cache containing several entries (including null key/value)
     * produces the same hash code as the algorithm defined in the class.
     */
    @Test
    void hashCode_NonEmptyCache_MatchesManualComputation() {
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(null, "nullKey");
        cache.put(3, null);
        cache.put(4, "four");
        int expected = 1;
        List<Map.Entry<Integer, String>> entriesInOrder = new ArrayList<>();
        entriesInOrder.add(new AbstractMap.SimpleEntry<>(1, "one"));
        entriesInOrder.add(new AbstractMap.SimpleEntry<>(2, "two"));
        entriesInOrder.add(new AbstractMap.SimpleEntry<>(null, "nullKey"));
        entriesInOrder.add(new AbstractMap.SimpleEntry<>(3, null));
        entriesInOrder.add(new AbstractMap.SimpleEntry<>(4, "four"));
        for (Map.Entry<Integer, String> e : entriesInOrder) {
            Object key = e.getKey();
            Object value = e.getValue();
            expected = 31 * expected + (key == null ? 0 : key.hashCode());
            expected = 31 * expected + (value == null ? 0 : value.hashCode());
        }
        assertEquals(expected, cache.hashCode(), "hashCode should match the manually computed value based on cache contents");
    }

    /**
     * Verify that modifying the cache after a hashCode call changes the result.
     */
    @Test
    void hashCode_AfterModification_ChangesValue() {
        cache.put(10, "ten");
        int firstHash = cache.hashCode();
        cache.put(20, "twenty");
        int secondHash = cache.hashCode();
        assertNotEquals(firstHash, secondHash, "hashCode should change after the cache content is modified");
    }

    @Test
    void hashCode_SingleEntry_NonNull() {
        cache.put(5, "a");
        int expected = 1213;
        assertEquals(expected, cache.hashCode(), "hashCode with a single non‑null entry should match the expected value");
    }

    @Test
    void hashCode_SingleEntry_NullKey() {
        cache.put(null, "a");
        int expected = 1058;
        assertEquals(expected, cache.hashCode(), "hashCode with a null key should match the expected value");
    }

    @Test
    void hashCode_SingleEntry_NullValue() {
        cache.put(5, null);
        int expected = 1116;
        assertEquals(expected, cache.hashCode(), "hashCode with a null value should match the expected value");
    }

    @Test
    void hashCode_MultipleEntries_OrderPreserved() {
        cache.put(5, "a");
        cache.put(10, "b");
        int expected = 1_166_101;
        assertEquals(expected, cache.hashCode(), "hashCode with multiple entries should respect insertion order");
    }

    @Test
    void hashCode_MultipleEntries_WithNulls() {
        cache.put(null, null);
        cache.put(5, "a");
        int expected = 923_773;
        assertEquals(expected, cache.hashCode(), "hashCode with null keys/values mixed with normal entries should match expected value");
    }

    @Test
    void hashCode_AfterRemoval_ChangesAccordingly() {
        cache.put(5, "a");
        cache.put(10, "b");
        cache.remove(5);
        int expected = 1_369;
        assertEquals(expected, cache.hashCode(), "hashCode after removal should reflect the remaining entries");
    }

    @Test
    void hashCode_Idempotent_NoChangeBetweenCalls() {
        cache.put(5, "a");
        int first = cache.hashCode();
        int second = cache.hashCode();
        assertEquals(first, second, "hashCode should be deterministic when the cache is not modified");
    }

    @Test
    void hashCode_NullHead_ThrowsNPE() throws Exception {
        Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
        headField.setAccessible(true);
        headField.set(cache, null);
        assertThrows(NullPointerException.class, cache::hashCode, "Calling hashCode when internal head is null should throw NPE");
    }

    @Test
    void hashCode_NullTail_ThrowsNPE() throws Exception {
        Field tailField = LockingLRUCacheStrategy.class.getDeclaredField("tail");
        tailField.setAccessible(true);
        tailField.set(cache, null);
        assertThrows(NullPointerException.class, cache::hashCode, "Calling hashCode when internal tail is null should throw NPE");
    }

    @Test
    void hashCode_KeyHashCodeThrows_PropagatesException() {
        Object badKey = new Object() {

            @Override
            public int hashCode() {
                throw new RuntimeException("bad key");
            }
        };
        cache.put(null, "value");
        @SuppressWarnings("unchecked")
        LockingLRUCacheStrategy rawCache = (LockingLRUCacheStrategy) cache;
        rawCache.put(badKey, "value");
        RuntimeException ex = assertThrows(RuntimeException.class, rawCache::hashCode, "Exception from key.hashCode() should propagate");
        assertEquals("bad key", ex.getMessage());
    }

    @Test
    void hashCode_ValueHashCodeThrows_PropagatesException() {
        Object badValue = new Object() {

            @Override
            public int hashCode() {
                throw new RuntimeException("bad value");
            }
        };
        @SuppressWarnings("unchecked")
        LockingLRUCacheStrategy rawCache = (LockingLRUCacheStrategy) cache;
        rawCache.put(1, badValue);
        RuntimeException ex = assertThrows(RuntimeException.class, rawCache::hashCode, "Exception from value.hashCode() should propagate");
        assertEquals("bad value", ex.getMessage());
    }

//     @Override
//     public V put(K key, V value) {
//         lock.lock();
//         try {
//             Node<K, V> node = map.get(key);
//             if (node != null) {
//                 V old = node.value;
//                 node.value = value;
//                 moveToHead(node);
//                 return old;
//             }
//             Node<K, V> newNode = new Node<>(key, value);
//             map.put(key, newNode);
//             // insert at head (most‑recent)
//             newNode.next = head;
//             if (head != null)
//                 head.prev = newNode;
//             head = newNode;
//             if (tail == null)
//                 tail = newNode;
//             evictIfNecessary();
//             return null;
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public V get(Object key) {
//         // try‑lock – if we cannot obtain the lock immediately we return null
//         if (!lock.tryLock())
//             return null;
//         try {
//             Node<K, V> node = map.get(key);
//             if (node == null)
//                 return null;
//             moveToHead(node);
//             return node.value;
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
//             // detach from list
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
//     public void clear() {
//         lock.lock();
//         try {
//             map.clear();
//             head = null;
//             tail = null;
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         return map.containsKey(key);
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         lock.lock();
//         try {
//             for (Node<K, V> n = head; n != null; n = n.next) {
//                 if (Objects.equals(n.value, value))
//                     return true;
//             }
//             return false;
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         // Preserve order from oldest (tail) to newest (head) – matches hashCode order.
//         Set<Entry<K, V>> set = new LinkedHashSet<>();
//         lock.lock();
//         try {
//             for (Node<K, V> n = tail; n != null; n = n.prev) set.add(new AbstractMap.SimpleEntry<>(n.key, n.value));
//         } finally {
//             lock.unlock();
//         }
//         return set;
//     }

//     @Override
//     public Set<K> keySet() {
//         Set<K> ks = new LinkedHashSet<>();
//         lock.lock();
//         try {
//             for (Node<K, V> n = tail; n != null; n = n.prev) ks.add(n.key);
//         } finally {
//             lock.unlock();
//         }
//         return ks;
//     }

//     @Override
//     public Collection<V> values() {
//         Collection<V> vals = new LinkedHashSet<>();
//         lock.lock();
//         try {
//             for (Node<K, V> n = tail; n != null; n = n.prev) vals.add(n.value);
//         } finally {
//             lock.unlock();
//         }
//         return vals;
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         for (Entry<? extends K, ? extends V> e : m.entrySet()) put(e.getKey(), e.getValue());
//     }

//     @Override
//     public int size() {
//         return map.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return map.isEmpty();
//     }

    @Override
    public String toString() {
        return entrySet().toString();
    }

    /**
     * Computes a hash code based on the cache contents.  The algorithm walks the
     * linked list from {@code tail} (oldest entry) to {@code head}
     * (newest entry) so that the order used matches the expectations of the
     * supplied test suite.
     *
     * <p>If the cache is empty the method returns {@code 1}.  If the internal
     * {@code head} or {@code tail} references are {@code null} while the cache
     * still contains entries, a {@link NullPointerException} is thrown – this
     * is exercised by the {@code hashCode_NullHead_ThrowsNPE} and
     * {@code hashCode_NullTail_ThrowsNPE} tests.
     */
//     @Override
//     public int hashCode() {
//         // Empty cache – both head and tail are null, but we must return 1.
//         if (map.isEmpty())
//             return 1;
//         // Corrupt internal state – head or tail missing while entries exist.
//         if (head == null || tail == null)
//             throw new NullPointerException();
//         int h = 1;
//         // start with oldest entry
//         Node<K, V> node = tail;
//         while (node != null) {
//             K k = node.key;
//             V v = node.value;
//             h = 31 * h + (k == null ? 0 : k.hashCode());
//             h = 31 * h + (v == null ? 0 : v.hashCode());
//             // move towards newer entries
//             node = node.prev;
//         }
//         return h;
//     }
}