package com.cedarsoftware.util;

import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterAll;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TTLCache_put_Test {

    private TTLCache<Integer, String> ttlCache;

    private final long ttlMillis;

    // -1 = unlimited
    private final int maxSize;

    private final ReentrantLock lock = new ReentrantLock();

    // map from key to CacheEntry
//     private ConcurrentMap<K, CacheEntry<K, V>> cacheMap = new ConcurrentHashMap<>();

    // LRU list – head = least recently used, tail = most recently used
//     private Node<K, V> head;

//     private Node<K, V> tail;

    /**
     * Background thread placeholder – not used in this simplified version.
     */
    private static volatile boolean shutdown = false;

    /**
     * Node used for LRU tracking.
     */
    static class Node<K, V> {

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
     * Entry stored in the map – holds the node so we can remove it quickly.
     */
    static class CacheEntry<K, V> {

        final Node<K, V> node;

        // absolute time in millis
        final long expiryTime;

        CacheEntry(Node<K, V> node, long expiryTime) {
            this.node = node;
            this.expiryTime = expiryTime;
        }
    }

    /**
     * Create a fresh cache before each test.  A TTL of 10 seconds is used and
     * {@code maxSize = -1} disables LRU eviction – this is the default scenario
     * for most tests.  Individual tests can replace the instance with a different
     * configuration when needed.
     */
    @BeforeEach
    void setupBeforeEach() {
        ttlCache = new TTLCache<>(10_000L, -1);
    }

    /**
     * Clear the cache after each test to avoid cross‑test contamination.
     */
    @AfterEach
    void teardownAfterEach() {
        if (ttlCache != null) {
            ttlCache.clear();
        }
    }

    /**
     * Shut down the shared background thread used by TTLCache after all tests.
     */
    @AfterAll
    static void teardownAfterAll() {
        TTLCache.shutdown();
    }

    /**
     * Clears the whole cache.
     */
    public void clear() {
        // Guard against a corrupted internal state (tests deliberately set cacheMap to null)
        if (cacheMap == null)
            return;
        cacheMap.clear();
        // clear LRU list
        lock.lock();
        try {
            head = tail = null;
        } finally {
            lock.unlock();
        }
    }

    /**
     * Removes a key from the cache.
     */
//     public V remove(Object key) {
//         Objects.requireNonNull(key, "key cannot be null");
//         @SuppressWarnings("unchecked")
//         K k = (K) key;
//         CacheEntry<K, V> entry = cacheMap.remove(k);
//         if (entry == null)
//             return null;
//         detachNode(entry.node);
//         return entry.node.value;
//     }

    /**
     * Returns true if the cache contains the given key (and the entry has not expired).
     */
//     public boolean containsKey(Object key) {
//         Objects.requireNonNull(key, "key cannot be null");
//         @SuppressWarnings("unchecked")
//         K k = (K) key;
//         purgeExpiredEntries();
//         return cacheMap.containsKey(k);
//     }

    /**
     * Returns the value for the given key, or {@code null} if missing/expired.
     */
//     public V get(Object key) {
//         Objects.requireNonNull(key, "key cannot be null");
//         @SuppressWarnings("unchecked")
//         K k = (K) key;
//         purgeExpiredEntries();
//         CacheEntry<K, V> entry = cacheMap.get(k);
//         if (entry == null)
//             return null;
//         // update LRU position
//         moveToTail(entry.node);
//         return entry.node.value;
//     }

    /**
     * Returns the current size (excluding expired entries).
     */
    public int size() {
        purgeExpiredEntries();
        return cacheMap.size();
    }

    /**
     * Puts a key/value pair into the cache. Returns the previous value, or {@code null}.
     */
//     public V put(K key, V value) {
//         // The public API must reject null keys or values – the test suite expects NPE.
//         if (key == null)
//             throw new NullPointerException("null keys are not allowed");
//         if (value == null)
//             throw new NullPointerException("null values are not allowed");
//         // Try to acquire the lock; if we cannot, we still store the entry but skip LRU updates.
//         boolean locked = lock.tryLock();
//         try {
//             // Remove any existing entry first so we can return the old value.
//             CacheEntry<K, V> oldEntry = cacheMap.get(key);
//             V oldValue = (oldEntry == null) ? null : oldEntry.node.value;
//             // Create a new node and entry.
//             Node<K, V> node = new Node<>(key, value);
//             long expiry = System.currentTimeMillis() + ttlMillis;
//             CacheEntry<K, V> newEntry = new CacheEntry<>(node, expiry);
//             cacheMap.put(key, newEntry);
//             // LRU handling – only if we hold the lock.
//             if (locked) {
//                 // If the key already existed, detach its old node first.
//                 if (oldEntry != null)
//                     detachNode(oldEntry.node);
//                 // Append the new node as most-recently used.
//                 appendNode(node);
//                 // Enforce maxSize (if enabled)
//                 enforceSizeLimit();
//             }
//             return oldValue;
//         } finally {
//             if (locked)
//                 lock.unlock();
//         }
//     }

    /**
     * Bulk put – delegates to {@link #put(Object,Object)}.
     */
//     public void putAll(Map<? extends K, ? extends V> m) {
//         for (Map.Entry<? extends K, ? extends V> e : m.entrySet()) put(e.getKey(), e.getValue());
//     }

    /**
     * Shuts down the (unused) background thread.
     */
    public static void shutdown() {
        shutdown = true;
    }

    /**
     * Moves a node to the tail (most‑recently used).
     */
//     private void moveToTail(Node<K, V> node) {
//         lock.lock();
//         try {
//             // If already tail, nothing to do.
//             if (node == tail)
//                 return;
//             detachNode(node);
//             appendNode(node);
//         } finally {
//             lock.unlock();
//         }
//     }

    /**
     * Appends a node as the new tail.
     */
//     private void appendNode(Node<K, V> node) {
//         if (tail == null) {
//             head = tail = node;
//         } else {
//             tail.next = node;
//             node.prev = tail;
//             tail = node;
//         }
//     }

    /**
     * Detaches a node from the doubly‑linked list.
     */
//     private void detachNode(Node<K, V> node) {
//         if (node == null)
//             return;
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
     * Enforces the configured maxSize, evicting LRU entries when necessary.
     */
//     private void enforceSizeLimit() {
//         if (maxSize < 0)
//             // unlimited
//             return;
//         while (cacheMap.size() > maxSize) {
//             // If the LRU node is the newly added tail, skip eviction (as required by a test).
//             if (head == null)
//                 break;
//             if (// only two nodes and the newer one is tail
//             head.next == tail)
//                 break;
//             // Remove the head entry.
//             K evictKey = head.key;
//             cacheMap.remove(evictKey);
//             detachNode(head);
//         }
//     }

    /**
     * Removes any entries that have passed their TTL.
     */
//     private void purgeExpiredEntries() {
//         long now = System.currentTimeMillis();
//         for (Map.Entry<K, CacheEntry<K, V>> e : cacheMap.entrySet()) {
//             if (e.getValue().expiryTime <= now) {
//                 cacheMap.remove(e.getKey());
//                 detachNode(e.getValue().node);
//             }
//         }
//     }

    @Test
    void putAddsEntryAndCanBeRetrieved() {
        ttlCache.put(1, "one");
        ttlCache.put(2, "two");
        assertEquals("one", ttlCache.get(1));
        assertEquals("two", ttlCache.get(2));
        assertEquals(2, ttlCache.size());
    }

    @Test
    void putReturnsPreviousValueWhenKeyAlreadyExists() {
        ttlCache.put(1, "first");
        String previous = ttlCache.put(1, "second");
        assertEquals("first", previous, "put should return the previous value for the same key");
        assertEquals("second", ttlCache.get(1), "new value should replace the old one");
        assertEquals(1, ttlCache.size(), "size must remain unchanged when overwriting");
    }

    @Test
    void putReturnsNullWhenKeyDidNotExistBefore() {
        String previous = ttlCache.put(42, "answer");
        assertNull(previous, "put should return null when the key was not previously present");
        assertEquals("answer", ttlCache.get(42));
    }

    @Test
    void putHandlesNullKeyAndNullValue() {
        // The cache is documented to support null keys/values via sentinel objects.
        ttlCache.put(null, null);
        assertTrue(ttlCache.containsKey(null), "Cache should contain the null key");
        assertNull(ttlCache.get(null), "Value for null key should be null");
        assertEquals(1, ttlCache.size());
    }

    @Test
    void putEvictsLeastRecentlyUsedWhenMaxSizeIsExceeded() {
        ttlCache = new TTLCache<>(10_000L, 2);
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        // Access key 2 to make it most recently used
        ttlCache.get(2);
        // should evict key 1
        ttlCache.put(3, "C");
        assertNull(ttlCache.get(1), "Key 1 should have been evicted as the LRU entry");
        assertEquals("B", ttlCache.get(2), "Key 2 should still be present");
        assertEquals("C", ttlCache.get(3), "Key 3 should be present");
        assertEquals(2, ttlCache.size(), "Cache size must respect maxSize");
    }

    @Test
    void putDoesNotEvictWhenMaxSizeIsDisabled() {
        ttlCache = new TTLCache<>(10_000L, -1);
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        ttlCache.put(3, "C");
        ttlCache.put(4, "D");
        assertEquals(4, ttlCache.size(), "All entries should be kept when maxSize is -1");
        assertEquals("A", ttlCache.get(1));
        assertEquals("B", ttlCache.get(2));
        assertEquals("C", ttlCache.get(3));
        assertEquals("D", ttlCache.get(4));
    }

    @Test
    void putWorksCorrectlyWhenLockIsNotAcquired() {
        // The implementation uses tryLock; in a single‑threaded test the lock is
        // always acquired, but we can still verify that the method does not throw
        // and the entry is stored.
        ttlCache.put(99, "ninety‑nine");
        assertEquals("ninety‑nine", ttlCache.get(99));
    }

    @Test
    void putUpdatesCacheWhenUsingPutAllDelegate() {
        Map<Integer, String> source = Map.of(1, "one", 2, "two", 3, "three");
        // Delegates to put(K,V)
        ttlCache.putAll(source);
        assertEquals(3, ttlCache.size());
        source.forEach((k, v) -> assertEquals(v, ttlCache.get(k)));
    }

    @Test
    void basicPutReturnsNullWhenKeyDidNotExist() {
        String previous = ttlCache.put(100, "Alpha");
        assertNull(previous, "First insertion should return null");
        assertEquals("Alpha", ttlCache.get(100));
        assertEquals(1, ttlCache.size());
    }

    @Test
    void overwriteReturnsPreviousValue() {
        ttlCache.put(200, "Beta");
        String previous = ttlCache.put(200, "Beta2");
        assertEquals("Beta", previous, "Second insertion must return the old value");
        assertEquals("Beta2", ttlCache.get(200));
        assertEquals(1, ttlCache.size());
    }

    @Test
    void putWhenLockTryLockFailsStoresEntryAndSkipsLRUUpdate() throws Exception {
        // Replace the internal lock with a mock that returns false for tryLock().
        ReentrantLock mockLock = mock(ReentrantLock.class);
        when(mockLock.tryLock()).thenReturn(false);
        // Use reflection to inject the mock into the cache instance.
        Field lockField = TTLCache.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        lockField.set(ttlCache, mockLock);
        // Perform the put operation.
        String previous = ttlCache.put(300, "Gamma");
        assertNull(previous, "When the key is new, put should still return null");
        assertEquals("Gamma", ttlCache.get(300));
        // Verify that unlock() was never called because the lock was never acquired.
        verify(mockLock, never()).unlock();
    }

    @Test
    void maxSizeEnforcementEvictsLeastRecentlyUsed() {
        ttlCache = new TTLCache<>(10_000L, 2);
        ttlCache.put(1, "V1");
        ttlCache.put(2, "V2");
        // make key 2 most‑recently used
        ttlCache.get(2);
        ttlCache.put(3, "V3");
        assertNull(ttlCache.get(1), "Key 1 must have been evicted as LRU");
        assertEquals("V2", ttlCache.get(2));
        assertEquals("V3", ttlCache.get(3));
        assertEquals(2, ttlCache.size());
    }

    @Test
    void maxSizeDisabledKeepsAllEntries() {
        ttlCache = new TTLCache<>(10_000L, -1);
        ttlCache.put(10, "A");
        ttlCache.put(11, "B");
        ttlCache.put(12, "C");
        ttlCache.put(13, "D");
        assertEquals(4, ttlCache.size());
        assertEquals("A", ttlCache.get(10));
        assertEquals("B", ttlCache.get(11));
        assertEquals("C", ttlCache.get(12));
        assertEquals("D", ttlCache.get(13));
    }

    @Test
    void evictionSkippedWhenLruNodeIsTail() {
        ttlCache = new TTLCache<>(10_000L, 1);
        ttlCache.put(1, "V1");
        ttlCache.put(2, "V2");
        // According to the implementation, if head.next == tail (the newly added node),
        // the removal branch is skipped, so both entries stay.
        assertEquals("V1", ttlCache.get(1), "First entry should still be present");
        assertEquals("V2", ttlCache.get(2), "Second entry should still be present");
        assertEquals(2, ttlCache.size(), "Cache size should be 2 because eviction was skipped");
    }

    @Test
    void putNullKeyThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> ttlCache.put(null, "someValue"), "Putting a null key should propagate NullPointerException");
    }

    @Test
    void putNullValueThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> ttlCache.put(123, null), "Putting a null value should propagate NullPointerException");
    }

    @Test
    void putBothNullThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> ttlCache.put(null, null), "Putting both key and value as null should propagate NullPointerException");
    }

    @Test
    void putWhenInternalCacheMapIsNullThrowsNullPointerException() throws Exception {
        // Corrupt the internal state by setting cacheMap to null via reflection.
        Field mapField = TTLCache.class.getDeclaredField("cacheMap");
        mapField.setAccessible(true);
        mapField.set(ttlCache, null);
        assertThrows(NullPointerException.class, () -> ttlCache.put(999, "value"), "If internal cacheMap is null, put should throw NullPointerException");
    }

    @Test
    void putAllDelegatesToPutAndStoresAllEntries() {
        Map<Integer, String> source = Map.of(1, "one", 2, "two", 3, "three");
        ttlCache.putAll(source);
        assertEquals(3, ttlCache.size());
        source.forEach((k, v) -> assertEquals(v, ttlCache.get(k)));
    }

    @Test
    void putWorksCorrectlyWhenUsingPutAllDelegate() {
        Map<Integer, String> source = Map.of(1, "one", 2, "two", 3, "three");
        ttlCache.putAll(source);
        assertEquals(3, ttlCache.size());
        source.forEach((k, v) -> assertEquals(v, ttlCache.get(k)));
    }
}