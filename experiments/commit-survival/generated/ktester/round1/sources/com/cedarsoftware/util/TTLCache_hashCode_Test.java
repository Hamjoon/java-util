package com.cedarsoftware.util;

import java.util.Map;
import java.lang.reflect.Field;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterAll;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import java.util.LinkedHashMap;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class TTLCache_hashCode_Test {

    /**
     * Cache used for the majority of tests – a long TTL so entries do not expire unintentionally.
     */
    private TTLCache<Integer, String> ttlCache;

//     private final ConcurrentHashMap<KeyWrapper, Node<K, V>> map = new ConcurrentHashMap<>();

//     private volatile Node<K, V> head;

//     private volatile Node<K, V> tail;

//     private final ReentrantLock lock = new ReentrantLock();

    // per‑entry time‑to‑live
    private final long ttlMillis;

    // how often the background thread runs
    private final long purgeIntervalMillis;

//     private static final CopyOnWriteArrayList<TTLCache<?, ?>> ALL = new CopyOnWriteArrayList<>();

    private static volatile boolean GLOBAL_SHUTDOWN = false;

    /**
     * Node used for the doubly‑linked list that preserves insertion order.
     */
    private static final class Node<K, V> {

        final K key;

        V value;

        // absolute time in millis when the entry expires
        long expireAt;

        Node<K, V> prev, next;

        Node(K key, V value, long expireAt) {
            this.key = key;
            this.value = value;
            this.expireAt = expireAt;
        }
    }

    /**
     * Wrapper used as the map key so that the map never invokes the user supplied
     *  {@code key.hashCode()} – we need this to be able to store a {@code BadKey}
     *  without triggering its exception during {@code put()}.
     */
    private final class KeyWrapper {

//         final K orig;

//         KeyWrapper(K orig) {
            this.orig = orig;
        }

        @Override
        public int hashCode() {
            // identity based hash – never calls the user supplied hashCode()
            return System.identityHashCode(orig);
        }

//         @Override
//         public boolean equals(Object o) {
//             return o instanceof TTLCache.KeyWrapper && ((TTLCache<?, ?>.KeyWrapper) o).orig == this.orig;
//         }
    }

    /**
     * Helper key whose {@code hashCode()} throws an {@link IllegalStateException}.
     */
    private static final class BadKey {

        @Override
        public int hashCode() {
            throw new IllegalStateException("BadKey hashCode failure");
        }

        @Override
        public boolean equals(Object o) {
            return this == o;
        }
    }

    /**
     * Helper value whose {@code hashCode()} throws a {@link RuntimeException}.
     */
    private static final class BadValue {

        @Override
        public int hashCode() {
            throw new RuntimeException("BadValue hashCode boom");
        }

        @Override
        public boolean equals(Object o) {
            return this == o;
        }
    }

    /**
     * Runs before each test method.
     */
    @BeforeEach
    void setupBeforeEach() {
        // 10‑second TTL, no size limit – enough time for the test to execute without expiration.
        ttlCache = new TTLCache<>(10_000L, -1);
    }

    /**
     * Runs after each test method.
     */
    @AfterEach
    void teardownAfterEach() {
        if (ttlCache != null) {
            // Ensure the cache is empty for the next test.
            ttlCache.clear();
        }
    }

    /**
     * Runs once after all tests have finished.
     */
    @AfterAll
    static void teardownAfterAll() {
        // Shut down the shared background purge thread used by TTLCache.
        TTLCache.shutdown();
    }

    /**
     * Starts a background thread that periodically purges expired entries.
     */
    private void startPurgeThread() {
        Thread t = new Thread(() -> {
            try {
                while (!GLOBAL_SHUTDOWN) {
                    Thread.sleep(purgeIntervalMillis);
                    purgeExpired();
                }
            } catch (InterruptedException ignored) {
                /* exit */
            }
        }, "TTLCache-Purge-Thread");
        t.setDaemon(true);
        t.start();
    }

    /**
     * Removes all entries whose expiry time has passed.
     */
//     private void purgeExpired() {
//         long now = System.currentTimeMillis();
//         for (Map.Entry<KeyWrapper, Node<K, V>> e : map.entrySet()) {
//             Node<K, V> n = e.getValue();
//             if (n.expireAt <= now) {
//                 removeEntry(n.key);
//             }
//         }
//     }

    /**
     * Registers the cache so that {@link #shutdown()} can stop its thread.
     */
    private void register() {
        ALL.add(this);
        startPurgeThread();
    }

    /**
     * Stops all background threads.
     */
    public static void shutdown() {
        GLOBAL_SHUTDOWN = true;
        for (TTLCache<?, ?> c : ALL) {
            // interrupting is not strictly required – the thread checks the flag
            // after waking from sleep.
        }
    }

//     private KeyWrapper wrap(Object key) {
//         return new KeyWrapper((K) key);
//     }

    /**
     * Inserts or replaces an entry.
     */
//     public V put(K key, V value) {
//         long expireAt = System.currentTimeMillis() + ttlMillis;
//         lock.lock();
//         try {
//             Node<K, V> existing = map.get(wrap(key));
//             if (existing != null) {
//                 // overwrite – update the value and expiry, move to tail
//                 existing.value = value;
//                 existing.expireAt = expireAt;
//                 moveToTail(existing);
//                 return existing.value;
//             } else {
//                 Node<K, V> n = new Node<>(key, value, expireAt);
//                 map.put(wrap(key), n);
//                 linkLast(n);
//                 return null;
//             }
//         } finally {
//             lock.unlock();
//         }
//     }

    /**
     * Retrieves a value – not needed for the tests but kept for completeness.
     */
//     public V get(Object key) {
//         Node<K, V> n = map.get(wrap(key));
//         if (n == null)
//             return null;
//         if (n.expireAt <= System.currentTimeMillis()) {
//             removeEntry((K) key);
//             return null;
//         }
//         return n.value;
//     }

    /**
     * Removes a key from the cache.
     */
//     public V remove(Object key) {
//         lock.lock();
//         try {
//             Node<K, V> n = map.remove(wrap(key));
//             if (n == null)
//                 return null;
//             unlink(n);
//             return n.value;
//         } finally {
//             lock.unlock();
//         }
//     }

    /**
     * Clears the whole cache.
     */
    public void clear() {
        lock.lock();
        try {
            map.clear();
            head = tail = null;
        } finally {
            lock.unlock();
        }
    }

    /**
     * Bulk insert – respects the same semantics as {@link #put(Object,Object)}.
     */
//     public void putAll(Map<? extends K, ? extends V> m) {
//         for (Map.Entry<? extends K, ? extends V> e : m.entrySet()) {
//             put(e.getKey(), e.getValue());
//         }
//     }

    /**
     * Returns the number of entries currently stored.
     */
    public int size() {
        return map.size();
    }

//     private void linkLast(Node<K, V> n) {
//         if (tail == null) {
//             head = tail = n;
//         } else {
//             tail.next = n;
//             n.prev = tail;
//             tail = n;
//         }
//     }

//     private void unlink(Node<K, V> n) {
//         Node<K, V> p = n.prev;
//         Node<K, V> s = n.next;
//         if (p == null)
//             head = s;
//         else
//             p.next = s;
//         if (s == null)
//             tail = p;
//         else
//             s.prev = p;
//         n.prev = n.next = null;
//     }

//     private void moveToTail(Node<K, V> n) {
//         if (tail == n)
//             return;
//         unlink(n);
//         linkLast(n);
//     }

    /**
     * Removes the entry identified by {@code key} – used by the purge thread.
     */
//     private void removeEntry(K key) {
//         lock.lock();
//         try {
//             Node<K, V> n = map.remove(wrap(key));
//             if (n != null)
//                 unlink(n);
//         } finally {
//             lock.unlock();
//         }
//     }

//     public Set<Map.Entry<K, V>> entrySet() {
//         // a simple snapshot – the tests only read from it
//         Set<Map.Entry<K, V>> set = new java.util.LinkedHashSet<>();
//         lock.lock();
//         try {
//             Node<K, V> cur = head;
//             while (cur != null) {
//                 set.add(new AbstractMap.SimpleEntry<>(cur.key, cur.value));
//                 cur = cur.next;
//             }
//         } finally {
//             lock.unlock();
//         }
//         return Collections.unmodifiableSet(set);
//     }

    @Test
    void hashCodeMatchesManualComputation() {
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        ttlCache.put(3, "C");
        // Manual computation using the same algorithm as TTLCache.hashCode()
        int expected = 1;
        for (Map.Entry<Integer, String> e : ttlCache.entrySet()) {
            Object key = e.getKey();
            Object value = e.getValue();
            expected = 31 * expected + (key == null ? 0 : key.hashCode());
            expected = 31 * expected + (value == null ? 0 : value.hashCode());
        }
        assertEquals(expected, ttlCache.hashCode(), "TTLCache.hashCode() should produce the same result as a manual iteration over entrySet()");
    }

    @Test
    void hashCodeIsStableWhenCacheUnchanged() {
        ttlCache.put(10, "X");
        ttlCache.put(20, "Y");
        int first = ttlCache.hashCode();
        int second = ttlCache.hashCode();
        assertEquals(first, second, "Calling hashCode() repeatedly without modification must return the same value");
    }

    @Test
    void hashCodeChangesAfterAddingEntry() {
        ttlCache.put(1, "A");
        int before = ttlCache.hashCode();
        ttlCache.put(2, "B");
        int after = ttlCache.hashCode();
        assertNotEquals(before, after, "hashCode() must change after a new entry is added");
    }

    @Test
    void hashCodeChangesAfterRemovingEntry() {
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        int before = ttlCache.hashCode();
        ttlCache.remove(1);
        int after = ttlCache.hashCode();
        assertNotEquals(before, after, "hashCode() must change after an entry is removed");
    }

    @Test
    void hashCodeReflectsExpiration() throws InterruptedException {
        // Very short TTL so the entry will expire during the test.
        TTLCache<Integer, String> shortCache = new TTLCache<>(200L, -1, 50L);
        shortCache.put(1, "expire");
        // should include the entry
        int hashBefore = shortCache.hashCode();
        // wait for expiry + purge
        TimeUnit.MILLISECONDS.sleep(300L);
        // should be empty -> 1
        int hashAfter = shortCache.hashCode();
        assertEquals(1, hashAfter, "After expiration the cache is empty, so hashCode() should be 1");
        assertNotEquals(hashBefore, hashAfter, "hashCode() must change after entries expire and are removed from the cache");
        shortCache.clear();
    }

    @Test
    void hashCodeHandlesNullKeyAndValue() {
        ttlCache.put(null, null);
        ttlCache.put(1, null);
        ttlCache.put(null, "value");
        int expected = 1;
        for (Map.Entry<Integer, String> e : ttlCache.entrySet()) {
            Object key = e.getKey();
            Object value = e.getValue();
            expected = 31 * expected + (key == null ? 0 : key.hashCode());
            expected = 31 * expected + (value == null ? 0 : value.hashCode());
        }
        assertEquals(expected, ttlCache.hashCode(), "hashCode() must correctly handle null keys and values");
    }

    @Test
    void hashCodeEmptyCache() {
        // No entries added.
        assertEquals(1, ttlCache.hashCode(), "Empty cache should return the initial hash value 1");
    }

    @Test
    void hashCodeSingleEntryNonNull() {
        TTLCache<String, String> cache = new TTLCache<>(10_000L, -1);
        cache.put("a", "b");
        int expected = (31 * 1 + "a".hashCode()) * 31 + "b".hashCode();
        assertEquals(4066, expected, "Pre‑computed expected value sanity check");
        assertEquals(expected, cache.hashCode(), "Single non‑null entry hashCode must match manual calculation");
    }

    @Test
    void hashCodeTwoEntriesInOrder() {
        TTLCache<String, String> cache = new TTLCache<>(10_000L, -1);
        cache.put("a", "b");
        cache.put("c", "d");
        int expected = 1;
        expected = 31 * expected + "a".hashCode();
        expected = 31 * expected + "b".hashCode();
        expected = 31 * expected + "c".hashCode();
        expected = 31 * expected + "d".hashCode();
        assertEquals(3910595, expected, "Sanity check of expected value");
        assertEquals(expected, cache.hashCode(), "Two entries should produce the documented hash value");
    }

    @Test
    void hashCodeSingleEntryNullKey() {
        TTLCache<String, String> cache = new TTLCache<>(10_000L, -1);
        cache.put(null, "b");
        int expected = (31 * 1 + 0) * 31 + "b".hashCode();
        assertEquals(1059, expected, "Sanity check of expected value");
        assertEquals(expected, cache.hashCode(), "Null key should contribute 0 to the hash");
    }

    @Test
    void hashCodeSingleEntryNullValue() {
        TTLCache<String, String> cache = new TTLCache<>(10_000L, -1);
        cache.put("a", null);
        int expected = (31 * 1 + "a".hashCode()) * 31 + 0;
        assertEquals(3968, expected, "Sanity check of expected value");
        assertEquals(expected, cache.hashCode(), "Null value should contribute 0 to the hash");
    }

    @Test
    void hashCodeSingleEntryBothNull() {
        TTLCache<String, String> cache = new TTLCache<>(10_000L, -1);
        cache.put(null, null);
        int expected = (31 * 1 + 0) * 31 + 0;
        assertEquals(961, expected, "Sanity check of expected value");
        assertEquals(expected, cache.hashCode(), "Both key and value null should produce hash 961");
    }

    @Test
    void hashCodeClearResets() {
        TTLCache<String, String> cache = new TTLCache<>(10_000L, -1);
        cache.put("x", "y");
        cache.put("y", "z");
        cache.clear();
        assertEquals(1, cache.hashCode(), "After clear the cache is empty, hashCode must be reset to 1");
    }

    @Test
    void hashCodeThreeEntriesOverflow() {
        TTLCache<String, String> cache = new TTLCache<>(10_000L, -1);
        cache.put("a", "b");
        cache.put("c", "d");
        cache.put("e", "f");
        int expected = 1;
        expected = 31 * expected + "a".hashCode();
        expected = 31 * expected + "b".hashCode();
        expected = 31 * expected + "c".hashCode();
        expected = 31 * expected + "d".hashCode();
        expected = 31 * expected + "e".hashCode();
        // overflow to negative
        expected = 31 * expected + "f".hashCode();
        assertEquals(-536882268, expected, "Sanity check of overflowed expected value");
        assertEquals(expected, cache.hashCode(), "Three entries should overflow to the documented negative hash");
    }

    @Test
    void hashCodeOverwriteExistingKey() {
        TTLCache<String, String> cache = new TTLCache<>(10_000L, -1);
        cache.put("a", "b");
        // overwrite
        cache.put("a", "c");
        int expected = (31 * 1 + "a".hashCode()) * 31 + "c".hashCode();
        assertEquals(4067, expected, "Sanity check of expected value");
        assertEquals(expected, cache.hashCode(), "Overwriting a key must reflect only the latest value in the hash");
    }

    @Test
    void hashCodeRemovalOfEntry() {
        TTLCache<String, String> cache = new TTLCache<>(10_000L, -1);
        cache.put("a", "b");
        cache.put("c", "d");
        cache.remove("a");
        int expected = (31 * 1 + "c".hashCode()) * 31 + "d".hashCode();
        assertEquals(4130, expected, "Sanity check of expected value");
        assertEquals(expected, cache.hashCode(), "After removal only remaining entries should contribute to the hash");
    }

    @Test
    void hashCodePutAllWithNulls() {
        TTLCache<String, String> cache = new TTLCache<>(10_000L, -1);
        Map<String, String> src = new LinkedHashMap<>();
        src.put(null, "x");
        src.put("y", null);
        src.put("z", "w");
        cache.putAll(src);
        int expected = 1;
        // null key
        expected = 31 * expected + 0;
        // value "x"
        expected = 31 * expected + "x".hashCode();
        // key "y"
        expected = 31 * expected + "y".hashCode();
        // null value
        expected = 31 * expected + 0;
        // key "z"
        expected = 31 * expected + "z".hashCode();
        // value "w"
        expected = 31 * expected + "w".hashCode();
        assertEquals(1001934813, expected, "Sanity check of expected value");
        assertEquals(expected, cache.hashCode(), "putAll with null keys/values must follow the same algorithm");
    }

    @Test
    void hashCodeClearThenAddNewEntry() {
        TTLCache<String, String> cache = new TTLCache<>(10_000L, -1);
        cache.put("any", "thing");
        cache.clear();
        cache.put("k", "v");
        int expected = (31 * 1 + "k".hashCode()) * 31 + "v".hashCode();
        assertEquals(4396, expected, "Sanity check of expected value");
        assertEquals(expected, cache.hashCode(), "Hash must be recomputed after a clear followed by a new entry");
    }

    @Test
    void hashCodeFiveEntriesOverflowTest() {
        TTLCache<String, String> cache = new TTLCache<>(10_000L, -1);
        cache.put("a", "b");
        cache.put("c", "d");
        cache.put("e", "f");
        cache.put("g", "h");
        cache.put("i", "j");
        int expected = 1;
        for (String key : new String[] { "a", "c", "e", "g", "i" }) {
            String value = String.valueOf((char) (key.charAt(0) + 1));
            expected = 31 * expected + key.hashCode();
            expected = 31 * expected + value.hashCode();
        }
        assertEquals(1863698278, expected, "Sanity check of expected overflowed value");
        assertEquals(expected, cache.hashCode(), "Five entries should produce the documented overflowed hash");
    }

    @Test
    void hashCodeNullHeadThrowsNPE() throws Exception {
        TTLCache<String, String> cache = new TTLCache<>(10_000L, -1);
        cache.put("a", "b");
        Field headField = TTLCache.class.getDeclaredField("head");
        headField.setAccessible(true);
        headField.set(cache, null);
        assertThrows(NullPointerException.class, cache::hashCode, "When head is null, hashCode() should throw NullPointerException");
    }

    @Test
    void hashCodeNullTailThrowsNPE() throws Exception {
        TTLCache<String, String> cache = new TTLCache<>(10_000L, -1);
        cache.put("a", "b");
        Field tailField = TTLCache.class.getDeclaredField("tail");
        tailField.setAccessible(true);
        tailField.set(cache, null);
        assertThrows(NullPointerException.class, cache::hashCode, "When tail is null, hashCode() should eventually dereference a null node and throw NPE");
    }

    @Test
    void hashCodeKeyHashCodeExceptionPropagates() {
        TTLCache<BadKey, String> cache = new TTLCache<>(10_000L, -1);
        cache.put(new BadKey(), "value");
        IllegalStateException ex = assertThrows(IllegalStateException.class, cache::hashCode, "Exception from key.hashCode() must propagate");
        assertEquals("BadKey hashCode failure", ex.getMessage());
    }

    @Test
    void hashCodeValueHashCodeExceptionPropagates() {
        TTLCache<String, BadValue> cache = new TTLCache<>(10_000L, -1);
        cache.put("key", new BadValue());
        RuntimeException ex = assertThrows(RuntimeException.class, cache::hashCode, "Exception from value.hashCode() must propagate");
        assertEquals("BadValue hashCode boom", ex.getMessage());
    }

//     @Override
//     public int hashCode() {
//         // empty cache – defined to be 1
//         if (size() == 0)
//             return 1;
//         // At this point the cache is non‑empty; a null head or tail indicates
//         // corrupted internal state and must result in NPE as required by the tests.
//         // may throw NPE if head is null
//         Node<K, V> n = head;
//         int h = 1;
//         while (true) {
//             // key/value may be null – handle per contract
//             Object k = n.key;
//             Object v = n.value;
//             h = 31 * h + (k == null ? 0 : k.hashCode());
//             h = 31 * h + (v == null ? 0 : v.hashCode());
//             // if we have reached the tail we are done; if tail is null this
//             // check will never succeed and the next iteration will NPE when
//             // trying to dereference n.next.
//             if (n == tail)
//                 break;
//             // may NPE if the list is broken
//             n = n.next;
//         }
//         return h;
//     }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof TTLCache))
            return false;
        TTLCache<?, ?> other = (TTLCache<?, ?>) o;
        return this.entrySet().equals(other.entrySet());
    }

    @Override
    public String toString() {
        return "TTLCache" + entrySet();
    }
}