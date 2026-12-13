package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.function.Executable;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.concurrent.*;
import java.util.concurrent.locks.Lock;
import org.mockito.InOrder;

class LockingLRUCacheStrategy_clear_Test {

    private static final int CAPACITY = 5;

    private LockingLRUCacheStrategy<String, Integer> cache;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh cache for each test and populate it with a few entries
        cache = new LockingLRUCacheStrategy<>(CAPACITY);
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the reference – helps GC in larger test suites
        cache = null;
    }

    @Test
    void clear_RemovesAllEntriesAndResetsState() {
        // Pre‑condition: cache contains three entries
        assertEquals(3, cache.size(), "Cache should contain three entries before clear");
        assertFalse(cache.isEmpty(), "Cache should not be empty before clear");
        assertTrue(cache.containsKey("one"));
        assertTrue(cache.containsKey("two"));
        assertTrue(cache.containsKey("three"));
        assertEquals(1, cache.get("one"));
        assertEquals(2, cache.get("two"));
        assertEquals(3, cache.get("three"));
        // Act
        cache.clear();
        // Post‑condition: cache is empty and behaves as a fresh instance
        assertEquals(0, cache.size(), "Cache size should be zero after clear");
        assertTrue(cache.isEmpty(), "Cache should be empty after clear");
        assertFalse(cache.containsKey("one"));
        assertFalse(cache.containsKey("two"));
        assertFalse(cache.containsKey("three"));
        assertNull(cache.get("one"));
        assertNull(cache.get("two"));
        assertNull(cache.get("three"));
    }

    @Test
    void clear_AllowsSubsequentPutAndGetOperations() {
        // Act: clear the cache first
        cache.clear();
        // Verify that we can put new entries after a clear
        cache.put("alpha", 100);
        cache.put("beta", 200);
        assertEquals(2, cache.size(), "Cache should contain two entries after re‑populating");
        assertFalse(cache.isEmpty(), "Cache should not be empty after adding new entries");
        assertEquals(100, cache.get("alpha"));
        assertEquals(200, cache.get("beta"));
        assertTrue(cache.containsKey("alpha"));
        assertTrue(cache.containsKey("beta"));
    }

    @Test
    void clear_IsIdempotentWhenCalledMultipleTimes() {
        // First clear
        cache.clear();
        // Cache should already be empty
        assertEquals(0, cache.size());
        assertTrue(cache.isEmpty());
        // Second clear – should not throw or change state
        cache.clear();
        // Still empty
        assertEquals(0, cache.size());
        assertTrue(cache.isEmpty());
    }

    @Test
    void clear_DoesNotThrowWhenCacheIsAlreadyEmpty() {
        // Empty the cache manually
        cache.clear();
        // Ensure no exception is thrown on another clear
        assertDoesNotThrow(() -> cache.clear());
        assertEquals(0, cache.size());
        assertTrue(cache.isEmpty());
    }

    /**
     * Verify that after {@code clear()} the internal doubly‑linked list
     * is reset (head → tail and tail → head).
     */
    @Test
    void clearResetsLinkedListPointers() throws Exception {
        // Pre‑condition: list is populated
        // first clear to have a known state
        cache.clear();
        cache.put("a", 10);
        cache.put("b", 20);
        // Act
        cache.clear();
        // Access private fields via reflection
        Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
        Field tailField = LockingLRUCacheStrategy.class.getDeclaredField("tail");
        headField.setAccessible(true);
        tailField.setAccessible(true);
        Object head = headField.get(cache);
        Object tail = tailField.get(cache);
        Field nextField = head.getClass().getDeclaredField("next");
        Field prevField = tail.getClass().getDeclaredField("prev");
        nextField.setAccessible(true);
        prevField.setAccessible(true);
        assertSame(tail, nextField.get(head), "After clear, head.next should point to tail");
        assertSame(head, prevField.get(tail), "After clear, tail.prev should point to head");
    }

    /**
     * Ensure that the lock is acquired and released during a normal clear().
     * Uses a Mockito mock to verify the interactions.
     */
    @Test
    void clear_UsesLockProperly() throws Exception {
        // Replace the real lock with a Mockito mock
        Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        Lock mockLock = Mockito.mock(Lock.class);
        lockField.set(cache, mockLock);
        // Act
        cache.clear();
        // Verify order of lock/unlock calls
        InOrder inOrder = Mockito.inOrder(mockLock);
        inOrder.verify(mockLock).lock();
        inOrder.verify(mockLock).unlock();
        Mockito.verifyNoMoreInteractions(mockLock);
    }

    /**
     * Verify that after a successful clear the lock can be re‑acquired
     * immediately (i.e., clear does not leave the lock in a locked state).
     */
    @Test
    void clear_ReleasesLockAfterNormalExecution() throws Exception {
        // should release the lock
        cache.clear();
        Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        Lock lock = (Lock) lockField.get(cache);
        // tryLock returns true only if the lock is free
        assertTrue(lock.tryLock(), "Lock should be free after clear()");
        // clean up
        lock.unlock();
    }

    /**
     * Simulate a corrupted internal state (tail == null) causing an exception.
     * The test asserts that the exception propagates and that the lock is still released.
     */
    @Test
    // guard against deadlock
    @Timeout(5)
    void clearEnsuresLockReleaseOnException() throws Exception {
        // Corrupt the tail field
        Field tailField = LockingLRUCacheStrategy.class.getDeclaredField("tail");
        tailField.setAccessible(true);
        tailField.set(cache, null);
        // Run clear in another thread to capture the exception
        ExecutorService exec = Executors.newSingleThreadExecutor();
        Future<?> future = exec.submit(() -> {
            // expected to throw NPE
            cache.clear();
        });
        exec.shutdown();
        ExecutionException ee = assertThrows(ExecutionException.class, future::get, "clear() should throw an exception when tail is null");
        assertTrue(ee.getCause() instanceof NullPointerException, "Root cause must be NullPointerException");
        // After the exception the lock must be free
        Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        Lock lock = (Lock) lockField.get(cache);
        assertTrue(lock.tryLock(), "Lock must be released even when clear() throws");
        lock.unlock();
    }

    /**
     * Verify that clear() does not throw when the cache is already empty.
     */
    @Test
    void clearWhenCacheIsEmpty() {
        // Empty the cache first
        cache.clear();
        // Second clear on an empty cache – should be a no‑op
        assertDoesNotThrow(() -> cache.clear(), "Calling clear on an already empty cache must not throw");
        assertEquals(0, cache.size());
        assertTrue(cache.isEmpty());
    }

    /**
     * Force a NullPointerException by setting the internal {@code head} field to null.
     */
    @Test
    void clearWhenHeadIsNull() throws Exception {
        Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
        headField.setAccessible(true);
        headField.set(cache, null);
        assertThrows(NullPointerException.class, cache::clear, "clear() should throw NPE when head is null");
    }

    /**
     * Force a NullPointerException by setting the internal {@code tail} field to null.
     */
    @Test
    void clearWhenTailIsNull() throws Exception {
        Field tailField = LockingLRUCacheStrategy.class.getDeclaredField("tail");
        tailField.setAccessible(true);
        tailField.set(cache, null);
        assertThrows(NullPointerException.class, cache::clear, "clear() should throw NPE when tail is null");
    }

    /**
     * Force a NullPointerException by setting the internal {@code cache} field to null.
     */
    @Test
    void clearWhenCacheIsNull() throws Exception {
        Field cacheField = LockingLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        cacheField.set(cache, null);
        assertThrows(NullPointerException.class, cache::clear, "clear() should throw NPE when internal cache map is null");
    }

    /**
     * Verify that after a clear the cache can accept new entries.
     */
    @Test
    void clearAllowsSubsequentPut() {
        cache.clear();
        cache.put("newKey", 999);
        assertEquals(1, cache.size());
        assertEquals(999, cache.get("newKey"));
        assertTrue(cache.containsKey("newKey"));
    }

    /**
     * Ensure that the lock is not held after clear() even when another thread
     * is trying to acquire it concurrently.
     */
    @Test
    @Timeout(5)
    void clearReleasesLockWhenCalledConcurrently() throws Exception {
        // Use a CountDownLatch to synchronize the start of clear()
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch clearDoneLatch = new CountDownLatch(1);
        // Thread that calls clear()
        Thread clearer = new Thread(() -> {
            try {
                // wait until main thread signals
                startLatch.await();
                cache.clear();
            } catch (InterruptedException ignored) {
            } finally {
                clearDoneLatch.countDown();
            }
        });
        clearer.start();
        // Signal the clearer thread to start
        startLatch.countDown();
        // Wait for clear to finish
        assertTrue(clearDoneLatch.await(3, TimeUnit.SECONDS), "clear() should finish quickly");
        // After clear, attempt to acquire the lock directly via reflection
        Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        Lock lock = (Lock) lockField.get(cache);
        assertTrue(lock.tryLock(), "Lock must be free after concurrent clear()");
        lock.unlock();
    }
}
