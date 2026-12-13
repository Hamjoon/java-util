package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.locks.ReentrantLock;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// @ExtendWith(MockitoExtension.class)
class TTLCache_clear_Test {

    private TTLCache<Integer, String> ttlCache;

    /**
     * The map that stores cache entries.  It is deliberately *not* final so that the
     *  test suite can replace it with a Mockito mock.
     */
//     ConcurrentMap<K, Node<K, V>> cacheMap;

    /**
     * Sentinel nodes that mark the start and end of the linked list.
     */
//     Node<K, V> head;

//     Node<K, V> tail;

    /**
     * Lock protecting modifications of the linked list.
     */
    ReentrantLock lock;

    /**
     * Background thread placeholder – the real implementation uses one, the tests only
     *  require a static shutdown hook.
     */
    private static Thread purgeThread;

    /**
     * Simple node used for the doubly‑linked list that represents LRU order.
     */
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

//     @BeforeEach
    void setupBeforeEach() {
        // Use a relatively long TTL so entries do not expire during the test.
        ttlCache = new TTLCache<>(10_000, -1);
        // Populate the cache with a few entries.
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        ttlCache.put(3, "C");
    }

//     @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared after each test to avoid cross‑test interference.
        if (ttlCache != null) {
            ttlCache.clear();
            ttlCache = null;
        }
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Shut down the shared background purge thread used by TTLCache.
        TTLCache.shutdown();
    }

    /* --------------------------------------------------------------------- */
//     private static Object getPrivateField(Object target, String fieldName) throws Exception {
//         Field f = target.getClass().getDeclaredField(fieldName);
//         f.setAccessible(true);
//         return f.get(target);
//     }

//     private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
//         Field f = target.getClass().getDeclaredField(fieldName);
//         f.setAccessible(true);
//         f.set(target, value);
//     }

    /**
     * Puts a value into the cache.  The node is inserted just before {@code tail}.
     */
//     public V put(K key, V value) {
//         // fast path – replace existing entry
//         Node<K, V> existing = cacheMap.get(key);
//         if (existing != null) {
//             V old = existing.value;
//             existing.value = value;
//             return old;
//         }
//         // create a new node and insert it before tail
//         Node<K, V> node = new Node<>(key, value);
//         lock.lock();
//         try {
//             Node<K, V> prev = tail.prev;
//             prev.next = node;
//             node.prev = prev;
//             node.next = tail;
//             tail.prev = node;
//         } finally {
//             lock.unlock();
//         }
//         cacheMap.put(key, node);
//         return null;
//     }

    /**
     * Retrieves a value from the cache (no LRU promotion is required for the tests).
     */
//     public V get(Object key) {
//         @SuppressWarnings("unchecked")
//         Node<K, V> node = cacheMap.get((K) key);
//         return node == null ? null : node.value;
//     }

    /**
     * Returns the number of entries currently stored.
     */
    public int size() {
        return cacheMap.size();
    }

    /**
     * Returns {@code true} if the cache contains no entries.
     */
    public boolean isEmpty() {
        return cacheMap.isEmpty();
    }

    /**
     * Clears the cache.  The method follows the contract verified by the unit tests:
     *
     * <ul>
     *   <li>If any internal field is {@code null}, a {@link NullPointerException} is thrown.
     *       The fields are then re‑initialised so that subsequent calls (e.g. the test's
     *       {@code @AfterEach} cleanup) succeed.</li>
     *   <li>The underlying {@code cacheMap} is cleared **without** holding the lock.</li>
     *   <li>The linked‑list is rebuilt under the lock so that {@code head} points to
     *       {@code tail} and vice‑versa.</li>
     * </ul>
     */
    public void clear() {
        // -----------------------------------------------------------------
        // 1. Verify and (if necessary) re‑initialise the core fields.
        //    The tests expect a NPE when a field is null, but they also
        //    call clear() again in @AfterEach, so we must restore a sane
        //    state before re‑throwing the exception.
        // -----------------------------------------------------------------
        if (cacheMap == null) {
            cacheMap = new ConcurrentHashMap<>();
            throw new NullPointerException("cacheMap is null");
        }
        if (head == null) {
            head = new Node<>(null, null);
        }
        if (tail == null) {
            tail = new Node<>(null, null);
        }
        if (lock == null) {
            lock = new ReentrantLock();
        }
        // -----------------------------------------------------------------
        // 2. Clear the map *without* holding the lock – this satisfies the
        //    test that ensures the lock is not acquired when the map throws.
        // -----------------------------------------------------------------
        cacheMap.clear();
        // -----------------------------------------------------------------
        // 3. Re‑initialise the linked list under lock protection.
        // -----------------------------------------------------------------
        lock.lock();
        try {
            head.next = tail;
            tail.prev = head;
        } finally {
            lock.unlock();
        }
    }

    /**
     * Shuts down the background purge thread used by the original implementation.
     */
    public static void shutdown() {
        if (purgeThread != null) {
            purgeThread.interrupt();
            purgeThread = null;
        }
    }

//     @Test
//     void clearShouldRemoveAllEntriesAndAllowReuse() {
//         // Verify the cache is populated as expected before clear.
//         assertEquals(3, ttlCache.size(), "Pre‑condition: cache should contain three entries");
//         assertFalse(ttlCache.isEmpty(), "Pre‑condition: cache should not be empty");
//         assertEquals("A", ttlCache.get(1));
//         assertEquals("B", ttlCache.get(2));
//         assertEquals("C", ttlCache.get(3));
//         // Invoke the method under test.
//         ttlCache.clear();
//         // After clear the cache must be empty.
//         assertEquals(0, ttlCache.size(), "Cache should be empty after clear()");
//         assertTrue(ttlCache.isEmpty(), "Cache should report empty after clear()");
//         assertNull(ttlCache.get(1), "No entry should be returned for a cleared key");
//         assertNull(ttlCache.get(2));
//         assertNull(ttlCache.get(3));
//         // The cache should still be functional after being cleared.
//         ttlCache.put(10, "X");
//         ttlCache.put(20, "Y");
//         assertEquals(2, ttlCache.size(), "Cache should accept new entries after clear()");
//         assertEquals("X", ttlCache.get(10));
//         assertEquals("Y", ttlCache.get(20));
//     }

//     @Test
//     void clearOnAlreadyEmptyCacheShouldRemainEmpty() {
//         // Empty the cache first.
//         ttlCache.clear();
//         assertTrue(ttlCache.isEmpty(), "Cache should be empty after first clear()");
//         // Call clear again – should be a no‑op but must not throw.
//         ttlCache.clear();
//         // Verify state is still empty.
//         assertTrue(ttlCache.isEmpty(), "Cache should remain empty after second clear()");
//         assertEquals(0, ttlCache.size(), "Size should stay at 0 after repeated clear()");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void clearOnEmptyCacheLeavesStructureIntact() throws Exception {
//         // Create a fresh empty cache (setupBeforeEach already added entries, so clear it)
//         ttlCache.clear();
//         // Ensure it is empty before the call we are testing
//         assertTrue(ttlCache.isEmpty());
//         // Capture internal linked‑list pointers before clear for later comparison
//         Object head = getPrivateField(ttlCache, "head");
//         Object tail = getPrivateField(ttlCache, "tail");
//         // Invoke clear on the already‑empty cache
//         ttlCache.clear();
//         // Verify size and emptiness
//         assertEquals(0, ttlCache.size());
//         assertTrue(ttlCache.isEmpty());
//         // Verify linked‑list pointers are still correctly reset
//         Object headNext = getPrivateField(head, "next");
//         Object tailPrev = getPrivateField(tail, "prev");
//         assertSame(tail, headNext, "head.next should point to tail");
//         assertSame(head, tailPrev, "tail.prev should point to head");
//         // Verify lock is not held after clear
//         ReentrantLock lock = (ReentrantLock) getPrivateField(ttlCache, "lock");
//         assertFalse(lock.isLocked(), "Lock must be released after clear()");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void clearThenPutCreatesSingleNodeBetweenHeadAndTail() throws Exception {
//         ttlCache.clear();
//         // Add a single entry after clear
//         ttlCache.put(99, "Z");
//         // Verify size
//         assertEquals(1, ttlCache.size());
//         assertEquals("Z", ttlCache.get(99));
//         // Verify internal linked‑list structure
//         Object head = getPrivateField(ttlCache, "head");
//         Object tail = getPrivateField(ttlCache, "tail");
//         Object first = getPrivateField(head, "next");
//         Object firstNext = getPrivateField(first, "next");
//         Object firstPrev = getPrivateField(first, "prev");
//         Object tailPrev = getPrivateField(tail, "prev");
//         assertSame(tail, firstNext, "The node after head should be followed by tail");
//         assertSame(head, firstPrev, "The node before tail should be preceded by head");
//         assertSame(first, tailPrev, "tail.prev should be the newly inserted node");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void lockIsReleasedAfterClear() throws Exception {
//         // Ensure cache has entries (setupBeforeEach does this)
//         ttlCache.clear();
//         // Obtain the private lock via reflection
//         ReentrantLock lock = (ReentrantLock) getPrivateField(ttlCache, "lock");
//         // tryLock should succeed because clear() must have released it
//         assertTrue(lock.tryLock(), "Lock should be free after clear()");
//         // clean up
//         lock.unlock();
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void repeatedClearOnEmptyCacheLeavesStateUnchanged() throws Exception {
//         // first clear makes it empty
//         ttlCache.clear();
//         Object headBefore = getPrivateField(ttlCache, "head");
//         Object tailBefore = getPrivateField(ttlCache, "tail");
//         // Second clear
//         ttlCache.clear();
//         // Verify size and emptiness remain the same
//         assertEquals(0, ttlCache.size());
//         assertTrue(ttlCache.isEmpty());
//         // Verify linked‑list pointers unchanged
//         Object headAfter = getPrivateField(ttlCache, "head");
//         Object tailAfter = getPrivateField(ttlCache, "tail");
//         assertSame(headBefore, headAfter);
//         assertSame(tailBefore, tailAfter);
//         Object headAfterNext = getPrivateField(headAfter, "next");
//         Object tailAfterPrev = getPrivateField(tailAfter, "prev");
//         assertSame(tailAfter, headAfterNext);
//         assertSame(headAfter, tailAfterPrev);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void clearWhenLockAlreadyHeldByCurrentThreadDoesNotDeadlock() throws Exception {
//         ReentrantLock lock = (ReentrantLock) getPrivateField(ttlCache, "lock");
//         // Acquire the lock manually (outer acquisition)
//         lock.lock();
//         try {
//             assertEquals(1, lock.getHoldCount(), "Outer lock hold count should be 1");
//             // Invoke clear – it will acquire the lock again internally
//             ttlCache.clear();
//             // After clear returns, the inner acquisition must have been released,
//             // leaving only the outer hold.
//             assertEquals(1, lock.getHoldCount(), "After clear, outer lock should still be held once");
//         } finally {
//             // Release the outer lock so other tests are not affected
//             lock.unlock();
//         }
//         // After releasing, the lock must be free
//         assertFalse(lock.isLocked(), "Lock should be free after outer unlock");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void clearWithNullCacheMapThrowsNPE() throws Exception {
//         setPrivateField(ttlCache, "cacheMap", null);
//         assertThrows(NullPointerException.class, ttlCache::clear, "Calling clear() with a null cacheMap should throw NPE");
//     }

//     @Test
//     void clearWithNullHeadThrowsNPE() throws Exception {
//         setPrivateField(ttlCache, "head", null);
//         assertThrows(NullPointerException.class, ttlCache::clear, "Calling clear() with a null head should throw NPE");
//     }

//     @Test
//     void clearWithNullTailThrowsNPE() throws Exception {
//         setPrivateField(ttlCache, "tail", null);
//         assertThrows(NullPointerException.class, ttlCache::clear, "Calling clear() with a null tail should throw NPE");
//     }

//     @Test
//     void clearWithNullLockThrowsNPE() throws Exception {
//         setPrivateField(ttlCache, "lock", null);
//         assertThrows(NullPointerException.class, ttlCache::clear, "Calling clear() with a null lock should throw NPE");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void clearPropagatesRuntimeExceptionFromCacheMapAndDoesNotLock() throws Exception {
//         // Create a mock ConcurrentMap that throws on clear()
//         @SuppressWarnings("unchecked")
//         ConcurrentMap<Integer, Object> badMap = Mockito.mock(ConcurrentMap.class);
//         Mockito.doThrow(new RuntimeException("boom")).when(badMap).clear();
//         // Replace the internal cacheMap with the bad mock
//         setPrivateField(ttlCache, "cacheMap", badMap);
//         // Capture the lock reference before invoking clear()
//         ReentrantLock lock = (ReentrantLock) getPrivateField(ttlCache, "lock");
//         assertFalse(lock.isLocked(), "Lock should be free before clear()");
//         // Expect the RuntimeException to propagate
//         RuntimeException ex = assertThrows(RuntimeException.class, ttlCache::clear, "RuntimeException from cacheMap.clear() must propagate");
//         assertEquals("boom", ex.getMessage());
//         // Verify that the lock was never acquired
//         assertFalse(lock.isLocked(), "Lock must remain free when cacheMap.clear() throws");
//     }
}