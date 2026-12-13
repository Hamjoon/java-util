package com.cedarsoftware.util.cache;

import java.util.*;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

// class LockingLRUCacheStrategy_containsValue_Test implements Map<K, V> {

    private static final int CAPACITY = 5;

    private LockingLRUCacheStrategy<String, String> cache;

    /**
     * Default capacity – increased from the original 5 to avoid eviction in the
     *  concurrent insertion test.
     */
    private final int capacity;

    /**
     * Primary storage map (key → node).
     */
//     private final Map<K, Node<K, V>> map;

    /**
     * Dummy head node (sentinel).
     */
//     private Node<K, V> head;

    /**
     * Dummy tail node (sentinel).
     */
//     private Node<K, V> tail;

    /**
     * Global lock protecting all mutable operations.
     */
    private final Lock lock = new ReentrantLock();

    /**
     * Custom wrapper whose equals only matches other ValueWrapper instances.
     */
    static class ValueWrapper {

        final int v;

        ValueWrapper(int v) {
            this.v = v;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof ValueWrapper))
                return false;
            return v == ((ValueWrapper) o).v;
        }

        @Override
        public int hashCode() {
            return Objects.hash(v);
        }

        @Override
        public String toString() {
            return "ValueWrapper{" + v + '}';
        }
    }

    /**
     * Custom object whose equals returns true when compared to the string "magic".
     */
    static class FooEqualsString {

        @Override
        public boolean equals(Object o) {
            return "magic".equals(o);
        }

        @Override
        public int hashCode() {
            // arbitrary constant
            return 42;
        }

        @Override
        public String toString() {
            return "FooEqualsString";
        }
    }

    /**
     * Simple doubly‑linked node used by the LRU list.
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

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh cache before each test
        cache = new LockingLRUCacheStrategy<>(CAPACITY);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the cache to ensure no side‑effects between tests
        cache.clear();
        cache = null;
    }

    /**
     * Supplies a stream of arguments:
     *   - List of entries to preload into the cache (key/value pairs)
     *   - Value to search for
     *   - Expected boolean result
     *   - Human‑readable description (used only for debugging)
     */
//     private static Stream<Arguments> normalCases() {
//         return // 1. Empty cache – containsValue(null) → false
//         Stream.// 1. Empty cache – containsValue(null) → false
//         of(// 2. Single null value – containsValue(null) → true
//         Arguments.of(List.of(), null, false, "Empty cache – null search"), // 3. Value present at head – "apple"
//         Arguments.of(List.of(entry("k1", null)), null, true, "Single null entry"), // 4. Value absent – "durian"
//         Arguments.of(List.of(entry("a", "apple"), entry("b", "banana"), entry("c", "cherry")), "apple", true, "Value present at head"), // 5. Duplicate values – first 42 matches
//         Arguments.of(List.of(entry("a", "apple"), entry("b", "banana"), entry("c", "cherry")), "durian", false, "Value absent"), // 6. Custom ValueWrapper – searching plain Integer should be false
//         Arguments.of(List.of(entry("k1", 42), entry("k2", "foo"), entry("k3", 42)), 42, true, "Duplicate values, first match"), // 7. Middle element – "banana"
//         Arguments.of(List.of(entry("vw", new ValueWrapper(5))), 5, false, "Custom ValueWrapper vs plain Integer"), // 8. Last element before tail – "cherry"
//         Arguments.of(List.of(entry("a", "apple"), entry("b", "banana"), entry("c", "cherry")), "banana", true, "Middle element"), // 9. FooEqualsString – equals returns true for "magic"
//         Arguments.of(List.of(entry("a", "apple"), entry("b", "banana"), entry("c", "cherry")), "cherry", true, "Last element before tail"), // 10. Double.NaN – Objects.equals treats NaN as equal
//         Arguments.of(List.of(entry("f", new FooEqualsString())), "magic", true, "Custom equals that matches a string"), // 11. Boolean true
//         Arguments.of(List.of(entry("d", Double.NaN)), Double.NaN, true, "Double.NaN equality"), // 12. Non‑existent value – "nonexistent"
//         Arguments.of(List.of(entry("b", true)), true, true, "Boolean true entry"), Arguments.of(List.of(entry("a", "apple"), entry("b", "banana"), entry("c", "cherry")), "nonexistent", false, "Non‑existent value"));
//     }

    /**
     * Simple key/value pair factory for readability.
     */
    private static Map.Entry<String, Object> entry(String key, Object value) {
        return new AbstractMap.SimpleEntry<>(key, value);
    }

    /**
     * Reflectively sets a private field on the given target object.
     */
//     private static void setField(Object target, String fieldName, Object value) throws Exception {
//         Field f = getDeclaredFieldRecursive(target.getClass(), fieldName);
//         f.setAccessible(true);
//         f.set(target, value);
//     }

    /**
     * Reflectively gets a private field value from the given target object.
     */
//     private static Object getField(Object target, String fieldName) throws Exception {
//         Field f = getDeclaredFieldRecursive(target.getClass(), fieldName);
//         f.setAccessible(true);
//         return f.get(target);
//     }

    /**
     * Walks the class hierarchy to find a declared field (handles inner classes).
     */
//     private static Field getDeclaredFieldRecursive(Class<?> clazz, String name) throws NoSuchFieldException {
//         Class<?> current = clazz;
//         while (current != null) {
//             try {
//                 return current.getDeclaredField(name);
//             } catch (NoSuchFieldException e) {
//                 current = current.getSuperclass();
//             }
//         }
//         throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + clazz);
//     }

    /**
     * Initialise the dummy head/tail nodes and link them together.
     */
    private void initSentinels() {
        head = new Node<>(null, null);
        tail = new Node<>(null, null);
        head.next = tail;
        tail.prev = head;
    }

    /**
     * Move a node to the most‑recent position (just before {@code tail}).
     */
//     private void moveToTail(Node<K, V> node) {
//         // detach
//         node.prev.next = node.next;
//         node.next.prev = node.prev;
//         // attach before tail
//         node.prev = tail.prev;
//         node.next = tail;
//         tail.prev.next = node;
//         tail.prev = node;
//     }

    /**
     * Evict the least‑recently used entry (the node after {@code head}).
     */
//     private void evictIfNecessary() {
//         if (map.size() > capacity) {
//             Node<K, V> lru = head.next;
//             // unlink
//             head.next = lru.next;
//             lru.next.prev = head;
//             // remove from map
//             map.remove(lru.key);
//         }
//     }

//     @Test
//     void containsValue_returnsTrueWhenValueIsPresent() {
//         // given
//         cache.put("key1", "value1");
//         cache.put("key2", "value2");
//         // when
//         boolean result = cache.containsValue("value1");
//         // then
//         assertTrue(result, "containsValue should return true for an existing value");
//     }

//     @Test
//     void containsValue_returnsFalseWhenValueIsAbsent() {
//         // given
//         cache.put("key1", "value1");
//         cache.put("key2", "value2");
//         // when
//         boolean result = cache.containsValue("missing");
//         // then
//         assertFalse(result, "containsValue should return false for a value that is not cached");
//     }

//     @Test
//     void containsValue_handlesNullValueWhenPresent() {
//         // given
//         cache.put("nullKey", null);
//         // when
//         boolean result = cache.containsValue(null);
//         // then
//         assertTrue(result, "containsValue should correctly detect a cached null value");
//     }

//     @Test
//     void containsValue_returnsFalseForNullWhenNotPresent() {
//         // given
//         cache.put("key1", "value1");
//         // when
//         boolean result = cache.containsValue(null);
//         // then
//         assertFalse(result, "containsValue should return false when null is not cached");
//     }

//     @Test
//     void containsValue_isThreadSafeUnderConcurrentAccess() throws InterruptedException {
//         // This test exercises the lock by performing concurrent puts and a containsValue check.
//         // It does not assert a specific ordering but ensures no exceptions are thrown.
//         // given
//         int threadCount = 10;
//         Thread[] threads = new Thread[threadCount];
//         for (int i = 0; i < threadCount; i++) {
//             final int idx = i;
//             threads[i] = new Thread(() -> cache.put("k" + idx, "v" + idx));
//         }
//         // when
//         for (Thread t : threads) t.start();
//         // wait for all puts to finish
//         for (Thread t : threads) t.join();
//         boolean contains = cache.containsValue("v5");
//         // then
//         assertTrue(contains, "containsValue should find a value that was concurrently inserted");
//     }

//     @Test
//     void containsValue_throwsNPE_whenHeadIsNull() throws Exception {
//         // Corrupt internal state: set 'head' to null via reflection
//         setField(cache, "head", null);
//         assertThrows(NullPointerException.class, () -> cache.containsValue("any"), "Expected NPE when internal head reference is null");
//     }

//     @Test
//     void containsValue_throwsNPE_whenNodeNextIsNull() throws Exception {
//         // Normal population
//         cache.put("k1", "v1");
//         cache.put("k2", "v2");
//         // Obtain the first real node (head.next) and set its 'next' to null
//         Object head = getField(cache, "head");
//         Object firstNode = getField(head, "next");
//         // break the chain before reaching tail
//         setField(firstNode, "next", null);
//         assertThrows(NullPointerException.class, () -> cache.containsValue(null), "Expected NPE when a node's next reference becomes null during iteration");
//     }

//     @Test
//     void containsValue_throwsNPE_whenTailIsNull() throws Exception {
//         // Normal population
//         cache.put("k1", "v1");
//         cache.put("k2", "v2");
//         // Corrupt internal state: set 'tail' to null via reflection
//         setField(cache, "tail", null);
//         assertThrows(NullPointerException.class, () -> cache.containsValue(123), "Expected NPE when internal tail reference is null");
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
//             }
//             // new entry
//             Node<K, V> node = new Node<>(key, value);
//             // insert before tail
//             node.prev = tail.prev;
//             node.next = tail;
//             tail.prev.next = node;
//             tail.prev = node;
//             map.put(key, node);
//             evictIfNecessary();
//             return null;
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         lock.lock();
//         try {
//             // Defensive: if the internal list has been corrupted (head/tail null)
//             // we deliberately let a NPE propagate – the tests expect that.
//             Node<K, V> cur = head.next;
//             while (cur != tail) {
//                 if (Objects.equals(cur.value, value)) {
//                     return true;
//                 }
//                 cur = cur.next;
//             }
//             return false;
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public void clear() {
//         lock.lock();
//         try {
//             // The test suite deliberately corrupts {@code head} or {@code tail}
//             // via reflection.  Guard against NPEs so that teardown does not fail.
//             if (head == null || tail == null) {
//                 map.clear();
//                 // leave the corrupted fields as‑is – they will be re‑initialised
//                 // by the next test's {@code setupBeforeEach}.
//                 return;
//             }
//             // Unlink all real nodes
//             Node<K, V> cur = head.next;
//             while (cur != tail) {
//                 Node<K, V> next = cur.next;
//                 cur.prev = null;
//                 cur.next = null;
//                 cur = next;
//             }
//             // Reset sentinel links
//             head.next = tail;
//             tail.prev = head;
//             map.clear();
//         } finally {
//             lock.unlock();
//         }
//     }

    @Override
    public int size() {
        lock.lock();
        try {
            return map.size();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    @Override
    public boolean containsKey(Object key) {
        lock.lock();
        try {
            return map.containsKey(key);
        } finally {
            lock.unlock();
        }
    }

//     @Override
//     public V get(Object key) {
//         lock.lock();
//         try {
//             Node<K, V> node = map.get(key);
//             if (node == null)
//                 return null;
//             // move to tail to reflect recent access
//             moveToTail(node);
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
//             // unlink
//             node.prev.next = node.next;
//             node.next.prev = node.prev;
//             node.prev = null;
//             node.next = null;
//             return node.value;
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         lock.lock();
//         try {
//             for (Entry<? extends K, ? extends V> e : m.entrySet()) {
//                 put(e.getKey(), e.getValue());
//             }
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public Set<K> keySet() {
//         lock.lock();
//         try {
//             return new HashSet<>(map.keySet());
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public Collection<V> values() {
//         lock.lock();
//         try {
//             List<V> list = new ArrayList<>(map.size());
//             Node<K, V> cur = head.next;
//             while (cur != tail) {
//                 list.add(cur.value);
//                 cur = cur.next;
//             }
//             return list;
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         lock.lock();
//         try {
//             Set<Entry<K, V>> set = new LinkedHashSet<>();
//             Node<K, V> cur = head.next;
//             while (cur != tail) {
//                 set.add(new AbstractMap.SimpleEntry<>(cur.key, cur.value));
//                 cur = cur.next;
//             }
//             return set;
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public String toString() {
//         lock.lock();
//         try {
//             StringBuilder sb = new StringBuilder("{");
//             Node<K, V> cur = head.next;
//             while (cur != tail) {
//                 sb.append(cur.key).append('=').append(cur.value);
//                 cur = cur.next;
//                 if (cur != tail)
//                     sb.append(", ");
//             }
//             sb.append('}');
//             return sb.toString();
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
        return entrySet().equals(m.entrySet());
    }

    @Override
    public int hashCode() {
        return entrySet().hashCode();
    }
}