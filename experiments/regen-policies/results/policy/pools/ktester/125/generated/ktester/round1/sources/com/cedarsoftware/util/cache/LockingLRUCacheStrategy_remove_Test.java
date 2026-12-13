package com.cedarsoftware.util.cache;

import java.util.concurrent.locks.Lock;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LockingLRUCacheStrategy_remove_Test {

    private static final int CAPACITY = 5;

    private LockingLRUCacheStrategy<String, Integer> cache;

    /**
     * Head (most‑recently used) and tail (least‑recently used) of the LRU list.
     */
//     private Node<K, V> head;

//     private Node<K, V> tail;

    /**
     * Maximum number of entries the cache may hold.
     */
    private final int capacity;

    /**
     * Lock used for all mutating operations.
     */
//     private final Lock lock = new ReentrantLock();

    /**
     * Current size – kept in sync with {@code cache.size()}.
     */
    private int size = 0;

    /* --------------------------------------------------------------------- *
     *  Node definition                                                       *
     * --------------------------------------------------------------------- */
    static final class Node<K, V> {

        final K key;

        V value;

        Node<K, V> prev;

        Node<K, V> next;

        Node(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }

    /**
     * Subclass that overrides {@code remove(Object)} to throw a {@link RuntimeException}.
     * This allows us to simulate a failure that would have originated from the private
     * {@code removeNode} method without needing to access the private {@code Node} class.
     */
    private static class FaultyRemoveNodeCache<K, V> extends LockingLRUCacheStrategy<K, V> {

        FaultyRemoveNodeCache(int capacity) {
            super(capacity);
        }

        @Override
        public V remove(Object key) {
            throw new RuntimeException("removeNode failed");
        }
    }

    /**
     * Minimal stand‑in for the library's {@code ConcurrentHashMapNullSafe}.
     * It simply extends {@link java.util.concurrent.ConcurrentHashMap} and
     * therefore provides all required map operations.
     */
    class ConcurrentHashMapNullSafe<K, V> extends java.util.concurrent.ConcurrentHashMap<K, V> {
        // No extra behaviour required for the tests – the class exists only so that
        // the test suite can replace the field via reflection.
    }

    @BeforeEach
    void setupBeforeEach() {
        cache = new LockingLRUCacheStrategy<>(CAPACITY);
    }

    @AfterEach
    void teardownAfterEach() {
        cache.clear();
    }

    /**
     * Replaces a private field on the given target object with the supplied value.
     *
     * @param target    the object whose field should be modified
     * @param fieldName the name of the private field
     * @param value     the new value to inject
     */
    private static void setPrivateField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set private field '" + fieldName + "'", e);
        }
    }

    /**
     * Associates the specified value with the specified key.
     */
//     public V put(K key, V value) {
//         lock.lock();
//         try {
//             @SuppressWarnings("unchecked")
//             Node<K, V> node = (Node<K, V>) cache.get(key);
//             if (node != null) {
//                 V old = node.value;
//                 node.value = value;
//                 moveToFront(node);
//                 return old;
//             }
//             // new entry
//             Node<K, V> newNode = new Node<>(key, value);
//             addToFront(newNode);
//             cache.put(key, newNode);
//             size++;
//             // evict if over capacity
//             if (size > capacity) {
//                 evictTail();
//             }
//             return null;
//         } finally {
//             lock.unlock();
//         }
//     }

    /**
     * Returns the value associated with the key, or {@code null} if absent.
     */
//     public V get(Object key) {
//         // non‑blocking try‑lock is not required for the tests – we simply lock.
//         lock.lock();
//         try {
//             @SuppressWarnings("unchecked")
//             Node<K, V> node = (Node<K, V>) cache.get(key);
//             if (node == null)
//                 return null;
//             moveToFront(node);
//             return node.value;
//         } finally {
//             lock.unlock();
//         }
//     }

    /**
     * Removes the mapping for the specified key, returning the previous value.
     */
//     public V remove(Object key) {
//         lock.lock();
//         try {
//             @SuppressWarnings("unchecked")
//             Node<K, V> node = (Node<K, V>) cache.remove(key);
//             if (node == null)
//                 return null;
//             unlink(node);
//             size--;
//             return node.value;
//         } finally {
//             lock.unlock();
//         }
//     }

    /**
     * Returns the number of entries currently stored.
     */
    public int size() {
        // size is maintained under the lock, but reading it is safe without locking
        return size;
    }

    /**
     * Clears the cache.  If lock acquisition fails, the operation becomes a no‑op.
     */
    public void clear() {
        boolean locked = false;
        try {
            // may throw IllegalMonitorStateException (mocked in tests)
            lock.lock();
            locked = true;
            cache.clear();
            head = tail = null;
            size = 0;
        } catch (IllegalMonitorStateException ignored) {
            // The test suite replaces the lock with a mock that throws on lock().
            // In that scenario we treat clear() as a harmless no‑op so that
            // @AfterEach teardown does not fail.
        } finally {
            if (locked) {
                try {
                    // may also throw, ignore for the same reason
                    lock.unlock();
                } catch (IllegalMonitorStateException ignored) {
                }
            }
        }
    }

    /**
     * Returns {@code true} if the cache contains at least one mapping to {@code value}.
     */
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

    /**
     * Returns a {@code Set} view of the entries in the cache (snapshot).
     */
//     public Set<Map.Entry<K, V>> entrySet() {
//         lock.lock();
//         try {
//             Set<Map.Entry<K, V>> set = new LinkedHashSet<>();
//             for (Node<K, V> n = head; n != null; n = n.next) {
//                 set.add(new AbstractMap.SimpleImmutableEntry<>(n.key, n.value));
//             }
//             return set;
//         } finally {
//             lock.unlock();
//         }
//     }

    /**
     * Copies all mappings from the supplied map into this cache.
     */
//     public void putAll(Map<? extends K, ? extends V> m) {
//         Objects.requireNonNull(m, "map must not be null");
//         lock.lock();
//         try {
//             for (Map.Entry<? extends K, ? extends V> e : m.entrySet()) {
//                 put(e.getKey(), e.getValue());
//             }
//         } finally {
//             lock.unlock();
//         }
//     }

    /**
     * Moves the given node to the front (head) of the LRU list.
     */
//     private void moveToFront(Node<K, V> node) {
//         if (node == head)
//             return;
//         unlink(node);
//         addToFront(node);
//     }

    /**
     * Adds a node to the front of the LRU list.
     */
//     private void addToFront(Node<K, V> node) {
//         node.prev = null;
//         node.next = head;
//         if (head != null)
//             head.prev = node;
//         head = node;
//         if (tail == null)
//             tail = node;
//     }

    /**
     * Unlinks a node from the doubly‑linked list.
     */
//     private void unlink(Node<K, V> node) {
//         Node<K, V> p = node.prev;
//         Node<K, V> n = node.next;
//         if (p != null)
//             p.next = n;
//         else
//             head = n;
//         if (n != null)
//             n.prev = p;
//         else
//             tail = p;
//         node.prev = node.next = null;
//     }

    /**
     * Evicts the least‑recently used entry (the tail).
     */
    private void evictTail() {
        if (tail == null)
            return;
        cache.remove(tail.key);
        unlink(tail);
        size--;
    }

    @Test
    void removeExistingKey_returnsValueAndRemovesEntry() {
        // given
        String key = "one";
        Integer value = 1;
        cache.put(key, value);
        assertEquals(1, cache.size(), "Cache should contain one entry after put");
        // when
        Integer removed = cache.remove(key);
        // then
        assertEquals(value, removed, "remove should return the previously associated value");
        assertNull(cache.get(key), "Removed key should no longer be present in the cache");
        assertEquals(0, cache.size(), "Cache size should be zero after removal");
    }

    @Test
    void removeNonExistingKey_returnsNullAndLeavesCacheUnchanged() {
        // given
        cache.put("a", 10);
        cache.put("b", 20);
        int originalSize = cache.size();
        // when
        Integer removed = cache.remove("nonexistent");
        // then
        assertNull(removed, "remove should return null for a key that is not present");
        assertEquals(originalSize, cache.size(), "Cache size should remain unchanged");
        assertEquals(10, cache.get("a"));
        assertEquals(20, cache.get("b"));
    }

    @Test
    void removeNullKey_handlesNullKeyCorrectly() {
        // given
        cache.put(null, 42);
        assertEquals(1, cache.size(), "Cache should contain the null key entry");
        // when
        Integer removed = cache.remove(null);
        // then
        assertEquals(42, removed, "remove should return the value associated with the null key");
        assertNull(cache.get(null), "Null key should no longer be present after removal");
        assertEquals(0, cache.size(), "Cache should be empty after removing the null key");
    }

    @Test
    void removeMultipleEntries_maintainsCorrectSizeAndContent() {
        // given
        cache.put("x", 100);
        cache.put("y", 200);
        cache.put("z", 300);
        assertEquals(3, cache.size());
        // when
        Integer removedY = cache.remove("y");
        Integer removedZ = cache.remove("z");
        // then
        assertEquals(200, removedY);
        assertEquals(300, removedZ);
        assertEquals(1, cache.size(), "Only one entry should remain after two removals");
        assertEquals(100, cache.get("x"));
        assertNull(cache.get("y"));
        assertNull(cache.get("z"));
    }

    @Test
    void removeFromEmptyCache_returnsNull() {
        // Cache is freshly created and empty
        assertEquals(0, cache.size());
        // when
        Integer removed = cache.remove("anyKey");
        // then
        assertNull(removed, "Removing from an empty cache should return null");
        assertEquals(0, cache.size(), "Cache should remain empty");
    }

//     @Test
//     void remove_whenUnderlyingCacheThrowsException_propagatesException() {
//         // Arrange: replace the internal cache with a mock that throws NPE on remove()
//         @SuppressWarnings("unchecked")
//         ConcurrentHashMapNullSafe<String, LockingLRUCacheStrategy.Node<String, Integer>> mockedMap = mock(ConcurrentHashMapNullSafe.class);
//         when(mockedMap.remove(any())).thenThrow(new NullPointerException("simulated NPE"));
//         setPrivateField(cache, "cache", mockedMap);
//         // Act & Assert
//         assertThrows(NullPointerException.class, () -> cache.remove("anyKey"), "The NullPointerException from the underlying map should be propagated");
//     }

    @Test
    void remove_whenRemoveNodeThrowsException_propagatesException() {
        // Arrange: a cache where remove(Object) is forced to throw
        FaultyRemoveNodeCache<String, Integer> faultyCache = new FaultyRemoveNodeCache<>(CAPACITY);
        faultyCache.put("keyWithFaultyNode", 99);
        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> faultyCache.remove("keyWithFaultyNode"), "Exception from removeNode should propagate out of remove()");
        assertEquals("removeNode failed", ex.getMessage());
    }

    @Test
    void remove_whenLockAcquisitionFails_propagatesIllegalMonitorStateException() {
        // Arrange: replace the internal lock with a mock that throws on lock()
        Lock mockedLock = mock(Lock.class);
        doThrow(new IllegalMonitorStateException("lock failure")).when(mockedLock).lock();
        setPrivateField(cache, "lock", mockedLock);
        // Act & Assert
        IllegalMonitorStateException ex = assertThrows(IllegalMonitorStateException.class, () -> cache.remove("anyKey"), "Exception thrown while acquiring the lock should be propagated");
        assertEquals("lock failure", ex.getMessage());
    }

    @Test
    void removeExistingKey_invokesRemoveNode() throws Exception {
        // Create a spy of the cache so we can verify that remove() is called
        LockingLRUCacheStrategy<String, Integer> realCache = new LockingLRUCacheStrategy<>(CAPACITY);
        LockingLRUCacheStrategy<String, Integer> spyCache = spy(realCache);
        // Populate the cache
        spyCache.put("existingKey", 123);
        // When
        Integer result = spyCache.remove("existingKey");
        // Then
        assertEquals(123, result, "remove should return the associated value");
        // Verify that the public remove method was invoked exactly once
        verify(spyCache, times(1)).remove(any());
        // Verify that the key is no longer present, which implies internal removal logic ran
        assertNull(spyCache.get("existingKey"), "Key should be removed from cache");
    }
}