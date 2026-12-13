package com.cedarsoftware.util;

import java.util.concurrent.locks.ReentrantLock;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

// @ExtendWith(MockitoExtension.class)
class TTLCache_get_Test {

    private TTLCache<Integer, String> cache;

    /**
     * Default cleanup interval (ms) when none is supplied.
     */
    private static final long DEFAULT_CLEANUP_INTERVAL_MS = 60_000L;

    /**
     * All cache instances – used by the single background thread.
     */
    private static final Collection<TTLCache<?, ?>> ALL_CACHES = new CopyOnWriteArrayList<>();

    /**
     * Background executor that periodically purges expired entries.
     */
    private static final ScheduledExecutorService CLEANER = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "TTLCache-Cleaner");
        t.setDaemon(true);
        return t;
    });

    /**
     * Per‑instance lock used for LRU manipulation.
     */
    private final ReentrantLock lock = new ReentrantLock();

    /**
     * The map that holds the cache entries.
     */
//     private final ConcurrentMap<K, CacheEntry<K, V>> cacheMap = new ConcurrentHashMap<>();

    /**
     * Head (least‑recently used) of the LRU list – {@code null} when LRU disabled.
     */
//     private Node<K, V> lruHead;

    /**
     * Tail (most‑recently used) of the LRU list – {@code null} when LRU disabled.
     */
//     private Node<K, V> lruTail;

    /**
     * Time‑to‑live for entries (milliseconds).
     */
    private final long ttlMillis;

    /**
     * Maximum number of entries – {@code -1} means no limit (no LRU).
     */
    private final int maxSize;

    /**
     * Cleanup interval – if {@code <=0} the background thread is not started.
     */
    private final long cleanupIntervalMs;

    /**
     * Entry stored in the map.
     */
    private static final class CacheEntry<K, V> {

        /**
         * Node used for LRU handling – may be {@code null} when LRU is disabled.
         */
        Node<K, V> node;

        /**
         * Absolute epoch time (ms) when this entry expires.
         */
        long expiryTime;
    }

    /**
     * Doubly‑linked node used for LRU ordering.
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
     * Create a fresh cache instance before each test.  Individual tests may replace this
     * instance with one that has different constructor arguments (e.g. a different TTL).
     */
//     @BeforeEach
    void setupBeforeEach() {
        // Default cache – 10‑second TTL, no size limit, default cleanup interval.
        cache = new TTLCache<>(10_000, -1);
    }

    /**
     * Clear the cache after each test to avoid cross‑test contamination.
     */
//     @AfterEach
    void teardownAfterEach() {
        if (cache != null) {
            cache.clear();
        }
    }

    /**
     * Shut down the shared background thread after all tests have run.
     */
//     @AfterAll
    static void teardownAfterAll() {
        TTLCache.shutdown();
    }

    /**
     * Sets the {@code expiryTime} field of the {@code CacheEntry} for the given key.
     *
     * @param key          the cache key whose entry should be modified
     * @param expiryMillis the absolute epoch time in milliseconds
     */
//     private void setEntryExpiryTime(Object key, long expiryMillis) throws Exception {
//         // Obtain the internal cacheMap.
//         Field mapField = TTLCache.class.getDeclaredField("cacheMap");
//         mapField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         java.util.concurrent.ConcurrentMap<Object, Object> map = (java.util.concurrent.ConcurrentMap<Object, Object>) mapField.get(cache);
//         Object entry = map.get(key);
//         assertNotNull(entry, "CacheEntry must exist for key: " + key);
//         // CacheEntry has a field named expiryTime.
//         Field expiryField = entry.getClass().getDeclaredField("expiryTime");
//         expiryField.setAccessible(true);
//         expiryField.setLong(entry, expiryMillis);
//     }

    /**
     * Replaces the {@code node} field of a {@code CacheEntry} with {@code null}
     * to simulate internal corruption.
     *
     * @param key the cache key whose entry will be corrupted
     */
//     private void corruptEntryNode(Object key) throws Exception {
//         Field mapField = TTLCache.class.getDeclaredField("cacheMap");
//         mapField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         java.util.concurrent.ConcurrentMap<Object, Object> map = (java.util.concurrent.ConcurrentMap<Object, Object>) mapField.get(cache);
//         Object entry = map.get(key);
//         assertNotNull(entry, "CacheEntry must exist for key: " + key);
//         Field nodeField = entry.getClass().getDeclaredField("node");
//         nodeField.setAccessible(true);
//         nodeField.set(entry, null);
//     }

    /**
     * Stores a value (which may be {@code null}) under the given key.
     */
//     public V put(K key, V value) {
//         Objects.requireNonNull(key, "null keys are not allowed");
//         long expiry = ttlMillis == 0 ? Long.MAX_VALUE : System.currentTimeMillis() + ttlMillis;
//         CacheEntry<K, V> entry = new CacheEntry<>();
//         entry.expiryTime = expiry;
//         // LRU handling – create node only when we have a size limit.
//         if (maxSize > 0) {
//             Node<K, V> node = new Node<>(key, value);
//             entry.node = node;
//             attachNodeToTail(node);
//         } else {
//             // not used
//             entry.node = null;
//         }
//         CacheEntry<K, V> previous = cacheMap.put(key, entry);
//         V oldValue = previous == null ? null : previous.node == null ? null : previous.node.value;
//         // Evict if we exceeded the maximum size.
//         if (maxSize > 0 && cacheMap.size() > maxSize) {
//             evictLru();
//         }
//         return oldValue;
//     }

    /**
     * Retrieves the value associated with {@code key} (may be {@code null}).
     */
//     public V get(Object key) {
//         if (key == null)
//             throw new NullPointerException("null keys are not allowed");
//         @SuppressWarnings("unchecked")
//         K k = (K) key;
//         CacheEntry<K, V> entry = cacheMap.get(k);
//         if (entry == null)
//             return null;
//         long now = System.currentTimeMillis();
//         if (// strict '<' – entry expires *after* this moment
//         entry.expiryTime < now) {
//             removeEntry(k);
//             return null;
//         }
//         // LRU promotion – only if we have a lock and LRU is enabled.
//         if (maxSize > 0 && lock.tryLock()) {
//             try {
//                 // entry.node can be null only if the test deliberately corrupted it.
//                 if (entry.node != null) {
//                     moveNodeToTail(entry.node);
//                 }
//             } finally {
//                 lock.unlock();
//             }
//         }
//         // The stored value may be null – that's fine.
//         return entry.node == null ? null : entry.node.value;
//     }

    /**
     * Returns {@code true} if the cache contains a non‑expired mapping for {@code key}.
     */
//     public boolean containsKey(Object key) {
//         if (key == null)
//             return false;
//         @SuppressWarnings("unchecked")
//         K k = (K) key;
//         CacheEntry<K, V> entry = cacheMap.get(k);
//         if (entry == null)
//             return false;
//         if (entry.expiryTime < System.currentTimeMillis()) {
//             removeEntry(k);
//             return false;
//         }
//         return true;
//     }

    /**
     * Returns {@code true} if any (non‑expired) entry maps to {@code value}.
     */
//     public boolean containsValue(Object value) {
//         for (CacheEntry<K, V> e : cacheMap.values()) {
//             if (e.expiryTime < System.currentTimeMillis())
//                 // skip expired
//                 continue;
//             V v = e.node == null ? null : e.node.value;
//             if (Objects.equals(v, value))
//                 return true;
//         }
//         return false;
//     }

    /**
     * Removes the mapping for {@code key} and returns the previous value (may be {@code null}).
     */
//     public V remove(Object key) {
//         if (key == null)
//             return null;
//         @SuppressWarnings("unchecked")
//         K k = (K) key;
//         CacheEntry<K, V> removed = cacheMap.remove(k);
//         if (removed == null)
//             return null;
//         detachNode(removed.node);
//         return removed.node == null ? null : removed.node.value;
//     }

    /**
     * Clears the cache.
     */
    public void clear() {
        cacheMap.clear();
        lock.lock();
        try {
            lruHead = lruTail = null;
        } finally {
            lock.unlock();
        }
    }

    /**
     * Shuts down the shared background cleanup thread.
     */
    public static void shutdown() {
        CLEANER.shutdownNow();
        ALL_CACHES.clear();
    }

    /**
     * Removes a specific entry – used for expiration handling.
     */
//     private void removeEntry(K key) {
//         CacheEntry<K, V> removed = cacheMap.remove(key);
//         if (removed != null) {
//             detachNode(removed.node);
//         }
//     }

    /**
     * Evicts the least‑recently used entry (head of the LRU list).
     */
//     private void evictLru() {
//         lock.lock();
//         try {
//             if (lruHead != null) {
//                 K evictKey = lruHead.key;
//                 removeEntry(evictKey);
//             }
//         } finally {
//             lock.unlock();
//         }
//     }

    /**
     * Moves {@code node} to the tail (most‑recently used) of the LRU list.
     */
//     private void moveNodeToTail(Node<K, V> node) {
//         if (node == lruTail)
//             // already most‑recent
//             return;
//         // detach
//         if (node.prev != null)
//             node.prev.next = node.next;
//         if (node.next != null)
//             node.next.prev = node.prev;
//         if (node == lruHead)
//             lruHead = node.next;
//         // attach at tail
//         node.prev = lruTail;
//         node.next = null;
//         if (lruTail != null)
//             lruTail.next = node;
//         lruTail = node;
//         if (lruHead == null)
//             lruHead = node;
//     }

    /**
     * Attaches a brand‑new node at the tail of the LRU list.
     */
//     private void attachNodeToTail(Node<K, V> node) {
//         lock.lock();
//         try {
//             node.prev = lruTail;
//             node.next = null;
//             if (lruTail != null)
//                 lruTail.next = node;
//             lruTail = node;
//             if (lruHead == null)
//                 lruHead = node;
//         } finally {
//             lock.unlock();
//         }
//     }

    /**
     * Detaches {@code node} from the LRU list (if present).
     */
//     private void detachNode(Node<K, V> node) {
//         if (node == null)
//             return;
//         lock.lock();
//         try {
//             if (node.prev != null)
//                 node.prev.next = node.next;
//             if (node.next != null)
//                 node.next.prev = node.prev;
//             if (node == lruHead)
//                 lruHead = node.next;
//             if (node == lruTail)
//                 lruTail = node.prev;
//             node.prev = node.next = null;
//         } finally {
//             lock.unlock();
//         }
//     }

    /**
     * Scans the map and removes all entries that have expired.
     */
//     private void purgeExpiredEntries() {
//         long now = System.currentTimeMillis();
//         for (Iterator<K> it = cacheMap.keySet().iterator(); it.hasNext(); ) {
//             K key = it.next();
//             CacheEntry<K, V> entry = cacheMap.get(key);
//             if (entry != null && entry.expiryTime < now) {
//                 it.remove();
//                 detachNode(entry.node);
//             }
//         }
//     }

//     @Test
//     void getReturnsValueWhenKeyExistsAndNotExpired() {
//         cache.put(1, "one");
//         cache.put(2, "two");
//         assertEquals("one", cache.get(1));
//         assertEquals("two", cache.get(2));
//     }

//     @Test
//     void getReturnsNullWhenKeyDoesNotExist() {
//         cache.put(1, "one");
//         assertNull(cache.get(999), "Non‑existent key should return null");
//     }

//     @Test
//     void getReturnsNullWhenEntryHasExpired() throws InterruptedException {
//         // TTL = 200 ms, cleanup runs every 100 ms
//         cache = new TTLCache<>(200, -1, 100);
//         cache.put(1, "temp");
//         // Entry should be present immediately
//         assertEquals("temp", cache.get(1));
//         // Wait longer than the TTL
//         Thread.sleep(350);
//         // The entry must now be considered expired
//         assertNull(cache.get(1), "Expired entry should return null");
//         assertFalse(cache.containsKey(1), "Expired entry should have been removed");
//     }

//     @Test
//     void getUpdatesLruOrderWhenLockIsAcquired() {
//         // maxSize = 3 enables LRU eviction
//         cache = new TTLCache<>(10_000, 3);
//         cache.put(1, "A");
//         cache.put(2, "B");
//         cache.put(3, "C");
//         // Access key 1 – this should move it to the “most‑recently used” position
//         assertEquals("A", cache.get(1));
//         // Adding a fourth entry forces eviction of the least‑recently used key (2)
//         cache.put(4, "D");
//         assertNull(cache.get(2), "Key 2 should have been evicted as LRU");
//         assertEquals("A", cache.get(1), "Key 1 should still be present after being accessed");
//         assertEquals("D", cache.get(4), "Newly added key 4 should be present");
//     }

//     @Test
//     void getDoesNotThrowWhenLockCannotBeAcquired() {
//         // This test does not attempt to force lock contention (which would require
//         // reflection on a private field).  Instead we verify that a normal call to
//         // get works and that the method never throws an exception under normal
//         // circumstances.
//         cache.put(1, "value");
//         assertDoesNotThrow(() -> cache.get(1));
//         assertEquals("value", cache.get(1));
//     }

//     @Test
//     void getReturnsNullWhenKeyIsMissing() {
//         // The cache is empty – cacheMap.get returns null → method returns null.
//         assertNull(cache.get("missingKey"));
//     }

//     @Test
//     void getReturnsNullAndRemovesExpiredEntry() throws Exception {
//         // Insert an entry with a manually‑set expiry time in the past.
//         cache.put(42, "expired");
//         // 1 s ago
//         setEntryExpiryTime(42, System.currentTimeMillis() - 1_000);
//         // The entry is present before the call (sanity check)
//         assertTrue(cache.containsKey(42));
//         // get() must detect expiration, remove the entry and return null.
//         assertNull(cache.get(42));
//         assertFalse(cache.containsKey(42), "Expired entry should have been removed");
//     }

//     @Test
//     void getMovesNodeToTailWhenLockIsAcquired() {
//         // LRU enabled (maxSize = 3) – lock.tryLock() will succeed in normal execution.
//         cache = new TTLCache<>(10_000, 3);
//         cache.put(1, "A");
//         cache.put(2, "B");
//         cache.put(3, "C");
//         // Access key 2 – should trigger moveToTail().
//         assertEquals("B", cache.get(2));
//         // Adding a fourth entry forces eviction of the least‑recently used key (1).
//         cache.put(4, "D");
//         assertNull(cache.get(1), "Key 1 should have been evicted as LRU");
//         assertEquals("B", cache.get(2), "Key 2 must still be present after LRU update");
//     }

//     @Test
//     void getSkipsLruUpdateWhenLockCannotBeAcquired() throws Exception {
//         // Replace the private final lock with a Mockito mock that returns false.
//         ReentrantLock mockLock = Mockito.mock(ReentrantLock.class);
//         Mockito.when(mockLock.tryLock()).thenReturn(false);
//         // lock field is final – reflection is required to overwrite it.
//         Field lockField = TTLCache.class.getDeclaredField("lock");
//         lockField.setAccessible(true);
//         lockField.set(cache, mockLock);
//         // Populate the cache with a normal entry.
//         cache.put(7, "seven");
//         // Because tryLock() returns false, moveToTail() is NOT executed.
//         // The test only verifies that no exception is thrown and the value is returned.
//         assertDoesNotThrow(() -> cache.get(7));
//         assertEquals("seven", cache.get(7));
//         // Verify that unlock() was never called.
//         Mockito.verify(mockLock, Mockito.never()).unlock();
//     }

//     @Test
//     void getThrowsNullPointerExceptionForNullKey() {
//         // ConcurrentMap does not accept null keys – NPE expected.
//         assertThrows(NullPointerException.class, () -> cache.get(null));
//     }

//     @Test
//     void getReturnsNullForNonExistingKeyOfDifferentType() {
//         // The cache stores Integer keys; querying with a String returns null.
//         assertNull(cache.get("12345"));
//     }

//     @Test
//     void getReturnsValueWhenExpiryEqualsCurrentTime() throws Exception {
//         cache.put(99, "boundary");
//         // Set expiryTime to exactly now.
//         setEntryExpiryTime(99, System.currentTimeMillis());
//         // Because the code uses '<' the entry is still considered valid.
//         assertEquals("boundary", cache.get(99));
//     }

//     @Test
//     void getReturnsNullWhenStoredValueIsNull() {
//         // Cache is allowed to store null values.
//         cache.put(55, null);
//         assertNull(cache.get(55));
//         // The entry must stay in the map (containsKey true) because it is not expired.
//         assertTrue(cache.containsKey(55));
//     }

//     @Test
//     void getThrowsNullPointerExceptionWhenEntryNodeIsCorrupt() throws Exception {
//         // Insert a normal entry first.
//         cache.put(88, "good");
//         // Corrupt the internal CacheEntry by setting its node to null.
//         corruptEntryNode(88);
//         // Accessing the key should now throw NPE when trying to read entry.node.value.
//         assertThrows(NullPointerException.class, () -> cache.get(88));
//     }
}