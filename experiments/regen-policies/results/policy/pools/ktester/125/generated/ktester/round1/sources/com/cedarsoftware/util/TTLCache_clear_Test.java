package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TTLCache_clear_Test {

    private TTLCache<Integer, String> ttlCache;

    /**
     * Creates a fresh cache instance before each test.
     * A very large TTL is used so that entries do not expire during the test execution.
     */
    @BeforeEach
    void setupBeforeEach() {
        // ttl = 1 hour, no size limit, default cleanup interval (60 seconds)
        ttlCache = new TTLCache<>(3_600_000L, -1);
    }

    /**
     * Clears the reference to help GC; not strictly required but keeps the test tidy.
     */
    @AfterEach
    void teardownAfterEach() {
        ttlCache = null;
    }

    /**
     * Shuts down the shared purge‑executor used by TTLCache to avoid thread leaks.
     */
    @AfterAll
    static void teardownAfterAll() {
        TTLCache.shutdown();
    }

    /**
     * Returns the value of a private field (including final fields).
     */
    private static Object getPrivateField(Object target, String name) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Sets a private field to the supplied value (including final fields).
     */
    private static void setPrivateField(Object target, String name, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Retrieves a field from an arbitrary object (used for Node's next/prev).
     */
    private static Object getField(Object target, String name) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Verifies that {@code clear()} removes all entries and that the cache reports
     * an empty state via its public API.
     */
    @Test
    void testClearEmptiesCache() {
        // arrange – populate the cache
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        ttlCache.put(3, "C");
        assertEquals(3, ttlCache.size(), "Pre‑condition: cache should contain three entries");
        assertFalse(ttlCache.isEmpty(), "Pre‑condition: cache should not be empty");
        assertEquals("A", ttlCache.get(1));
        assertEquals("B", ttlCache.get(2));
        assertEquals("C", ttlCache.get(3));
        // act – clear the cache
        ttlCache.clear();
        // assert – cache is empty and behaves as a fresh instance
        assertEquals(0, ttlCache.size(), "Cache size must be zero after clear()");
        assertTrue(ttlCache.isEmpty(), "Cache must be empty after clear()");
        assertNull(ttlCache.get(1), "Getting any previous key must return null after clear()");
        assertNull(ttlCache.get(2));
        assertNull(ttlCache.get(3));
        assertFalse(ttlCache.containsKey(1), "containsKey must be false after clear()");
        assertFalse(ttlCache.containsKey(2));
        assertFalse(ttlCache.containsKey(3));
    }

    /**
     * Ensures that after a {@code clear()} the cache can be reused normally.
     * This indirectly validates that the internal linked‑list used for LRU tracking
     * has been reset.
     */
    @Test
    void testClearAllowsReuse() {
        // arrange – fill cache and clear it
        ttlCache.put(10, "X");
        ttlCache.put(20, "Y");
        ttlCache.clear();
        // act – add new entries after clear
        ttlCache.put(30, "Z");
        ttlCache.put(40, "W");
        // assert – new entries are present and old ones are gone
        assertEquals(2, ttlCache.size(), "Cache should contain exactly the newly added entries");
        assertNull(ttlCache.get(10), "Old entry should not be present after clear()");
        assertNull(ttlCache.get(20));
        assertEquals("Z", ttlCache.get(30));
        assertEquals("W", ttlCache.get(40));
        assertTrue(ttlCache.containsKey(30));
        assertTrue(ttlCache.containsKey(40));
    }

    /**
     * clear on empty cache – verifies that the internal linked list is reset.
     */
    @Test
    void testClearOnEmptyCache() throws Exception {
        // pre‑condition: freshly created cache is empty
        assertEquals(0, ttlCache.size());
        assertTrue(ttlCache.isEmpty());
        ttlCache.clear();
        // map must still be empty
        ConcurrentMap<?, ?> map = (ConcurrentMap<?, ?>) getPrivateField(ttlCache, "cacheMap");
        assertTrue(map.isEmpty());
        // verify linked‑list pointers
        Object head = getPrivateField(ttlCache, "head");
        Object tail = getPrivateField(ttlCache, "tail");
        assertSame(tail, getField(head, "next"), "head.next should point to tail after clear()");
        assertSame(head, getField(tail, "prev"), "tail.prev should point to head after clear()");
    }

    /**
     * clear after populating cache – checks map emptiness, linked‑list reset,
     * and that previously stored keys are no longer accessible.
     */
    @Test
    void testClearAfterPopulatingCache() throws Exception {
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        ttlCache.put(3, "C");
        // sanity check before clear
        assertEquals(3, ttlCache.size());
        assertEquals("A", ttlCache.get(1));
        assertEquals("B", ttlCache.get(2));
        assertEquals("C", ttlCache.get(3));
        ttlCache.clear();
        // map must be empty
        ConcurrentMap<?, ?> map = (ConcurrentMap<?, ?>) getPrivateField(ttlCache, "cacheMap");
        assertTrue(map.isEmpty());
        // linked‑list reset
        Object head = getPrivateField(ttlCache, "head");
        Object tail = getPrivateField(ttlCache, "tail");
        assertSame(tail, getField(head, "next"));
        assertSame(head, getField(tail, "prev"));
        // old entries must be absent
        assertNull(ttlCache.get(1));
        assertNull(ttlCache.get(2));
        assertNull(ttlCache.get(3));
        assertFalse(ttlCache.containsKey(1));
        assertFalse(ttlCache.containsKey(2));
        assertFalse(ttlCache.containsKey(3));
    }

    /**
     * clear while another thread holds the internal lock – ensures no dead‑lock
     * and that the lock is released after clear() returns.
     */
    @Test
    void testClearWithConcurrentModification() throws Exception {
        ttlCache.put(42, "answer");
        // Obtain the private lock instance
        ReentrantLock lock = (ReentrantLock) getPrivateField(ttlCache, "lock");
        CountDownLatch lockAcquired = new CountDownLatch(1);
        CountDownLatch releaseLock = new CountDownLatch(1);
        Thread holder = new Thread(() -> {
            lock.lock();
            try {
                // signal that we hold the lock
                lockAcquired.countDown();
                // wait until main thread finishes clear()
                releaseLock.await(5, TimeUnit.SECONDS);
            } catch (InterruptedException ignored) {
            } finally {
                lock.unlock();
            }
        });
        holder.start();
        // Wait until the other thread has locked the cache
        assertTrue(lockAcquired.await(2, TimeUnit.SECONDS), "Lock holder thread did not acquire lock in time");
        // Now call clear() – it must block until the holder releases the lock
        CompletableFuture<Void> clearFuture = CompletableFuture.runAsync(ttlCache::clear);
        // give it a moment to attempt acquisition
        Thread.sleep(100);
        // release the lock held by the other thread
        releaseLock.countDown();
        // clear should now complete
        // throws if dead‑locked
        clearFuture.get(2, TimeUnit.SECONDS);
        // After clear, the lock must be free – tryLock should succeed
        assertTrue(lock.tryLock(), "Lock should be free after clear() returns");
        lock.unlock();
        holder.join();
    }

    /**
     * clear when the internal cacheMap field is null – expects NullPointerException.
     */
    @Test
    void testClearWithNullCacheMap() throws Exception {
        setPrivateField(ttlCache, "cacheMap", null);
        assertThrows(NullPointerException.class, ttlCache::clear, "Calling clear() with a null cacheMap should throw NPE");
    }

    /**
     * clear when the internal head node is null – expects NullPointerException.
     */
    @Test
    void testClearWithNullHead() throws Exception {
        setPrivateField(ttlCache, "head", null);
        assertThrows(NullPointerException.class, ttlCache::clear, "Calling clear() with a null head should throw NPE");
    }

    /**
     * clear when the internal tail node is null – expects NullPointerException.
     */
    @Test
    void testClearWithNullTail() throws Exception {
        setPrivateField(ttlCache, "tail", null);
        assertThrows(NullPointerException.class, ttlCache::clear, "Calling clear() with a null tail should throw NPE");
    }

    /**
     * clear propagates a RuntimeException thrown by the underlying map
     * and still releases the lock.
     */
    @Test
    void testClearPropagatesRuntimeExceptionFromMap() throws Exception {
        // Mock a ConcurrentMap that throws on clear()
        @SuppressWarnings("unchecked")
        ConcurrentMap<Integer, ?> mockMap = mock(ConcurrentMap.class);
        doThrow(new RuntimeException("mock failure")).when(mockMap).clear();
        // Replace the real map with the mock
        setPrivateField(ttlCache, "cacheMap", mockMap);
        // Obtain the private lock for later verification
        ReentrantLock lock = (ReentrantLock) getPrivateField(ttlCache, "lock");
        RuntimeException ex = assertThrows(RuntimeException.class, ttlCache::clear, "clear() should propagate RuntimeException from cacheMap.clear()");
        assertEquals("mock failure", ex.getMessage());
        // The lock must have been released despite the exception
        assertTrue(lock.tryLock(), "Lock must be released even when clear() throws");
        lock.unlock();
    }
}
