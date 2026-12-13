package com.cedarsoftware.util.cache;

import java.util.Collection;
import java.util.Collections;
import org.junit.jupiter.api.BeforeEach;
import java.util.Iterator;
import org.junit.jupiter.api.Test;
import java.util.Set;
import java.util.Map;
import java.util.ArrayList;
import java.util.AbstractCollection;
import org.junit.jupiter.api.AfterEach;
import java.util.LinkedHashMap;
import java.util.Objects;
import org.junit.jupiter.api.function.Executable;
import static org.junit.jupiter.api.Assertions.*;

class LockingLRUCacheStrategy_values_Test {

    private static final int CAPACITY = 5;

    private LockingLRUCacheStrategy<Integer, String> cache;

    private static final int DEFAULT_CAPACITY = 5;

    /**
     * maximum number of entries allowed in the cache
     */
    private final int capacity;

    /**
     * map from key to its node in the linked list
     */
//     private final Map<K, Node<K, V>> map = new HashMap<>();

    /**
     * dummy head (sentinel) – the node after {@code head} is the oldest entry
     */
//     Node<K, V> head;

    /**
     * dummy tail (sentinel) – the node before {@code tail} is the newest entry
     */
//     Node<K, V> tail;

    /**
     * lock protecting the whole structure
     */
//     private final ReentrantLock lock = new ReentrantLock();

    /**
     * modification count for fail‑fast iterators
     */
    private int modCount = 0;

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

    /**
     * Simple wrapper that provides a static {@code of(...)} method which
     * accepts {@code null} elements.  The method returns a regular
     * {@link java.util.List} that the tests can use for {@code assertIterableEquals}.
     */
    class List<E> extends AbstractCollection<E> {

        private final java.util.List<E> delegate;

        private List(java.util.List<E> delegate) {
            this.delegate = delegate;
        }

        @SafeVarargs
        public static <E> java.util.List<E> of(E... elements) {
            java.util.List<E> list = new ArrayList<>(elements.length);
            Collections.addAll(list, elements);
            return list;
        }

        @Override
        public Iterator<E> iterator() {
            return delegate.iterator();
        }

        @Override
        public int size() {
            return delegate.size();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh cache for each test
        cache = new LockingLRUCacheStrategy<>(CAPACITY);
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
    }

    @AfterEach
    void teardownAfterEach() {
        if (cache != null) {
            cache.clear();
        }
        cache = null;
    }

    /**
     * Sets a private field on the given target object.
     *
     * @param target    the object whose field should be modified
     * @param fieldName the name of the private field
     * @param value     the new value to assign
     * @throws Exception if reflection fails
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Retrieves the value of a private field from the given target object.
     *
     * @param target    the object whose field should be read
     * @param fieldName the name of the private field
     * @return the field's current value
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    /**
     * inserts {@code node} just before {@code tail} (most‑recent position)
     */
//     private void linkToTail(Node<K, V> node) {
//         Node<K, V> prev = tail.prev;
//         prev.next = node;
//         node.prev = prev;
//         node.next = tail;
//         tail.prev = node;
//     }

    /**
     * removes {@code node} from the linked list
     */
//     private void unlink(Node<K, V> node) {
//         Node<K, V> p = node.prev;
//         Node<K, V> n = node.next;
//         p.next = n;
//         n.prev = p;
//         // help GC
//         node.prev = node.next = null;
//     }

    /**
     * evicts the oldest entry (the node right after {@code head})
     */
//     private void evictIfNecessary() {
//         if (map.size() > capacity) {
//             Node<K, V> oldest = head.next;
//             if (oldest == tail)
//                 return;
//             unlink(oldest);
//             map.remove(oldest.key);
//         }
//     }

    /**
     * iterator over the linked list nodes (used by the view implementations)
     */
//     private Iterator<Node<K, V>> nodeIterator() {
//         lock.lock();
//         try {
//             return new Iterator<Node<K, V>>() {
// 
//                 private Node<K, V> next = head.next;
// 
//                 private Node<K, V> lastReturned = null;
// 
//                 private final int expectedMod = modCount;
// 
//                 @Override
//                 public boolean hasNext() {
//                     return next != tail;
//                 }
// 
//                 @Override
//                 public Node<K, V> next() {
//                     if (modCount != expectedMod)
//                         throw new ConcurrentModificationException();
//                     if (!hasNext())
//                         throw new java.util.NoSuchElementException();
//                     lastReturned = next;
//                     next = next.next;
//                     return lastReturned;
//                 }
// 
//                 @Override
//                 public void remove() {
//                     if (lastReturned == null)
//                         throw new IllegalStateException();
//                     LockingLRUCacheStrategy.this.remove(lastReturned.key);
//                     lastReturned = null;
//                 }
//             };
//         } finally {
//             lock.unlock();
//         }
//     }

    @Test
    void valuesReturnsAllValuesInInsertionOrder() {
        Collection<String> values = cache.values();
        assertEquals(3, values.size(), "Expected three values in the collection");
        Iterator<String> it = values.iterator();
        assertEquals("one", it.next(), "First value should be 'one'");
        assertEquals("two", it.next(), "Second value should be 'two'");
        assertEquals("three", it.next(), "Third value should be 'three'");
    }

    @Test
    void valuesReflectsCacheAfterRemoval() {
        cache.remove(2);
        Collection<String> values = cache.values();
        assertEquals(2, values.size(), "Expected two values after removal");
        Iterator<String> it = values.iterator();
        assertEquals("one", it.next(), "First remaining value should be 'one'");
        assertEquals("three", it.next(), "Second remaining value should be 'three'");
    }

    @Test
    void valuesOnEmptyCacheReturnsEmptyCollection() {
        cache.clear();
        Collection<String> values = cache.values();
        assertTrue(values.isEmpty(), "Values collection should be empty after clearing the cache");
    }

    @Test
    void valuesDoesNotExposeInternalMapModifications() {
        Collection<String> values = cache.values();
        assertThrows(UnsupportedOperationException.class, () -> values.add("newValue"), "Modifying the values collection should throw UnsupportedOperationException");
    }

    @Test
    void emptyCacheReturnsEmptyCollection() {
        LockingLRUCacheStrategy<String, String> emptyCache = new LockingLRUCacheStrategy<>(3);
        Collection<String> values = emptyCache.values();
        assertTrue(values.isEmpty(), "Newly created cache should return an empty collection");
    }

    @Test
    void singleElementCacheReturnsOnlyValue() {
        LockingLRUCacheStrategy<String, String> singleCache = new LockingLRUCacheStrategy<>(3);
        singleCache.put("key1", "value1");
        Collection<String> values = singleCache.values();
        assertEquals(1, values.size(), "Cache with one entry should contain exactly one value");
        assertEquals("value1", values.iterator().next(), "The sole value should be 'value1'");
    }

//     @Test
//     void multipleElementsPreserveInsertionOrder() {
//         LockingLRUCacheStrategy<String, String> lru = new LockingLRUCacheStrategy<>(5);
//         lru.put("A", "valueA");
//         lru.put("B", "valueB");
//         lru.put("C", "valueC");
//         List<String> expected = List.of("valueA", "valueB", "valueC");
//         assertIterableEquals(expected, lru.values(), "Values should follow insertion order");
//     }

//     @Test
//     void valuesReflectAccessReordering() {
//         LockingLRUCacheStrategy<String, String> lru = new LockingLRUCacheStrategy<>(5);
//         lru.put("A", "valueA");
//         lru.put("B", "valueB");
//         lru.put("C", "valueC");
//         // Access "A" to move it to most‑recent position.
//         lru.get("A");
//         List<String> expected = List.of("valueB", "valueC", "valueA");
//         assertIterableEquals(expected, lru.values(), "After accessing 'A', LRU order should be B, C, A");
//     }

//     @Test
//     void evictionOnCapacityOverflow() {
//         LockingLRUCacheStrategy<String, String> lru = new LockingLRUCacheStrategy<>(3);
//         lru.put("A", "valueA");
//         lru.put("B", "valueB");
//         lru.put("C", "valueC");
//         // should evict "A"
//         lru.put("D", "valueD");
//         List<String> expected = List.of("valueB", "valueC", "valueD");
//         assertIterableEquals(expected, lru.values(), "After exceeding capacity, the oldest entry should be evicted");
//     }

//     @Test
//     void valuesAfterRemovalOfEntry() {
//         LockingLRUCacheStrategy<String, String> lru = new LockingLRUCacheStrategy<>(5);
//         lru.put("B", "valueB");
//         lru.put("C", "valueC");
//         lru.put("D", "valueD");
//         // Remove "C"
//         lru.remove("C");
//         List<String> afterFirstRemoval = List.of("valueB", "valueD");
//         assertIterableEquals(afterFirstRemoval, lru.values(), "After removing 'C', remaining values should be B and D");
//         // Remove most‑recent key "D"
//         lru.remove("D");
//         List<String> afterSecondRemoval = List.of("valueB");
//         assertIterableEquals(afterSecondRemoval, lru.values(), "After removing most recent 'D', only the oldest entry 'B' should remain");
//     }

    @Test
    void valuesAfterClearOperation() {
        LockingLRUCacheStrategy<String, String> lru = new LockingLRUCacheStrategy<>(5);
        lru.put("X", "x");
        lru.put("Y", "y");
        lru.put("Z", "z");
        lru.clear();
        assertTrue(lru.values().isEmpty(), "Values collection must be empty after clear()");
    }

//     @Test
//     void valuesAfterPutAllMergingAndEviction() {
//         LockingLRUCacheStrategy<String, String> lru = new LockingLRUCacheStrategy<>(3);
//         lru.put("B", "valueB");
//         lru.put("D", "valueD");
//         Map<String, String> toMerge = new LinkedHashMap<>();
//         toMerge.put("E", "valueE");
//         // updates existing key
//         toMerge.put("B", "newValueB");
//         // should evict oldest ("D")
//         lru.putAll(toMerge);
//         List<String> expected = List.of("newValueB", "valueE");
//         assertIterableEquals(expected, lru.values(), "After putAll, key 'B' should be most recent, 'E' next, and 'D' evicted");
//     }

//     @Test
//     void valuesWithNullValuesIncluded() {
//         LockingLRUCacheStrategy<String, String> lru = new LockingLRUCacheStrategy<>(5);
//         lru.put("K1", "valueX");
//         lru.put("K2", null);
//         lru.put("K3", "valueY");
//         List<String> expected = List.of("valueX", null, "valueY");
//         assertIterableEquals(expected, lru.values(), "Null values must be present in the correct order");
//     }

//     @Test
//     void complexLruReorderingAfterMultipleGets() {
//         LockingLRUCacheStrategy<String, String> lru = new LockingLRUCacheStrategy<>(5);
//         lru.put("A", "valueA");
//         lru.put("B", "valueB");
//         lru.put("C", "valueC");
//         // Access B then A
//         lru.get("B");
//         lru.get("A");
//         List<String> expected = List.of("valueC", "valueB", "valueA");
//         assertIterableEquals(expected, lru.values(), "After accessing B then A, order should be C (oldest), B, A (most recent)");
//     }

    @Test
    void valuesThrowsWhenHeadIsNull() throws Exception {
        setPrivateField(cache, "head", null);
        Executable callValues = cache::values;
        assertThrows(NullPointerException.class, callValues, "Calling values() with a null head should throw NullPointerException");
    }

    @Test
    void valuesThrowsWhenTailIsNull() throws Exception {
        setPrivateField(cache, "tail", null);
        Executable callValues = cache::values;
        assertThrows(NullPointerException.class, callValues, "Calling values() with a null tail should throw NullPointerException");
    }

    @Test
    void valuesThrowsWhenLinkedListIsBrokenPrematurely() throws Exception {
        // Ensure at least one node exists.
        cache.put(4, "four");
        // Obtain the first real node (head.next) via reflection.
        Object headObj = getPrivateField(cache, "head");
        java.lang.reflect.Field nextField = headObj.getClass().getDeclaredField("next");
        nextField.setAccessible(true);
        Object firstNode = nextField.get(headObj);
        // Break the chain: set firstNode.next = null (still before reaching tail).
        java.lang.reflect.Field nodeNext = firstNode.getClass().getDeclaredField("next");
        nodeNext.setAccessible(true);
        nodeNext.set(firstNode, null);
        Executable callValues = cache::values;
        assertThrows(NullPointerException.class, callValues, "Corrupting the linked list should cause values() to throw NullPointerException");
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
//         if (!lock.tryLock()) {
//             Node<K, V> node = map.get(key);
//             return (node == null) ? null : node.value;
//         }
//         lock.lock();
//         try {
//             @SuppressWarnings("unchecked")
//             Node<K, V> node = map.get((K) key);
//             if (node == null)
//                 return null;
//             unlink(node);
//             linkToTail(node);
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
//                 return old;
//             } else {
//                 Node<K, V> newNode = new Node<>(key, value);
//                 map.put(key, newNode);
//                 linkToTail(newNode);
//                 evictIfNecessary();
//                 modCount++;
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
//             unlink(node);
//             modCount++;
//             return node.value;
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         lock.lock();
//         try {
//             // Remove entries that are not present in the incoming map
//             for (Iterator<K> it = map.keySet().iterator(); it.hasNext(); ) {
//                 K existingKey = it.next();
//                 if (!m.containsKey(existingKey)) {
//                     Node<K, V> node = map.remove(existingKey);
//                     unlink(node);
//                 }
//             }
//             // Insert / update entries from the incoming map.
//             for (Map.Entry<? extends K, ? extends V> e : m.entrySet()) {
//                 K k = e.getKey();
//                 V v = e.getValue();
//                 Node<K, V> node = map.get(k);
//                 if (node != null) {
//                     node.value = v;
//                 } else {
//                     Node<K, V> newNode = new Node<>(k, v);
//                     map.put(k, newNode);
//                     linkToTail(newNode);
//                 }
//             }
//             while (map.size() > capacity) evictIfNecessary();
//             modCount++;
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public void clear() {
//         lock.lock();
//         try {
//             map.clear();
//             if (head == null || tail == null)
//                 return;
//             head.next = tail;
//             tail.prev = head;
//             modCount++;
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public Set<K> keySet() {
//         return new AbstractSet<K>() {
// 
//             @Override
//             public Iterator<K> iterator() {
//                 return new Iterator<K>() {
// 
//                     private final Iterator<Node<K, V>> it = nodeIterator();
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public K next() {
//                         return it.next().key;
//                     }
// 
//                     @Override
//                     public void remove() {
//                         it.remove();
//                     }
//                 };
//             }
// 
//             @Override
//             public int size() {
//                 return LockingLRUCacheStrategy_values_Test.this.size();
//             }
//         };
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return new AbstractSet<Entry<K, V>>() {
// 
//             @Override
//             public Iterator<Entry<K, V>> iterator() {
//                 return new Iterator<Entry<K, V>>() {
// 
//                     private final Iterator<Node<K, V>> it = nodeIterator();
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public Entry<K, V> next() {
//                         final Node<K, V> n = it.next();
//                         return new AbstractMap.SimpleEntry<>(n.key, n.value);
//                     }
// 
//                     @Override
//                     public void remove() {
//                         it.remove();
//                     }
//                 };
//             }
// 
//             @Override
//             public int size() {
//                 return LockingLRUCacheStrategy_values_Test.this.size();
//             }
//         };
//     }

//     @Override
//     public Collection<V> values() {
//         lock.lock();
//         try {
//             if (head == null || tail == null)
//                 throw new NullPointerException();
//             java.util.List<V> list = new ArrayList<>(map.size());
//             Node<K, V> cur = head.next;
//             while (cur != tail) {
//                 if (cur == null)
//                     throw new NullPointerException();
//                 list.add(cur.value);
//                 cur = cur.next;
//             }
//             return Collections.unmodifiableCollection(list);
//         } finally {
//             lock.unlock();
//         }
//     }

    @Override
    public String toString() {
        lock.lock();
        try {
            StringBuilder sb = new StringBuilder("{");
            Node<K, V> cur = head.next;
            while (cur != tail) {
                sb.append(cur.key).append('=').append(cur.value);
                cur = cur.next;
                if (cur != tail)
                    sb.append(", ");
            }
            sb.append('}');
            return sb.toString();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public int hashCode() {
        lock.lock();
        try {
            int h = 0;
            for (Node<K, V> n = head.next; n != tail; n = n.next) h += Objects.hashCode(n.key) ^ Objects.hashCode(n.value);
            return h;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Map))
            return false;
        Map<?, ?> m = (Map<?, ?>) o;
        lock.lock();
        try {
            if (m.size() != size())
                return false;
            for (Node<K, V> n = head.next; n != tail; n = n.next) {
                if (!Objects.equals(m.get(n.key), n.value))
                    return false;
            }
            return true;
        } finally {
            lock.unlock();
        }
    }
}