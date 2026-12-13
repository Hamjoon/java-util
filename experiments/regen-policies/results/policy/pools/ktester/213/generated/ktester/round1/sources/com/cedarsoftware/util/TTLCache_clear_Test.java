package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

@ExtendWith(MockitoExtension.class)
class TTLCache_clear_Test {

    private TTLCache<Integer, String> ttlCache;

    @BeforeEach
    void setupBeforeEach() {
        // Create a cache with a long TTL so entries do not expire during the test
        ttlCache = new TTLCache<>(60_000, -1);
        // Populate the cache with a few entries that we will later clear
        ttlCache.put(1, "one");
        ttlCache.put(2, "two");
        ttlCache.put(3, "three");
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the reference; the cache itself does not need special shutdown per instance
        ttlCache = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the shared background purge thread used by TTLCache
        TTLCache.shutdown();
    }

    /**
     * Retrieves a private field from the given instance and makes it accessible.
     */
    private static Field getField(Class<?> clazz, String name) throws NoSuchFieldException {
        Field f = clazz.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }

    /**
     * Returns the internal ReentrantLock of a TTLCache instance.
     */
    private static ReentrantLock getLock(TTLCache<?, ?> cache) throws Exception {
        Field f = getField(TTLCache.class, "lock");
        return (ReentrantLock) f.get(cache);
    }

    /**
     * Returns the internal head node of a TTLCache instance.
     */
//     private static TTLCache.Node<?, ?> getHead(TTLCache<?, ?> cache) throws Exception {
//         Field f = getField(TTLCache.class, "head");
//         return f.get(cache);
//     }

    /**
     * Returns the internal tail node of a TTLCache instance.
     */
//     private static TTLCache.Node<?, ?> getTail(TTLCache<?, ?> cache) throws Exception {
//         Field f = getField(TTLCache.class, "tail");
//         return f.get(cache);
//     }

    @Test
    void testClearEmptiesCacheAndAllowsReuse() {
        // Verify the cache is populated before clear
        assertEquals(3, ttlCache.size(), "Cache should contain three entries before clear");
        assertFalse(ttlCache.isEmpty(), "Cache should not be empty before clear");
        assertEquals("one", ttlCache.get(1));
        assertEquals("two", ttlCache.get(2));
        assertEquals("three", ttlCache.get(3));
        // Invoke the method under test
        ttlCache.clear();
        // After clear, the cache must be empty
        assertEquals(0, ttlCache.size(), "Cache size should be zero after clear");
        assertTrue(ttlCache.isEmpty(), "Cache should be empty after clear");
        assertNull(ttlCache.get(1), "Getting any previous key should return null after clear");
        assertNull(ttlCache.get(2));
        assertNull(ttlCache.get(3));
        assertFalse(ttlCache.containsKey(1), "containsKey should be false after clear");
        assertFalse(ttlCache.containsKey(2));
        assertFalse(ttlCache.containsKey(3));
        // The cache should be reusable after clear
        ttlCache.put(10, "ten");
        ttlCache.put(20, "twenty");
        assertEquals(2, ttlCache.size(), "Cache should accept new entries after clear");
        assertEquals("ten", ttlCache.get(10));
        assertEquals("twenty", ttlCache.get(20));
    }

    /**
     * Returns the internal cacheMap of a TTLCache instance.
     */
    @SuppressWarnings("unchecked")
    private static ConcurrentMap<?, ?> getCacheMap(TTLCache<?, ?> cache) throws Exception {
        Field f = getField(TTLCache.class, "cacheMap");
        return (ConcurrentMap<?, ?>) f.get(cache);
    }

    @Test
    void testClearOnEmptyCache() throws Exception {
        TTLCache<String, Integer> emptyCache = new TTLCache<>(60_000, -1);
        // Ensure it's truly empty
        assertEquals(0, emptyCache.size());
        // Perform clear
        emptyCache.clear();
        // Verify internal map is still empty
        assertTrue(getCacheMap(emptyCache).isEmpty(), "Cache map should be empty after clear");
        // Verify linked‑list pointers are reset
        Object head = getHead(emptyCache);
        Object tail = getTail(emptyCache);
        Class<?> nodeClass = Class.forName("com.cedarsoftware.util.TTLCache$Node");
        Field next = getField(nodeClass, "next");
        Field prev = getField(nodeClass, "prev");
        assertSame(tail, next.get(head), "head.next should point to tail");
        assertSame(head, prev.get(tail), "tail.prev should point to head");
    }

    @Test
    void testLockReleasedAfterClear() throws Exception {
        ttlCache.clear();
        ReentrantLock lock = getLock(ttlCache);
        assertFalse(lock.isHeldByCurrentThread(), "Lock must not be held by the calling thread after clear returns");
    }

    @Test
    void testConcurrentClearSafety() throws Exception {
        final int threadCount = 5;
        ExecutorService exec = Executors.newFixedThreadPool(threadCount + 1);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount + 1);
        // Threads that add distinct entries
        for (int i = 0; i < threadCount; i++) {
            final int idx = i;
            exec.submit(() -> {
                try {
                    startLatch.await();
                    ttlCache.put(100 + idx, "val" + idx);
                } catch (InterruptedException ignored) {
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // Thread that calls clear()
        exec.submit(() -> {
            try {
                startLatch.await();
                ttlCache.clear();
            } catch (InterruptedException ignored) {
            } finally {
                doneLatch.countDown();
            }
        });
        // Release all threads
        startLatch.countDown();
        // Wait for completion
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "All threads should finish without deadlock");
        // Verify final state is empty and linked list reset
        assertEquals(0, ttlCache.size(), "Cache should be empty after concurrent clear");
        Object head = getHead(ttlCache);
        Object tail = getTail(ttlCache);
        Class<?> nodeClass = Class.forName("com.cedarsoftware.util.TTLCache$Node");
        Field next = getField(nodeClass, "next");
        Field prev = getField(nodeClass, "prev");
        assertSame(tail, next.get(head));
        assertSame(head, prev.get(tail));
        exec.shutdownNow();
    }

    @Test
    void testIdempotentClear() throws Exception {
        // First clear – cache is populated
        ttlCache.clear();
        assertEquals(0, ttlCache.size());
        // Second clear – should be a no‑op but must not throw
        ttlCache.clear();
        assertEquals(0, ttlCache.size());
        // Verify lock is released after each call
        ReentrantLock lock = getLock(ttlCache);
        assertFalse(lock.isHeldByCurrentThread(), "Lock must be released after idempotent clear");
    }

    @Test
    void testClearAfterPutAll() throws Exception {
        Map<String, Integer> map = new HashMap<>();
        map.put("X", 10);
        map.put("Y", 20);
        map.put("Z", 30);
        TTLCache<String, Integer> cache = new TTLCache<>(60_000, -1);
        cache.putAll(map);
        assertEquals(3, cache.size());
        cache.clear();
        assertEquals(0, cache.size(), "Cache size should be zero after clear");
        Object head = getHead(cache);
        Object tail = getTail(cache);
        Class<?> nodeClass = Class.forName("com.cedarsoftware.util.TTLCache$Node");
        Field next = getField(nodeClass, "next");
        Field prev = getField(nodeClass, "prev");
        assertSame(tail, next.get(head));
        assertSame(head, prev.get(tail));
    }

    @Test
    void testClearResetsIterator() throws Exception {
        ttlCache.put(4, "four");
        ttlCache.put(5, "five");
        Iterator<Map.Entry<Integer, String>> iterator = ttlCache.entrySet().iterator();
        // Clear while iterator exists
        ttlCache.clear();
        // The iterator should now report no further elements (no CME)
        assertFalse(iterator.hasNext(), "Iterator should have no next element after clear");
    }

    @Test
    void testClearDoesNotAffectOtherCacheInstances() throws Exception {
        TTLCache<String, Integer> cacheA = new TTLCache<>(60_000, -1);
        TTLCache<String, Integer> cacheB = new TTLCache<>(60_000, -1);
        cacheA.put("A1", 100);
        cacheB.put("B1", 200);
        cacheB.put("B2", 300);
        assertEquals(1, cacheA.size());
        assertEquals(2, cacheB.size());
        cacheA.clear();
        // Cache A should be empty
        assertEquals(0, cacheA.size());
        Object headA = getHead(cacheA);
        Object tailA = getTail(cacheA);
        Class<?> nodeClass = Class.forName("com.cedarsoftware.util.TTLCache$Node");
        Field next = getField(nodeClass, "next");
        Field prev = getField(nodeClass, "prev");
        assertSame(tailA, next.get(headA));
        assertSame(headA, prev.get(tailA));
        // Cache B must remain unchanged
        assertEquals(2, cacheB.size());
        assertEquals(200, cacheB.get("B1"));
        assertEquals(300, cacheB.get("B2"));
    }

    @Test
    void testClearWhileAnotherThreadHoldsLock() throws Exception {
        ReentrantLock lock = getLock(ttlCache);
        CountDownLatch lockAcquired = new CountDownLatch(1);
        CountDownLatch lockRelease = new CountDownLatch(1);
        Thread holder = new Thread(() -> {
            lock.lock();
            try {
                // signal that lock is held
                lockAcquired.countDown();
                // Hold the lock for a short period
                lockRelease.await(2, TimeUnit.SECONDS);
            } catch (InterruptedException ignored) {
            } finally {
                lock.unlock();
            }
        });
        holder.start();
        // Ensure the holder thread has taken the lock
        assertTrue(lockAcquired.await(2, TimeUnit.SECONDS), "Lock holder thread should acquire lock");
        // Now call clear() – it should block until the lock is released
        long start = System.nanoTime();
        ttlCache.clear();
        long durationMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
        // Release the holder thread (if still waiting)
        lockRelease.countDown();
        holder.join();
        // Verify that clear() waited at least a short moment (ensuring it blocked)
        assertTrue(durationMs >= 10, "clear() should have waited for the lock to be released");
        // Final state checks
        assertEquals(0, ttlCache.size(), "Cache should be empty after clear");
        Object head = getHead(ttlCache);
        Object tail = getTail(ttlCache);
        Class<?> nodeClass = Class.forName("com.cedarsoftware.util.TTLCache$Node");
        Field next = getField(nodeClass, "next");
        Field prev = getField(nodeClass, "prev");
        assertSame(tail, next.get(head));
        assertSame(head, prev.get(tail));
        assertFalse(lock.isHeldByCurrentThread(), "Lock must be released after clear");
    }

    @Test
    void testClearWithNullCacheMapThrowsNPE() throws Exception {
        TTLCache<Integer, String> cache = new TTLCache<>(60_000, -1);
        // Use reflection to set cacheMap to null
        Field mapField = getField(TTLCache.class, "cacheMap");
        mapField.set(cache, null);
        // Expect NPE when clear() attempts to invoke cacheMap.clear()
        assertThrows(NullPointerException.class, cache::clear, "clear() should throw NullPointerException when cacheMap is null");
    }
}