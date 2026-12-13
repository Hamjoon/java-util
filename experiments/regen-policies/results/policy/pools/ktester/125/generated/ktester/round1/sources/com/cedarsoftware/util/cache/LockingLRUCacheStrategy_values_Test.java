package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collection;
import java.util.ArrayList;
import java.util.Set;
import java.util.Map;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class LockingLRUCacheStrategy_values_Test {

    private static final int DEFAULT_CAPACITY = 10;

    private LockingLRUCacheStrategy<String, String> cache;

    /**
     * Maximum number of entries the cache may hold.
     */
    private final int capacity;

    /**
     * Fast lookup of keys to their list nodes.
     */
//     private final Map<K, Node<K, V>> map;

    /**
     * Global lock protecting all mutable state.
     */
//     private final Lock lock = new ReentrantLock();

    /**
     * Sentinel node representing the LRU (oldest) side.
     */
//     private Node<K, V> head;

    /**
     * Sentinel node representing the MRU (newest) side.
     */
//     private Node<K, V> tail;

    /**
     * Simple doubly‑linked node used by the LRU list.
     */
    private static final class Node<K, V> {

        K key;

        V value;

        Node<K, V> prev;

        Node<K, V> next;

        Node() {
            /* sentinel constructor */
        }

        Node(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh cache for each test so that tests are independent.
        cache = new LockingLRUCacheStrategy<>(DEFAULT_CAPACITY);
        // Create a fresh cache for each test so that tests are independent.
        cache = new LockingLRUCacheStrategy<>(DEFAULT_CAPACITY);
        // fresh cache for each test
        cache = new LockingLRUCacheStrategy<>(DEFAULT_CAPACITY);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the cache – this also releases any internal references.
        if (cache != null) {
            cache.clear();
        }
        cache = null;
        // Explicitly clear the cache – this also releases any internal references.
        if (cache != null) {
            cache.clear();
        }
        cache = null;
        if (cache != null) {
            cache.clear();
        }
        cache = null;
    }

    /**
     * Unlinks a node from its current position in the list.
     */
//     private void unlink(Node<K, V> node) {
//         Node<K, V> prev = node.prev;
//         Node<K, V> next = node.next;
//         if (prev != null)
//             prev.next = next;
//         if (next != null)
//             next.prev = prev;
//         node.prev = node.next = null;
//     }

    /**
     * Links a node just before the {@code tail} sentinel (MRU side).
     */
//     private void linkAtTail(Node<K, V> node) {
//         // If the cache has been corrupted such that {@code tail} is null,
//         // we deliberately let a NullPointerException surface – the test
//         // suite expects this behaviour.
//         Node<K, V> prev = tail.prev;
//         prev.next = node;
//         node.prev = prev;
//         node.next = tail;
//         tail.prev = node;
//     }

    /**
     * Evicts the least‑recently‑used entry (the node after {@code head}).
     */
//     private void evictLRU() {
//         Node<K, V> lru = head.next;
//         if (// should never happen, but guard anyway
//         lru == tail)
//             return;
//         unlink(lru);
//         map.remove(lru.key);
//     }

    @Test
    @DisplayName("values() on an empty cache returns an empty collection")
    void testValuesEmptyCache() {
        Collection<String> values = cache.values();
        assertNotNull(values, "The collection returned by values() must never be null");
        assertTrue(values.isEmpty(), "An empty cache should produce an empty collection of values");
        assertEquals(0, cache.size(), "Cache size must remain unchanged after calling values()");
    }

    @Test
    @DisplayName("values() returns values in insertion order for a non‑evicted cache")
    void testValuesPreservesInsertionOrder() {
        // Arrange – insert three distinct entries
        cache.put("A", "alpha");
        cache.put("B", "bravo");
        cache.put("C", "charlie");
        // Act
        Collection<String> values = cache.values();
        // Assert – collection size and order
        assertEquals(3, values.size(), "Cache should contain three values");
        List<String> actualOrder = new ArrayList<>(values);
        List<String> expectedOrder = List.of("alpha", "bravo", "charlie");
        assertEquals(expectedOrder, actualOrder, "values() must preserve the LRU order, which for a freshly filled cache equals insertion order");
        // Ensure that calling values() does not modify the cache
        assertEquals(3, cache.size(), "Cache size must remain unchanged after calling values()");
    }

    @Test
    @DisplayName("values() reflects eviction when capacity is exceeded")
    void testValuesAfterEviction() {
        // Use a small capacity to force eviction
        int smallCapacity = 2;
        LockingLRUCacheStrategy<String, String> smallCache = new LockingLRUCacheStrategy<>(smallCapacity);
        try {
            // Insert three entries – the first one should be evicted
            smallCache.put("X", "x-ray");
            smallCache.put("Y", "yankee");
            // triggers eviction of "X"
            smallCache.put("Z", "zulu");
            Collection<String> values = smallCache.values();
            // The cache should now contain only the two most recent entries
            assertEquals(smallCapacity, values.size(), "Cache size must equal its configured capacity after eviction");
            List<String> actual = new ArrayList<>(values);
            // "X" should have been removed
            List<String> expected = List.of("yankee", "zulu");
            assertEquals(expected, actual, "values() must reflect the current content of the cache after eviction");
        } finally {
            // Clean up the locally created cache
            smallCache.clear();
        }
    }

    @Test
    @DisplayName("values() throws NullPointerException when internal head is null")
    void testValuesWithNullHead() throws Exception {
        // Force the private 'head' field to null via reflection
        Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
        headField.setAccessible(true);
        headField.set(cache, null);
        // Expect NPE because values() tries to evaluate head.next
        assertThrows(NullPointerException.class, () -> cache.values(), "Calling values() with a null head should throw NullPointerException");
    }

    @Test
    @DisplayName("values() throws NullPointerException when internal tail is null")
    void testValuesWithNullTail() throws Exception {
        // Force the private 'tail' field to null via reflection
        Field tailField = LockingLRUCacheStrategy.class.getDeclaredField("tail");
        tailField.setAccessible(true);
        tailField.set(cache, null);
        // Populate cache so that iteration actually starts
        cache.put("K1", "v1");
        cache.put("K2", "v2");
        // Expect NPE during loop condition evaluation (node != tail)
        assertThrows(NullPointerException.class, () -> cache.values(), "Calling values() with a null tail should throw NullPointerException");
    }

    @Test
    @DisplayName("values() throws NullPointerException when linked list is corrupted (node.next null before tail)")
    void testValuesWithCorruptedLinkedList() throws Exception {
        // Insert a single entry to have a non‑empty list
        cache.put("first", "one");
        // Access the internal Node class and break the list
        Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
        headField.setAccessible(true);
        Object headNode = headField.get(cache);
        // head.next is the first real node; we set its 'next' to null
        Field nextField = headNode.getClass().getDeclaredField("next");
        nextField.setAccessible(true);
        Object firstNode = nextField.get(headNode);
        // break the chain
        nextField.set(firstNode, null);
        // Now values() will encounter a null node.next during iteration
        assertThrows(NullPointerException.class, () -> cache.values(), "Corrupted linked list should cause NullPointerException in values()");
    }

    @Test
    @DisplayName("values() propagates exception thrown by key.hashCode()")
    void testValuesPropagatesExceptionFromKeyHashCode() {
        // Create a key whose hashCode() throws IllegalStateException
        Object badKey = new Object() {

            @Override
            public int hashCode() {
                throw new IllegalStateException("bad hashCode");
            }

            @Override
            public String toString() {
                return "BadKey";
            }
        };
        // Bypass generic type checking with a raw cache
        @SuppressWarnings("unchecked")
        LockingLRUCacheStrategy rawCache = new LockingLRUCacheStrategy(DEFAULT_CAPACITY);
        rawCache.put(badKey, "value");
        // When values() iterates, map.put(node.key, node.value) will invoke badKey.hashCode()
        assertThrows(IllegalStateException.class, rawCache::values, "Exception from key.hashCode() must propagate out of values()");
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
//             Node<K, V> node = map.get(key);
//             if (node == null)
//                 return null;
//             // Move the accessed node to the MRU side.
//             unlink(node);
//             linkAtTail(node);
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
//                 // Move to MRU side.
//                 unlink(existing);
//                 linkAtTail(existing);
//                 return old;
//             }
//             // New entry – create node and insert at MRU side.
//             Node<K, V> node = new Node<>(key, value);
//             map.put(key, node);
//             linkAtTail(node);
//             // Evict if we exceeded capacity.
//             if (map.size() > capacity)
//                 evictLRU();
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
//             unlink(node);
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
//             // Guard against tests that deliberately nullify the sentinels.
//             if (head != null && tail != null) {
//                 head.next = tail;
//                 tail.prev = head;
//             }
//             map.clear();
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public Set<K> keySet() {
//         lock.lock();
//         try {
//             return new LinkedHashSet<>(map.keySet());
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public Collection<V> values() {
//         // The tests expect a NullPointerException when either sentinel is null.
//         if (head == null)
//             throw new NullPointerException("head is null");
//         if (tail == null)
//             throw new NullPointerException("tail is null");
//         lock.lock();
//         try {
//             List<V> list = new ArrayList<>(map.size());
//             for (Node<K, V> node = head.next; node != tail; node = node.next) {
//                 // If the linked list is corrupted (node.next == null before reaching tail)
//                 // a NullPointerException will be thrown on the next loop iteration,
//                 // which is exactly what the corresponding test expects.
//                 list.add(node.value);
//             }
//             return Collections.unmodifiableCollection(list);
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         lock.lock();
//         try {
//             // Build a LinkedHashMap copy to preserve LRU order.
//             LinkedHashMap<K, V> copy = new LinkedHashMap<>(map.size());
//             for (Node<K, V> node = head.next; node != tail; node = node.next) copy.put(node.key, node.value);
//             return Collections.unmodifiableSet(copy.entrySet());
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public String toString() {
//         lock.lock();
//         try {
//             StringBuilder sb = new StringBuilder("{");
//             Node<K, V> node = head.next;
//             while (node != tail) {
//                 sb.append(node.key).append('=').append(node.value);
//                 node = node.next;
//                 if (node != tail)
//                     sb.append(", ");
//             }
//             sb.append('}');
//             return sb.toString();
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public int hashCode() {
//         lock.lock();
//         try {
//             int h = 0;
//             for (Node<K, V> node = head.next; node != tail; node = node.next) h += Objects.hashCode(node.key) ^ Objects.hashCode(node.value);
//             return h;
//         } finally {
//             lock.unlock();
//         }
//     }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Map))
            return false;
        Map<?, ?> m = (Map<?, ?>) o;
        lock.lock();
        try {
            return entrySet().equals(m.entrySet());
        } finally {
            lock.unlock();
        }
    }
}