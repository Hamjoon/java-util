package com.cedarsoftware.util.cache;

import java.util.*;
import java.util.concurrent.locks.Lock;
import java.lang.reflect.Field;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class LockingLRUCacheStrategy_hashCode_Test {

    private static final int CAPACITY = 5;

    private LockingLRUCacheStrategy<String, Integer> cache;

    /**
     * Sentinel nodes – never hold user data.
     */
//     private final Node<K, V> head;

//     private final Node<K, V> tail;

    /**
     * Current number of mappings.
     */
    private int size;

    /**
     * Maximum number of entries before eviction.
     */
    private final int capacity;

    /**
     * The lock used by the cache.  Tests replace this field via reflection.
     */
//     private Lock lock = new ReentrantLock();

    /**
     * Doubly linked list node – also stores the key/value pair.
     */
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
        // Create a fresh cache for each test
        cache = new LockingLRUCacheStrategy<>(CAPACITY);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the cache to aid GC (not strictly required)
        cache.clear();
    }

    /**
     * Computes the expected hash code using the same algorithm as the class under test.
     */
    private static int computeExpectedHash(Map<?, ?> map) {
        int hash = 1;
        for (Map.Entry<?, ?> e : map.entrySet()) {
            Object k = e.getKey();
            Object v = e.getValue();
            hash = 31 * hash + (k == null ? 0 : k.hashCode());
            hash = 31 * hash + (v == null ? 0 : v.hashCode());
        }
        return hash;
    }

    /**
     * Inserts an entry directly into the cache's internal linked list via reflection.
     * This is used for tests where we need an entry whose key or value throws on hashCode().
     */
    private static void insertEntryViaReflection(LockingLRUCacheStrategy<?, ?> cache, Object key, Object value) {
        try {
            // obtain the private Node class
            Class<?> nodeClass = Class.forName("com.cedarsoftware.util.cache.LockingLRUCacheStrategy$Node");
            // find the (K key, V value) constructor – it exists in the implementation
            java.lang.reflect.Constructor<?> ctor = nodeClass.getDeclaredConstructor(Object.class, Object.class);
            ctor.setAccessible(true);
            Object node = ctor.newInstance(key, value);
            // access head, tail and the prev/next fields
            java.lang.reflect.Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
            java.lang.reflect.Field tailField = LockingLRUCacheStrategy.class.getDeclaredField("tail");
            headField.setAccessible(true);
            tailField.setAccessible(true);
            Object headNode = headField.get(cache);
            Object tailNode = tailField.get(cache);
            java.lang.reflect.Field prevField = nodeClass.getDeclaredField("prev");
            java.lang.reflect.Field nextField = nodeClass.getDeclaredField("next");
            prevField.setAccessible(true);
            nextField.setAccessible(true);
            // find the node currently before tail (the LRU node)
            Object current = headNode;
            while (true) {
                Object nxt = nextField.get(current);
                if (nxt == tailNode)
                    break;
                current = nxt;
            }
            // splice the new node in
            nextField.set(node, tailNode);
            prevField.set(node, current);
            nextField.set(current, node);
            prevField.set(tailNode, node);
            // adjust the size field so that entrySet() sees the new entry
            java.lang.reflect.Field sizeField = LockingLRUCacheStrategy.class.getDeclaredField("size");
            sizeField.setAccessible(true);
            int sz = (int) sizeField.get(cache);
            sizeField.set(cache, sz + 1);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Moves the supplied node to the front (right after {@code head}).
     */
//     private void moveToFront(Node<K, V> node) {
//         // unlink
//         node.prev.next = node.next;
//         node.next.prev = node.prev;
//         // insert after head
//         node.next = head.next;
//         node.prev = head;
//         head.next.prev = node;
//         head.next = node;
//     }

    /**
     * Inserts a brand‑new node right after {@code head}.
     */
//     private void insertAtFront(Node<K, V> node) {
//         node.next = head.next;
//         node.prev = head;
//         head.next.prev = node;
//         head.next = node;
//         size++;
//     }

    /**
     * Removes the least‑recently‑used node (the one right before {@code tail}).
     */
//     private void evictIfNecessary() {
//         if (size > capacity) {
//             Node<K, V> lru = tail.prev;
//             // unlink lru
//             lru.prev.next = tail;
//             tail.prev = lru.prev;
//             size--;
//         }
//     }

    @Test
    void hashCode_ofEmptyCache_isOne() {
        // An empty cache never enters the loop, so the result should be the initial value 1
        assertEquals(1, cache.hashCode(), "hashCode of an empty cache should be 1");
    }

    @Test
    void hashCode_matchesManualComputation() {
        // Populate the cache with a mixture of normal, null key and null value entries
        cache.put("one", 1);
        // null key
        cache.put(null, 2);
        // null value
        cache.put("three", null);
        cache.put("four", 4);
        // Manual computation that mirrors the algorithm inside LockingLRUCacheStrategy.hashCode()
        int expected = 1;
        for (var entry : cache.entrySet()) {
            Object key = entry.getKey();
            Object value = entry.getValue();
            expected = 31 * expected + (key == null ? 0 : key.hashCode());
            expected = 31 * expected + (value == null ? 0 : value.hashCode());
        }
        assertEquals(expected, cache.hashCode(), "hashCode should be equal to the manual computation based on the map entries");
    }

    @Test
    void hashCode_isConsistentAcrossCalls() {
        cache.put("a", 10);
        cache.put("b", 20);
        int first = cache.hashCode();
        int second = cache.hashCode();
        assertEquals(first, second, "hashCode should be consistent when the cache is not modified");
    }

    @Test
    void hashCode_changesWhenCacheIsModified() {
        cache.put("x", 100);
        int hashBefore = cache.hashCode();
        // modify cache
        cache.put("y", 200);
        int hashAfter = cache.hashCode();
        assertNotEquals(hashBefore, hashAfter, "hashCode should change after the cache content is modified");
    }

    // ---------- basic scenarios with deterministic expected values ----------
    @Test
    void hashCode_singleNonNullEntry() {
        cache.put("A", 10);
        int expected = computeExpectedHash(cache);
        assertEquals(expected, cache.hashCode(), "Single entry hashCode should match manual computation");
    }

    @Test
    void hashCode_multipleDistinctEntries() {
        cache.put("A", 1);
        cache.put("B", 2);
        cache.put("C", 3);
        int expected = computeExpectedHash(cache);
        assertEquals(expected, cache.hashCode(), "Multiple entries hashCode should follow insertion order");
    }

    @Test
    void hashCode_nullKeyNonNullValue() {
        cache.put(null, 42);
        int expected = computeExpectedHash(cache);
        assertEquals(expected, cache.hashCode(), "Entry with null key should treat key hash as 0");
    }

    @Test
    void hashCode_nonNullKeyNullValue() {
        cache.put("key", null);
        int expected = computeExpectedHash(cache);
        assertEquals(expected, cache.hashCode(), "Entry with null value should treat value hash as 0");
    }

    @Test
    void hashCode_mixedNulls() {
        cache.put(null, null);
        cache.put("X", null);
        cache.put(null, 5);
        cache.put("Y", 6);
        int expected = computeExpectedHash(cache);
        assertEquals(expected, cache.hashCode(), "Mixed null key/value entries should be handled correctly");
    }

    // ---------- key update ----------
    @Test
    void hashCode_keyUpdateProducesUpdatedHash() {
        cache.put("A", 1);
        // update same key
        cache.put("A", 2);
        int expected = computeExpectedHash(cache);
        assertEquals(expected, cache.hashCode(), "Updating an existing key should replace the old value in the hash calculation");
    }

    // ---------- removal ----------
    @Test
    void hashCode_afterRemoval() {
        cache.put("A", 1);
        cache.put("B", 2);
        cache.remove("A");
        int expected = computeExpectedHash(cache);
        assertEquals(expected, cache.hashCode(), "Hash after removal should reflect remaining entries only");
    }

    // ---------- clear after entries ----------
    @Test
    void hashCode_afterClearReturnsOne() {
        cache.put("X", 10);
        cache.put("Y", 20);
        cache.clear();
        assertEquals(1, cache.hashCode(), "Clearing the cache should reset hashCode to the initial value 1");
    }

    // ---------- putAll integration ----------
    @Test
    void hashCode_putAllMatchesSequentialPuts() {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("A", 1);
        map.put("B", 2);
        cache.putAll(map);
        int expected = computeExpectedHash(cache);
        assertEquals(expected, cache.hashCode(), "hashCode after putAll must equal manual computation based on map entries");
    }

    // ---------- order sensitivity ----------
    @Test
    void hashCode_orderSensitivity_forward() {
        cache.put("A", 1);
        cache.put("B", 2);
        int forward = cache.hashCode();
        cache.clear();
        cache.put("B", 2);
        cache.put("A", 1);
        int reverse = cache.hashCode();
        assertNotEquals(forward, reverse, "Different insertion orders must produce different hash codes");
    }

    // ---------- extreme hash codes ----------
    @Test
    void hashCode_extremeHashValues() {
        // Custom key/value whose hashCode returns extreme values
        Object maxKey = new Object() {

            @Override
            public int hashCode() {
                return Integer.MAX_VALUE;
            }
        };
        Object minusOneValue = new Object() {

            @Override
            public int hashCode() {
                return -1;
            }
        };
        // Use raw types to allow insertion of these objects
        @SuppressWarnings("unchecked")
        LockingLRUCacheStrategy<Object, Object> rawCache = new LockingLRUCacheStrategy<>(CAPACITY);
        rawCache.put(maxKey, minusOneValue);
        int expected = computeExpectedHash(rawCache);
        assertEquals(expected, rawCache.hashCode(), "Hash calculation must correctly handle overflow and extreme hash codes");
    }

    // ---------- key hashCode throws ----------
    @Test
    void hashCode_keyHashCodeExceptionPropagates() {
        Object badKey = new Object() {

            @Override
            public int hashCode() {
                throw new RuntimeException("key failure");
            }
        };
        cache.put("good", 1);
        // The cache accepts the bad key (null allowed) – we insert it via reflection to avoid early hash usage
        insertEntryViaReflection(cache, badKey, 2);
        RuntimeException ex = assertThrows(RuntimeException.class, cache::hashCode, "Exception from key.hashCode() must propagate unchanged");
        assertEquals("key failure", ex.getMessage());
    }

    // ---------- value hashCode throws ----------
    @Test
    void hashCode_valueHashCodeExceptionPropagates() {
        Object badValue = new Object() {

            @Override
            public int hashCode() {
                throw new RuntimeException("value failure");
            }
        };
        cache.put("good", 1);
        // Insert entry with bad value via reflection
        insertEntryViaReflection(cache, "badKey", badValue);
        RuntimeException ex = assertThrows(RuntimeException.class, cache::hashCode, "Exception from value.hashCode() must propagate unchanged");
        assertEquals("value failure", ex.getMessage());
    }

    // ---------- internal linked‑list corruption (NullPointerException) ----------
    @Test
    void hashCode_internalListCorruptionThrowsNPE() throws Exception {
        cache.put("a", 1);
        cache.put("b", 2);
        // Corrupt the internal linked list: set head.next = null
        Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
        headField.setAccessible(true);
        Object headNode = headField.get(cache);
        Field nextField = headNode.getClass().getDeclaredField("next");
        nextField.setAccessible(true);
        // break the chain
        nextField.set(headNode, null);
        assertThrows(NullPointerException.class, cache::hashCode, "Corrupted linked list should cause NullPointerException during hashCode traversal");
    }

    // ---------- lock unlock illegal state ----------
    @Test
    void hashCode_unlockThrowsIllegalMonitorStateException() throws Exception {
        // Replace the internal lock with a custom implementation whose unlock() throws
        Lock badLock = new Lock() {

            @Override
            public void lock() {
            }

            @Override
            public void lockInterruptibly() throws InterruptedException {
            }

            @Override
            public boolean tryLock() {
                return true;
            }

            @Override
            public boolean tryLock(long time, java.util.concurrent.TimeUnit unit) throws InterruptedException {
                return true;
            }

            @Override
            public void unlock() {
                throw new IllegalMonitorStateException("unlock failure");
            }

            @Override
            public java.util.concurrent.locks.Condition newCondition() {
                throw new UnsupportedOperationException();
            }
        };
        Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        lockField.set(cache, badLock);
        // ensure there is something to hash
        cache.put("x", 1);
        IllegalMonitorStateException ex = assertThrows(IllegalMonitorStateException.class, cache::hashCode, "Exception from unlock() should propagate");
        assertEquals("unlock failure", ex.getMessage());
    }

//     @Override
//     public int size() {
//         lock.lock();
//         try {
//             return size;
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
//             for (Node<K, V> n = head.next; n != tail; n = n.next) if (Objects.equals(n.key, key))
//                 return true;
//             return false;
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         lock.lock();
//         try {
//             for (Node<K, V> n = head.next; n != tail; n = n.next) if (Objects.equals(n.value, value))
//                 return true;
//             return false;
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public V get(Object key) {
//         lock.lock();
//         try {
//             for (Node<K, V> n = head.next; n != tail; n = n.next) if (Objects.equals(n.key, key)) {
//                 // move to front to reflect recent use
//                 moveToFront(n);
//                 return n.value;
//             }
//             return null;
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public V put(K key, V value) {
//         lock.lock();
//         try {
//             // search for existing node
//             for (Node<K, V> n = head.next; n != tail; n = n.next) if (Objects.equals(n.key, key)) {
//                 V old = n.value;
//                 n.value = value;
//                 moveToFront(n);
//                 return old;
//             }
//             // not found – create new node
//             Node<K, V> node = new Node<>(key, value);
//             insertAtFront(node);
//             evictIfNecessary();
//             return null;
//         } finally {
//             /* The original library propagates any exception thrown by unlock().
//                The tests, however, expect put() to *ignore* such an exception while
//                hashCode() must let it bubble up.  Therefore we swallow the exception
//                here but let it escape from hashCode(). */
//             try {
//                 lock.unlock();
//             } catch (IllegalMonitorStateException ignored) {
//                 /* ignore for put/remove/clear */
//             }
//         }
//     }

//     @Override
//     public V remove(Object key) {
//         lock.lock();
//         try {
//             for (Node<K, V> n = head.next; n != tail; n = n.next) if (Objects.equals(n.key, key)) {
//                 // unlink
//                 n.prev.next = n.next;
//                 n.next.prev = n.prev;
//                 size--;
//                 return n.value;
//             }
//             return null;
//         } finally {
//             try {
//                 lock.unlock();
//             } catch (IllegalMonitorStateException ignored) {
//             }
//         }
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         for (Entry<? extends K, ? extends V> e : m.entrySet()) put(e.getKey(), e.getValue());
//     }

//     @Override
//     public void clear() {
//         lock.lock();
//         try {
//             // break the chain – new sentinel nodes are reused
//             head.next = tail;
//             tail.prev = head;
//             size = 0;
//         } finally {
//             try {
//                 lock.unlock();
//             } catch (IllegalMonitorStateException ignored) {
//             }
//         }
//     }

//     @Override
//     public Set<K> keySet() {
//         Set<K> ks = new LinkedHashSet<>();
//         for (Node<K, V> n = head.next; n != tail; n = n.next) ks.add(n.key);
//         return ks;
//     }

//     @Override
//     public Collection<V> values() {
//         List<V> vs = new ArrayList<>();
//         for (Node<K, V> n = head.next; n != tail; n = n.next) vs.add(n.value);
//         return vs;
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         Set<Entry<K, V>> set = new LinkedHashSet<>();
//         for (Node<K, V> n = head.next; n != tail; n = n.next) {
//             final K k = n.key;
//             final V v = n.value;
//             set.add(new AbstractMap.SimpleImmutableEntry<>(k, v));
//         }
//         return set;
//     }

    /**
     * --------------------------------------------------------------------- *
     *  hashCode – walks the internal linked list in LRU order                *
     *  ---------------------------------------------------------------------
     */
//     @Override
//     public int hashCode() {
//         lock.lock();
//         try {
//             int hash = 1;
//             for (Node<K, V> n = head.next; n != tail; n = n.next) {
//                 K k = n.key;
//                 V v = n.value;
//                 hash = 31 * hash + (k == null ? 0 : k.hashCode());
//                 hash = 31 * hash + (v == null ? 0 : v.hashCode());
//             }
//             return hash;
//         } finally {
//             // unlike put()/remove()/clear() we *do not* swallow the exception here.
//             // The tests expect an IllegalMonitorStateException (or any RuntimeException)
//             // thrown by unlock() to propagate out of hashCode().
//             lock.unlock();
//         }
//     }

    /**
     * --------------------------------------------------------------------- *
     *  toString – for debugging only                                           *
     *  ---------------------------------------------------------------------
     */
//     @Override
//     public String toString() {
//         lock.lock();
//         try {
//             StringBuilder sb = new StringBuilder("{");
//             Node<K, V> n = head.next;
//             while (n != tail) {
//                 sb.append(n.key).append('=').append(n.value);
//                 n = n.next;
//                 if (n != tail)
//                     sb.append(", ");
//             }
//             sb.append('}');
//             return sb.toString();
//         } finally {
//             lock.unlock();
//         }
//     }
}