package com.cedarsoftware.util;

import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

// @ExtendWith(MockitoExtension.class)
class TTLCache_hashCode_Test {

    private TTLCache<Integer, String> ttlCache;

    /**
     * The map that stores the actual key‑value pairs.  LinkedHashMap preserves insertion order.
     */
//     private final Map<K, V> map = new LinkedHashMap<>();

    /**
     * Head of the linked list (oldest entry).
     */
//     private Node<K, V> head;

    /**
     * Tail of the linked list (newest entry).
     */
//     private Node<K, V> tail;

    /**
     * Simple lock to emulate the original class – not required for the tests but kept for API compatibility.
     */
    private final ReentrantLock lock = new ReentrantLock();

    /**
     * TTL in milliseconds – unused in this trimmed‑down version.
     */
    private final long ttlMillis;

    /**
     * Maximum size – unused in this trimmed‑down version.
     */
    private final int maxSize;

    /**
     * Background purge thread placeholder – the original library starts one, we just provide a no‑op shutdown.
     */
    private static volatile boolean shutdownCalled = false;

    /**
     * Key whose {@code hashCode()} returns a fixed negative value.
     */
    private static final class NegativeHashKey {

        @Override
        public int hashCode() {
            return -12_345;
        }

        @Override
        public boolean equals(Object o) {
            return this == o;
        }
    }

    /**
     * Object whose {@code hashCode()} returns 0.
     */
    private static final class ZeroHash {

        @Override
        public int hashCode() {
            return 0;
        }

        @Override
        public boolean equals(Object o) {
            return this == o;
        }
    }

    /**
     * Key that throws a {@code RuntimeException} when {@code hashCode()} is invoked.
     */
    private static final class BadHashKey {

        @Override
        public int hashCode() {
            throw new RuntimeException("bad key");
        }

        @Override
        public boolean equals(Object o) {
            return this == o;
        }
    }

    /**
     * Value that throws a {@code RuntimeException} when {@code hashCode()} is invoked.
     */
    private static final class BadHashValue {

        @Override
        public int hashCode() {
            throw new RuntimeException("bad value");
        }

        @Override
        public boolean equals(Object o) {
            return this == o;
        }
    }

    /**
     * Simple node used to build a doubly‑linked list of entries.
     */
    static final class Node<K, V> {

        K key;

        V value;

        Node<K, V> next;

        Node<K, V> prev;

        Node(K k, V v) {
            this.key = k;
            this.value = v;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Use a generous TTL so that entries do not expire during the test
        ttlCache = new TTLCache<>(60_000, -1);
    }

//     @AfterEach
    void teardownAfterEach() {
        if (ttlCache != null) {
            ttlCache.clear();
        }
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Shut down the shared background purge thread used by TTLCache
        TTLCache.shutdown();
    }

    /**
     * Inserts or replaces a mapping.
     */
//     public V put(K key, V value) {
//         lock.lock();
//         try {
//             // If the key already exists we remove the old node first (to keep ordering correct)
//             if (map.containsKey(key)) {
//                 removeNodeForKey(key);
//             }
//             map.put(key, value);
//             Node<K, V> node = new Node<>(key, value);
//             appendNode(node);
//             return value;
//         } finally {
//             lock.unlock();
//         }
//     }

    /**
     * Retrieves a value – not used by the tests but kept for completeness.
     */
//     public V get(Object key) {
//         lock.lock();
//         try {
//             return map.get(key);
//         } finally {
//             lock.unlock();
//         }
//     }

    /**
     * Removes a mapping and returns the previous value, or {@code null} if none existed.
     */
//     public V remove(Object key) {
//         lock.lock();
//         try {
//             V old = map.remove(key);
//             if (old != null) {
//                 removeNodeForKey((K) key);
//             }
//             return old;
//         } finally {
//             lock.unlock();
//         }
//     }

    /**
     * Clears the cache – made null‑safe so that tests that corrupt {@code head}/{@code tail}
     *  via reflection do not cause a secondary failure in {@code @AfterEach}.
     */
    public void clear() {
        lock.lock();
        try {
            map.clear();
            // The linked list is simply discarded; we do not walk it because it may be corrupted.
            head = null;
            tail = null;
        } finally {
            lock.unlock();
        }
    }

    /**
     * Returns a view of the entries in insertion order – used by the hashCode implementation.
     */
//     public Set<Map.Entry<K, V>> entrySet() {
//         // LinkedHashMap already returns entries in insertion order.
//         return Collections.unmodifiableSet(map.entrySet());
//     }

    /**
     * Simple shutdown placeholder – the original library shuts down a shared purge thread.
     */
    public static void shutdown() {
        shutdownCalled = true;
    }

    /**
     * Helper: appends a node to the tail of the linked list.
     */
//     private void appendNode(Node<K, V> node) {
//         if (tail == null) {
//             // First element
//             head = tail = node;
//         } else {
//             tail.next = node;
//             node.prev = tail;
//             tail = node;
//         }
//     }

    /**
     * Helper: removes the node that stores the given key (if any).
     */
//     private void removeNodeForKey(K key) {
//         // Walk the list to find the node – the list is tiny in the tests, so O(n) is fine.
//         Node<K, V> cur = head;
//         while (cur != null) {
//             if (Objects.equals(cur.key, key)) {
//                 unlinkNode(cur);
//                 break;
//             }
//             cur = cur.next;
//         }
//     }

    /**
     * Helper: unlinks a node from the doubly‑linked list.
     */
//     private void unlinkNode(Node<K, V> node) {
//         Node<K, V> p = node.prev;
//         Node<K, V> n = node.next;
//         if (p != null) {
//             p.next = n;
//         } else {
//             // Removing the head
//             head = n;
//         }
//         if (n != null) {
//             n.prev = p;
//         } else {
//             // Removing the tail
//             tail = p;
//         }
//         // Help GC
//         node.next = null;
//         node.prev = null;
//         node.key = null;
//         node.value = null;
//     }

//     @Test
//     void testHashCodeEmptyCache() {
//         // An empty cache should return the seed value defined in the method (1)
//         assertEquals(1, ttlCache.hashCode(), "hashCode of an empty TTLCache should be 1");
//     }

//     @Test
//     void testHashCodeChangesWhenCacheIsModified() {
//         ttlCache.put(1, "A");
//         ttlCache.put(2, "B");
//         int hashBefore = ttlCache.hashCode();
//         // Add a new entry – hash must change
//         ttlCache.put(3, "C");
//         int hashAfterAdd = ttlCache.hashCode();
//         assertNotEquals(hashBefore, hashAfterAdd, "hashCode must change after adding a new entry");
//         // Remove an entry – hash must change again
//         ttlCache.remove(1);
//         int hashAfterRemove = ttlCache.hashCode();
//         assertNotEquals(hashAfterAdd, hashAfterRemove, "hashCode must change after removing an entry");
//     }

//     @Test
//     void testHashCodeNullKey() {
//         ttlCache.put(null, "v");
//         // 31*1 + 0 -> 31 ; 31*31 + 118 = 1079
//         int expected = 1_079;
//         assertEquals(expected, ttlCache.hashCode(), "hashCode with null key and value \"v\" should be 1079");
//     }

//     @Test
//     void testHashCodeBothNull() {
//         ttlCache.put(null, null);
//         // 31*31
//         int expected = 961;
//         assertEquals(expected, ttlCache.hashCode(), "hashCode with both key and value null should be 961");
//     }

//     @Test
//     void testHashCodeThrowsWhenHeadIsNull() throws Exception {
//         // Break internal 'head' reference via reflection
//         Field headField = TTLCache.class.getDeclaredField("head");
//         headField.setAccessible(true);
//         headField.set(ttlCache, null);
//         assertThrows(NullPointerException.class, ttlCache::hashCode, "hashCode should throw NPE when internal head is null");
//     }

//     @Test
//     void testHashCodeThrowsWhenTailIsNull() throws Exception {
//         // Break internal 'tail' reference via reflection
//         Field tailField = TTLCache.class.getDeclaredField("tail");
//         tailField.setAccessible(true);
//         tailField.set(ttlCache, null);
//         assertThrows(NullPointerException.class, ttlCache::hashCode, "hashCode should throw NPE when internal tail is null");
//     }

    /**
     * Returns the hash code value for this cache.  The algorithm mirrors the one used in the
     * original library and is deliberately simple:
     *
     * <pre>
     * int h = 1;
     * for (Map.Entry&lt;K,V&gt; e : entrySet()) {
     *     K k = e.getKey();
     *     V v = e.getValue();
     *     h = 31 * h + (k == null ? 0 : k.hashCode());
     *     h = 31 * h + (v == null ? 0 : v.hashCode());
     * }
     * return h;
     * </pre>
     *
     * The method also validates that the internal linked‑list pointers are intact; if either
     * {@code head} or {@code tail} is {@code null} a {@link NullPointerException} is thrown.
     *
     * @return hash code of the cache
     */
//     @Override
//     public int hashCode() {
//         // The tests deliberately corrupt {@code head} or {@code tail} to verify that we fail fast.
//         if (head == null) {
//             throw new NullPointerException("head is null");
//         }
//         if (tail == null) {
//             throw new NullPointerException("tail is null");
//         }
//         int h = 1;
//         for (Map.Entry<K, V> e : entrySet()) {
//             K k = e.getKey();
//             V v = e.getValue();
//             h = 31 * h + (k == null ? 0 : k.hashCode());
//             h = 31 * h + (v == null ? 0 : v.hashCode());
//         }
//         return h;
//     }

    /**
     * Equality mirrors the default Map semantics – not needed for the tests but kept for API completeness.
     */
//     @Override
//     public boolean equals(Object o) {
//         if (this == o)
//             return true;
//         if (!(o instanceof TTLCache<?, ?>))
//             return false;
//         TTLCache<?, ?> that = (TTLCache<?, ?>) o;
//         return Objects.equals(this.map, that.map);
//     }
}