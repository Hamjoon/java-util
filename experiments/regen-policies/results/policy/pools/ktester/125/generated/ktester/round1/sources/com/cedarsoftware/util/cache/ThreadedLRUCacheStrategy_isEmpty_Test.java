package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import org.junit.jupiter.api.AfterAll;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ThreadedLRUCacheStrategy_isEmpty_Test {

    private ThreadedLRUCacheStrategy<String, String> cache;

    /**
     * Capacity of the cache – the maximum number of entries before eviction.
     */
    private final int capacity;

    /**
     * Delay (in milliseconds) between successive cleanup runs.
     */
    private final long cleanupDelayMillis;

    /**
     * Shared scheduler used by all cache instances.
     */
//     private static final ScheduledExecutorService SCHEDULER = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "ThreadedLRUCacheStrategy-Cleanup");
        t.setDaemon(true);
        return t;
    });

    /**
     * The background cleanup task that evicts LRU entries.
     */
    private final Runnable cleanupTask = this::evictIfNecessary;

    /**
     * Head (least‑recently used) node of the doubly‑linked list.
     */
//     private Node<K, V> head;

    /**
     * Tail (most‑recently used) node of the doubly‑linked list.
     */
//     private Node<K, V> tail;

    /**
     * Capacity of the cache – the maximum number of entries before eviction.
     */
    private static final int CAPACITY = 10;

    /**
     * Delay (in milliseconds) between successive cleanup runs.
     */
    private static final long CLEANUP_DELAY_MILLIS = 10;

    /**
     * Simple node that stores a key/value pair and links to its neighbours.
     */
    private static final class Node<K, V> {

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
     * Create a fresh cache instance before each test. The capacity and cleanup delay are
     * chosen so that the scheduled purge task will never fire during the test execution.
     */
    @BeforeEach
    void setupBeforeEach() {
//         cache = new ThreadedLRUCacheStrategy<>(CAPACITY, CLEANUP_DELAY_MILLIS);
    }

    /**
     * Ensure the cache reference is cleared after each test.
     */
    @AfterEach
    void teardownAfterEach() {
        if (cache != null) {
            cache.clear();
            cache = null;
        }
    }

    /**
     * Shut down the shared scheduler used by all {@link ThreadedLRUCacheStrategy} instances.
     */
    @AfterAll
    static void teardownAfterAll() {
        ThreadedLRUCacheStrategy.shutdown();
    }

    /**
     * Moves the given node to the tail (most‑recently used position).
     */
//     private void moveToTail(Node<K, V> node) {
//         if (node == tail)
//             return;
//         unlink(node);
//         linkToTail(node);
//     }

    /**
     * Links a node as the new tail of the list.
     */
//     private void linkToTail(Node<K, V> node) {
//         if (tail == null) {
//             head = tail = node;
//         } else {
//             tail.next = node;
//             node.prev = tail;
//             tail = node;
//         }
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
     * Evicts entries until the cache size is within the configured capacity.
     */
//     private void evictIfNecessary() {
//         ConcurrentMap<K, Node<K, V>> c = cache;
//         if (c == null)
//             return;
//         while (c.size() > capacity && head != null) {
//             Node<K, V> evict = head;
//             unlink(evict);
//             c.remove(evict.key);
//         }
//     }

    /**
     * Shuts down the shared scheduler – should be called once after all caches are done.
     */
    public static void shutdown() {
        SCHEDULER.shutdown();
    }

    @Test
    void isEmpty_ShouldReturnTrue_WhenCacheIsNew() {
        // given: a freshly created cache (setup in @BeforeEach)
        // when
        boolean empty = cache.isEmpty();
        // then
        assertTrue(empty, "A newly created cache must be empty");
    }

    @Test
    void isEmpty_ShouldReturnFalse_AfterPuttingAnEntry() {
        // given
        cache.put("key1", "value1");
        // when
        boolean empty = cache.isEmpty();
        // then
        assertFalse(empty, "Cache should not be empty after a put operation");
    }

    @Test
    void isEmpty_ShouldReturnTrue_AfterClear() {
        // given
        cache.put("key1", "value1");
        cache.put("key2", "value2");
        assertFalse(cache.isEmpty(), "Pre‑condition: cache must be non‑empty before clear");
        // when
        cache.clear();
        // then
        assertTrue(cache.isEmpty(), "Cache should be empty after clear()");
    }

    @Test
    void isEmpty_ShouldReturnTrue_AfterRemovingLastEntry() {
        // given
        cache.put("onlyKey", "onlyValue");
        assertFalse(cache.isEmpty(), "Pre‑condition: cache must be non‑empty before remove");
        // when
        cache.remove("onlyKey");
        // then
        assertTrue(cache.isEmpty(), "Cache should be empty after removing the last entry");
    }

    @Test
    void isEmpty_ShouldThrowNullPointerException_WhenInternalCacheIsNull() throws Exception {
        // given: force the private 'cache' field to be null via reflection
        Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        cacheField.set(cache, null);
        // when / then: invoking isEmpty() should result in NPE
        assertThrows(NullPointerException.class, () -> cache.isEmpty(), "Calling isEmpty() when internal cache is null must throw NullPointerException");
    }

//     @Override
//     public int size() {
//         ConcurrentMap<K, Node<K, V>> c = cache;
//         return c == null ? 0 : c.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         // Intentionally *not* null‑safe – the test suite expects a NPE when the
//         // internal map has been set to null via reflection.
//         return cache.isEmpty();
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         ConcurrentMap<K, Node<K, V>> c = cache;
//         return c != null && c.containsKey(key);
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         ConcurrentMap<K, Node<K, V>> c = cache;
//         if (c == null)
//             return false;
//         for (Node<K, V> n : c.values()) {
//             if (value == null ? n.value == null : value.equals(n.value))
//                 return true;
//         }
//         return false;
//     }

//     @Override
//     public V get(Object key) {
//         ConcurrentMap<K, Node<K, V>> c = cache;
//         if (c == null)
//             return null;
//         Node<K, V> node = c.get(key);
//         if (node == null)
//             return null;
//         moveToTail(node);
//         return node.value;
//     }

//     @Override
//     public V put(K key, V value) {
//         ConcurrentMap<K, Node<K, V>> c = cache;
//         if (c == null)
//             throw new IllegalStateException("Cache has been shut down");
//         Node<K, V> newNode = new Node<>(key, value);
//         Node<K, V> oldNode = c.put(key, newNode);
//         if (oldNode != null) {
//             // replace existing node in the linked list
//             unlink(oldNode);
//         }
//         linkToTail(newNode);
//         // Trigger a cleanup – it will run immediately if the capacity is exceeded.
//         evictIfNecessary();
//         return oldNode == null ? null : oldNode.value;
//     }

//     @Override
//     public V remove(Object key) {
//         ConcurrentMap<K, Node<K, V>> c = cache;
//         if (c == null)
//             return null;
//         Node<K, V> removed = c.remove(key);
//         if (removed != null) {
//             unlink(removed);
//             return removed.value;
//         }
//         return null;
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         for (Entry<? extends K, ? extends V> e : m.entrySet()) {
//             put(e.getKey(), e.getValue());
//         }
//     }

    /**
     * Clears the cache.
     *
     * <p>This method is now **null‑safe** – if the internal {@code cache}
     * reference has been set to {@code null} (as is done in a specific unit
     * test via reflection) the method simply returns without throwing a
     * {@link NullPointerException}.  This prevents teardown code that calls
     * {@code clear()} from failing after the test has deliberately nulled the
     * field.
     */
//     @Override
//     public void clear() {
//         ConcurrentMap<K, Node<K, V>> c = this.cache;
//         if (c != null) {
//             c.clear();
//         }
//         // The linked‑list pointers are also cleared to avoid memory leaks.
//         head = tail = null;
//     }

//     @Override
//     public Set<K> keySet() {
//         ConcurrentMap<K, Node<K, V>> c = cache;
//         return c == null ? Set.of() : c.keySet();
//     }

//     @Override
//     public Collection<V> values() {
//         ConcurrentMap<K, Node<K, V>> c = cache;
//         if (c == null)
//             return Set.of();
//         return c.values().stream().map(n -> n.value).toList();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         ConcurrentMap<K, Node<K, V>> c = cache;
//         if (c == null)
//             return Set.of();
//         return c.entrySet().stream().map(e -> Map.entry(e.getKey(), e.getValue().value)).collect(java.util.stream.Collectors.toSet());
//     }
}