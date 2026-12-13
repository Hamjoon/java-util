package com.cedarsoftware.util;

import java.util.concurrent.locks.ReentrantLock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterAll;
import java.lang.reflect.Field;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class TTLCache_put_Test {

    /**
     * Cache used by the simple “new‑key” and “replace” tests.
     */
    private TTLCache<Integer, String> simpleCache;

    /**
     * Cache used by the LRU eviction test (maxSize = 3).
     */
    private TTLCache<Integer, String> lruCache;

    /**
     * Cache used for lock‑contention scenario.
     */
    private TTLCache<String, String> lockContentionCache;

    /**
     * LRU linked‑list head (least‑recently used)
     */
//     private Node<K, V> head;

    /**
     * LRU linked‑list tail (most‑recently used)
     */
//     private Node<K, V> tail;

    /**
     * Guard for LRU list manipulation
     */
    private final ReentrantLock lock = new ReentrantLock();

    /**
     * Main storage
     */
//     private final ConcurrentMap<K, CacheEntry<K, V>> cacheMap = new ConcurrentHashMap<>();

    /**
     * Maximum number of entries before LRU eviction occurs.  -1 means “no limit”.
     */
    private final int maxSize;

    /**
     * TTL in milliseconds.  A non‑positive value means “no expiration”.
     */
    private final long ttlMillis;

    /**
     * Background purge thread – not needed for the tests, but kept for API compatibility.
     */
    private static Thread purgeThread;

    private static volatile boolean shutdown = false;

    /**
     * Simple node used for the LRU doubly‑linked list.
     */
    private static class Node<K, V> {

        final K key;

        final V value;

        final long expiry;

        Node<K, V> prev;

        Node<K, V> next;

        Node(K key, V value, long expiry) {
            this.key = key;
            this.value = value;
            this.expiry = expiry;
        }
    }

    /**
     * Wrapper stored inside the ConcurrentMap – gives us a stable reference to the LRU node.
     */
    private static class CacheEntry<K, V> {

        final Node<K, V> node;

        CacheEntry(Node<K, V> node) {
            this.node = node;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // A cache with a long TTL and no size limit – convenient for basic put/get tests.
        simpleCache = new TTLCache<>(60_000L, -1, 60_000L);
        // A cache with a small maxSize to verify LRU eviction logic.
        lruCache = new TTLCache<>(60_000L, 3, 60_000L);
        // Cache used to test the situation where tryLock() fails.
        lockContentionCache = new TTLCache<>(60_000L, -1, 60_000L);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure each test starts with a clean slate.
        if (simpleCache != null) {
            simpleCache.clear();
        }
        if (lruCache != null) {
            lruCache.clear();
        }
        if (lockContentionCache != null) {
            lockContentionCache.clear();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the background purge thread used by TTLCache.
        TTLCache.shutdown();
    }

    /**
     * Stops the background purge thread.
     */
    public static void shutdown() {
        shutdown = true;
        if (purgeThread != null) {
            purgeThread.interrupt();
        }
    }

    /**
     * Stores a value in the cache.
     *
     * @throws NullPointerException if {@code key} or {@code value} is {@code null}
     */
//     public V put(K key, V value) {
//         Objects.requireNonNull(key, "null keys are not allowed");
//         Objects.requireNonNull(value, "null values are not allowed");
//         // keep the map tidy
//         purgeExpiredEntries();
//         long expiry = System.currentTimeMillis() + ttlMillis;
//         CacheEntry<K, V> newEntry = new CacheEntry<>(new Node<>(key, value, expiry));
//         // Insert/replace in the map
//         CacheEntry<K, V> oldEntry = cacheMap.put(key, newEntry);
//         V oldValue = oldEntry == null ? null : oldEntry.node.value;
//         // LRU handling – we try to acquire the lock, but if we cannot we still keep the entry.
//         if (lock.tryLock()) {
//             try {
//                 // Remove the old node from the LRU list (if present)
//                 if (oldEntry != null) {
//                     unlink(oldEntry.node);
//                 }
//                 // Append the new node as most‑recently used
//                 linkToTail(newEntry.node);
//                 // Evict if we exceeded maxSize
//                 if (maxSize > 0 && cacheMap.size() > maxSize) {
//                     evictLru();
//                 }
//             } finally {
//                 lock.unlock();
//             }
//         }
//         // If we couldn't acquire the lock we simply skip LRU updates – the entry is already stored.
//         return oldValue;
//     }

    /**
     * Retrieves a value from the cache, or {@code null} if absent/expired.
     */
//     public V get(Object key) {
//         @SuppressWarnings("unchecked")
//         K k = (K) key;
//         CacheEntry<K, V> entry = cacheMap.get(k);
//         if (entry == null) {
//             return null;
//         }
//         // Expiration check
//         if (isExpired(entry.node)) {
//             remove(k);
//             return null;
//         }
//         // Update LRU order if we can obtain the lock
//         if (lock.tryLock()) {
//             try {
//                 unlink(entry.node);
//                 linkToTail(entry.node);
//             } finally {
//                 lock.unlock();
//             }
//         }
//         return entry.node.value;
//     }

    /**
     * Removes the mapping for a key, returning the previous value, or {@code null}.
     */
//     public V remove(Object key) {
//         @SuppressWarnings("unchecked")
//         K k = (K) key;
//         CacheEntry<K, V> removed = cacheMap.remove(k);
//         if (removed == null) {
//             return null;
//         }
//         if (lock.tryLock()) {
//             try {
//                 unlink(removed.node);
//             } finally {
//                 lock.unlock();
//             }
//         }
//         return removed.node.value;
//     }

    /**
     * Returns the current number of entries (including possibly expired ones).
     */
    public int size() {
        return cacheMap.size();
    }

    /**
     * Clears the cache completely.
     */
    public void clear() {
        cacheMap.clear();
        if (lock.tryLock()) {
            try {
                head = tail = null;
            } finally {
                lock.unlock();
            }
        }
    }

    /**
     * Returns {@code true} if the cache contains the given key (and it is not expired).
     */
    public boolean containsKey(Object key) {
        return get(key) != null;
    }

    /**
     * Returns {@code true} if the node's expiry time has passed.
     */
//     private boolean isExpired(Node<K, V> node) {
//         return System.currentTimeMillis() > node.expiry;
//     }

    /**
     * Removes all entries whose TTL has elapsed.
     */
//     private void purgeExpiredEntries() {
//         long now = System.currentTimeMillis();
//         Iterator<Map.Entry<K, CacheEntry<K, V>>> it = cacheMap.entrySet().iterator();
//         while (it.hasNext()) {
//             Map.Entry<K, CacheEntry<K, V>> mapEntry = it.next();
//             CacheEntry<K, V> entry = mapEntry.getValue();
//             if (now > entry.node.expiry) {
//                 it.remove();
//                 if (lock.tryLock()) {
//                     try {
//                         unlink(entry.node);
//                     } finally {
//                         lock.unlock();
//                     }
//                 }
//             }
//         }
//     }

    /**
     * Evicts the least‑recently used entry (the head of the LRU list).
     */
//     private void evictLru() {
//         if (head == null) {
//             return;
//         }
//         K evictKey = head.key;
//         cacheMap.remove(evictKey);
//         unlink(head);
//     }

    /**
     * Unlinks a node from the doubly‑linked LRU list.
     */
//     private void unlink(Node<K, V> node) {
//         if (node.prev != null) {
//             node.prev.next = node.next;
//         } else {
//             head = node.next;
//         }
//         if (node.next != null) {
//             node.next.prev = node.prev;
//         } else {
//             tail = node.prev;
//         }
//         node.prev = node.next = null;
//     }

    /**
     * Links a node as the most‑recently used (tail) element.
     */
//     private void linkToTail(Node<K, V> node) {
//         node.prev = tail;
//         node.next = null;
//         if (tail != null) {
//             tail.next = node;
//         }
//         tail = node;
//         if (head == null) {
//             head = node;
//         }
//     }

    /**
     * Verify that inserting a brand‑new key returns {@code null}.
     */
    @Test
    void putReturnsNullForNewKey() {
        String previous = simpleCache.put(1, "Alpha");
        assertNull(previous, "Putting a new key should return null");
        assertEquals("Alpha", simpleCache.get(1), "Value should be stored correctly");
    }

    /**
     * Verify that inserting a key that already exists returns the previous value.
     */
    @Test
    void putReplacesExistingKeyAndReturnsOldValue() {
        simpleCache.put(2, "Beta");
        String old = simpleCache.put(2, "Gamma");
        assertEquals("Beta", old, "put should return the previous value for the same key");
        assertEquals("Gamma", simpleCache.get(2), "New value should replace the old one");
    }

    /**
     * Verify LRU eviction when the cache exceeds {@code maxSize}.
     * <p>
     * Steps:
     * <ol>
     *   <li>Insert three entries (cache size = maxSize).</li>
     *   <li>Access key {@code 1} to make it most‑recently used.</li>
     *   <li>Insert a fourth entry – this should evict the least‑recently used key {@code 2}.</li>
     * </ol>
     */
    @Test
    void putTriggersLruEvictionWhenMaxSizeExceeded() {
        // Fill the cache up to its maximum size.
        lruCache.put(1, "A");
        lruCache.put(2, "B");
        lruCache.put(3, "C");
        // Access key 1 to move it to the tail of the LRU list.
        assertEquals("A", lruCache.get(1));
        // Adding a fourth entry forces eviction of the LRU entry (key 2).
        lruCache.put(4, "D");
        // Verify eviction.
        assertNull(lruCache.get(2), "Key 2 should have been evicted as the LRU entry");
        assertEquals("A", lruCache.get(1), "Key 1 should still be present (recently used)");
        assertEquals("C", lruCache.get(3), "Key 3 should still be present");
        assertEquals("D", lruCache.get(4), "Newly added key 4 should be present");
        // The size must never exceed the configured maxSize.
        assertEquals(3, lruCache.size(), "Cache size should stay at the configured maxSize");
    }

    /**
     * When another thread holds the internal lock, {@code tryLock()} returns {@code false}
     * and the LRU update is skipped. The entry must still be stored.
     */
    @Test
    void putWhenLockNotAcquiredSkipsLruUpdateButStoresEntry() throws Exception {
        // Acquire the private lock via reflection.
        Field lockField = TTLCache.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        ReentrantLock internalLock = (ReentrantLock) lockField.get(lockContentionCache);
        // Hold the lock so tryLock() will fail.
        internalLock.lock();
        try {
            // The put should succeed and return null (no previous entry).
            String result = lockContentionCache.put("D", "valueD");
            assertNull(result, "put should return null for a new key even when lock not acquired");
            assertEquals("valueD", lockContentionCache.get("D"), "Entry must be stored despite lock contention");
            // Size should be 1 – no eviction logic involved.
            assertEquals(1, lockContentionCache.size(), "Cache size should reflect the inserted entry");
        } finally {
            // Release the lock so other tests are not affected.
            internalLock.unlock();
        }
    }

    /**
     * Verify that a null key causes a NullPointerException.
     */
    @Test
    void putWithNullKeyThrowsNPE() {
        assertThrows(NullPointerException.class, () -> simpleCache.put(null, "42"), "Putting a null key should throw NullPointerException");
    }

    /**
     * Verify that a null value causes a NullPointerException.
     */
    @Test
    void putWithNullValueThrowsNPE() {
        assertThrows(NullPointerException.class, () -> simpleCache.put(1, null), "Putting a null value should throw NullPointerException");
    }

    /**
     * Ensure that exceptions thrown from a key's hashCode are propagated.
     */
    @Test
    void putWithKeyThrowingInHashCodePropagatesException() {
        Object badKey = new Object() {

            @Override
            public int hashCode() {
                throw new RuntimeException("hash error");
            }
        };
        // Use a cache whose key type is Object to avoid generic type mismatch.
        TTLCache<Object, String> cache = new TTLCache<>(60_000L, -1, 60_000L);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> cache.put(badKey, "value"), "Exception from key.hashCode() should propagate");
        assertTrue(ex.getMessage().contains("hash error"));
    }

    /**
     * Construct a cache with a negative TTL. The expiry time will be in the past,
     * but the put operation itself must not fail.
     */
    @Test
    void putWithNegativeTtlDoesNotThrow() {
        TTLCache<String, String> negativeTtlCache = new TTLCache<>(-10_000L, -1, 60_000L);
        // No exception expected – the entry is stored (it may be considered expired immediately).
        assertDoesNotThrow(() -> negativeTtlCache.put("negTTL", "val"));
        assertEquals("val", negativeTtlCache.get("negTTL"), "Entry should be stored even when TTL is negative");
        // Cleanup
        negativeTtlCache.clear();
    }

    /**
     * Verify that eviction occurs when the cache size exceeds {@code maxSize}.
     * This test mirrors the JSON test case “Put causing eviction (size > maxSize)”.
     */
    @Test
    void putCausesEvictionWhenSizeExceedsMaxSize() {
        // Populate cache up to its maxSize (3 entries).
        lruCache.put(101, "v1");
        lruCache.put(102, "v2");
        lruCache.put(103, "v3");
        assertEquals(3, lruCache.size(), "Cache should be at maxSize after three insertions");
        // Insert fourth entry – should evict the LRU entry (key 101).
        lruCache.put(104, "v4");
        // Verify eviction of the least‑recently‑used key.
        assertNull(lruCache.get(101), "Key 101 should have been evicted");
        assertEquals("v2", lruCache.get(102));
        assertEquals("v3", lruCache.get(103));
        assertEquals("v4", lruCache.get(104));
        assertEquals(3, lruCache.size(), "Cache size must stay at maxSize after eviction");
    }
}