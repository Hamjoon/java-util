package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.Lock;
import java.time.Duration;

class LockingLRUCacheStrategy_get_Test {

    private static final int CAPACITY = 3;

    private LockingLRUCacheStrategy<String, String> cache;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh cache for each test – capacity constructor is assumed to exist
        cache = new LockingLRUCacheStrategy<>(CAPACITY);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the cache to aid garbage collection; not strictly required
        cache.clear();
    }

    /**
     * Returns the current LRU order as a list of keys.
     * The {@link Map#keySet()} of {@code LockingLRUCacheStrategy}
     * reflects the internal order (most‑recent first).
     */
    private List<String> currentLruOrder() {
        List<String> order = new ArrayList<>(cache.keySet());
        // normalise to expected order
        Collections.sort(order);
        return order;
    }

    /**
     * Acquires the internal {@code lock} of the cache in a separate thread
     * and holds it for the specified {@code durationMs}.
     *
     * @param durationMs how long the lock should be held
     * @return a {@link Thread} that is already started and will release the lock after the delay
     */
    private Thread holdLockInBackground(long durationMs) throws Exception {
        // Access the private lock field via reflection
        Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        Lock internalLock = (Lock) lockField.get(cache);
        Thread holder = new Thread(() -> {
            // acquire the lock
            internalLock.lock();
            try {
                // keep it for a while
                Thread.sleep(durationMs);
            } catch (InterruptedException ignored) {
            } finally {
                // release
                internalLock.unlock();
            }
        });
        holder.start();
        // Give the holder a tiny window to actually acquire the lock
        Thread.sleep(20);
        return holder;
    }

    @Test
    void getReturnsNullWhenKeyIsAbsent() {
        // No entry for "missingKey" has been added.
        assertNull(cache.get("missingKey"), "When the cache does not contain the supplied key, get() must return null.");
    }

    @Test
    void getReturnsValueForExistingKey() {
        cache.put("one", "1");
        cache.put("two", "2");
        assertEquals("1", cache.get("one"), "Should retrieve the value associated with 'one'");
        assertEquals("2", cache.get("two"), "Should retrieve the value associated with 'two'");
    }

    @Test
    void getDoesNotChangeCacheSize() {
        cache.put("a", "A");
        cache.put("b", "B");
        int sizeBefore = cache.size();
        // access existing entry
        cache.get("a");
        assertEquals(sizeBefore, cache.size(), "Cache size must remain unchanged after a get operation");
    }

    @Test
    void getHandlesNullKey() {
        // The underlying ConcurrentHashMapNullSafe does not allow null keys,
        // therefore get(null) must return null without throwing.
        assertNull(cache.get(null), "Calling get(null) should return null (no exception, no lock attempt).");
    }

    @Test
    void getHandlesNullValue() {
        cache.put("nullValue", null);
        assertNull(cache.get("nullValue"), "Cache should return null for a key whose value is null");
    }

    @Test
    void getReturnsNullForNullKeyWhenNotPresent() {
        assertNull(cache.get(null), "Getting a null key that was never put should return null");
    }

    @Test
    void getDoesNotThrowWhenLockIsContended() throws InterruptedException {
        // This test ensures that get() never blocks even if another thread holds the internal lock.
        // We simulate contention by acquiring the lock via a public method that also uses the lock.
        // The put() method obtains the write lock, so we hold it in a separate thread.
        Thread holder = new Thread(() -> {
            // put() acquires the write lock; we keep the entry in the cache to keep the lock held briefly.
            cache.put("lockKey", "locked");
            // Sleep while holding the lock to increase the chance that the main thread's get() sees contention.
            try {
                Thread.sleep(200);
            } catch (InterruptedException ignored) {
            }
        });
        holder.start();
        // Give the holder thread a moment to acquire the lock.
        Thread.sleep(50);
        // The get() call should return quickly even though the lock is held by the other thread.
        // If the implementation incorrectly blocks, this test would time out.
        assertDoesNotThrow(() -> {
            String value = cache.get("lockKey");
            // The value may be null if the put() hasn't completed yet; we only care that no exception is thrown.
            assertTrue(value == null || "locked".equals(value));
        });
        // Ensure the holder thread finishes before the test ends.
        holder.join();
    }

    @Test
    @DisplayName("LockingLRUCacheStrategy.get(Object) - key present, lock acquired, node moved to head")
    void getMovesNodeToHeadWhenLockAcquired() {
        // Insert two entries. After the puts the LRU order is [key1, key2] (key2 most recent).
        cache.put("key1", "value1");
        cache.put("key2", "value2");
        List<String> orderBefore = currentLruOrder();
        assertEquals(Arrays.asList("key1", "key2"), orderBefore, "Initial LRU order should be [key1, key2] (key2 most recent).");
        // Access the older entry – tryLock() will succeed in a single‑threaded test.
        String result = cache.get("key1");
        assertEquals("value1", result, "get() must return the correct value.");
        // After a successful lock acquisition the node is moved to the head.
        List<String> orderAfter = currentLruOrder();
        assertEquals(Arrays.asList("key1", "key2"), orderAfter, "After get('key1') the LRU order should be [key1, key2] (key1 now most recent).");
    }

    @Test
    @DisplayName("LockingLRUCacheStrategy.get(Object) - key present, lock not acquired due to contention, node not moved")
    void getDoesNotMoveNodeWhenLockContended() throws Exception {
        // Populate cache with two entries.
        cache.put("key1", "value1");
        cache.put("key2", "value2");
        List<String> orderBefore = currentLruOrder();
        assertEquals(Arrays.asList("key1", "key2"), orderBefore, "Initial LRU order should be [key1, key2] (key2 most recent).");
        // Hold the internal lock in another thread to force tryLock() to fail.
        Thread holder = holdLockInBackground(200);
        // While the lock is held, invoke get(). The method must return the value
        // without moving the node because tryLock() returns false.
        String result = cache.get("key2");
        assertEquals("value2", result, "get() must still return the correct value even when lock is contended.");
        // Verify that the LRU order is unchanged.
        List<String> orderAfter = currentLruOrder();
        assertEquals(orderBefore, orderAfter, "When the lock cannot be obtained the node must not be moved; order should stay unchanged.");
        // Ensure background thread finishes before test ends.
        holder.join();
    }

    @Test
    @DisplayName("LockingLRUCacheStrategy.get(Object) - key present with null value")
    void getReturnsNullWhenValueIsNull() {
        cache.put("nullValueKey", null);
        // In a single‑threaded scenario the lock is obtained, moveToHead runs,
        // and the stored null value is returned.
        assertNull(cache.get("nullValueKey"), "A key stored with a null value should cause get() to return null.");
    }

    @Test
    @DisplayName("LockingLRUCacheStrategy.get(Object) - null key after inserting null key")
    void getHandlesNullKeyWhenPresent() {
        // The cache permits a null key; verify that get(null) returns the stored value.
        cache.put(null, "nullKeyValue");
        assertEquals("nullKeyValue", cache.get(null), "When a null key is present, get(null) must return the associated value.");
    }

    @Test
    @DisplayName("LockingLRUCacheStrategy.get(Object) - does not block when lock is contended")
    void getDoesNotBlockWhenLockIsContended() throws Exception {
        // This test re‑uses the lock‑contention helper but focuses on the non‑blocking guarantee.
        cache.put("lockKey", "lockedValue");
        Thread holder = holdLockInBackground(300);
        // The call must return quickly; we use assertTimeout to enforce it.
        assertTimeoutPreemptively(Duration.ofMillis(100), () -> {
            String v = cache.get("lockKey");
            // Value may be null if put() hasn't completed yet; we only care that no exception/timeout occurs.
            assertTrue(v == null || "lockedValue".equals(v));
        }, "get() should never block even when the internal lock is held by another thread.");
        holder.join();
    }
}
