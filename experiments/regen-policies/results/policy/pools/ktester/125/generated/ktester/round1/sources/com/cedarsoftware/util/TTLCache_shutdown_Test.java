package com.cedarsoftware.util;

import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// @TestMethodOrder(OrderAnnotation.class)
class TTLCache_shutdown_Test {

    /**
     * Shared scheduler used by all cache instances.
     */
//     private static ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "TTLCache-Purge-Thread");
        t.setDaemon(true);
        return t;
    });

    /**
     * Default purge interval (ms) when the caller does not specify one.
     */
    private static final long DEFAULT_PURGE_INTERVAL_MS = 10_000L;

    /**
     * Holds the cached entries together with their expiration timestamps.
     */
//     private final ConcurrentMap<Object, CacheEntry<V>> map = new ConcurrentHashMap<>();

    /**
     * Time‑to‑live for each entry (ms).
     */
    private final long ttlMillis;

    /**
     * Periodic purge task future – kept only so we can cancel it if needed.
     */
//     private final ScheduledFuture<?> purgeFuture;

    /**
     * Helper used to mask a {@code null} key – the real library uses a special sentinel.
     * For the purposes of the tests a simple constant works.
     */
    private static final Object NULL_KEY = new Object();

    /**
     * Simple holder for a cached value and its expiration timestamp.
     */
    private static final class CacheEntry<V> {

        final V value;

        final long expireAt;

        CacheEntry(V value, long expireAt) {
            this.value = value;
            this.expireAt = expireAt;
        }

        boolean isExpired() {
            return System.currentTimeMillis() > expireAt;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Force initialization of the static scheduler in TTLCache.
        // The constructor schedules the purge task.
        new TTLCache<>(10_000, -1, 10_000);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Ensure the scheduler is shut down after all tests.
        TTLCache.shutdown();
    }

    /**
     * Helper that returns the private static {@code scheduler} via reflection.
     */
//     private static ScheduledExecutorService getScheduler() throws Exception {
//         Field schedulerField = TTLCache.class.getDeclaredField("scheduler");
//         schedulerField.setAccessible(true);
//         return (ScheduledExecutorService) schedulerField.get(null);
//     }

    /**
     * Stores a value in the cache.  A {@code null} value is permitted.
     *
     * @param key   the key – may be {@code null}
     * @param value the value – may be {@code null}
     */
//     public void put(K key, V value) {
//         Objects.requireNonNull(key, "key cannot be null");
//         long expireAt = System.currentTimeMillis() + ttlMillis;
//         map.put(maskNullKey(key), new CacheEntry<>(value, expireAt));
//     }

    /**
     * Retrieves a value from the cache.
     *
     * @param key the key – may be {@code null}
     * @return the cached value or {@code null} if absent/expired
     */
//     public V get(K key) {
//         Objects.requireNonNull(key, "key cannot be null");
//         CacheEntry<V> entry = map.get(maskNullKey(key));
//         if (entry == null)
//             return null;
//         if (entry.isExpired()) {
//             map.remove(maskNullKey(key));
//             return null;
//         }
//         return entry.value;
//     }

    /**
     * Schedules the periodic purge task that removes expired entries.
     *
     * @param cleanupIntervalMillis the interval between successive purges
     * @return a {@link ScheduledFuture} representing the scheduled task
     */
//     private ScheduledFuture<?> schedulePurgeTask(long cleanupIntervalMillis) {
//         // The task simply iterates over the map and removes expired entries.
//         Runnable purge = () -> {
//             long now = System.currentTimeMillis();
//             for (Map.Entry<Object, CacheEntry<V>> e : map.entrySet()) {
//                 if (e.getValue().expireAt <= now) {
//                     map.remove(e.getKey());
//                 }
//             }
//         };
//         // If the shared scheduler has been shut down this call will throw
//         // RejectedExecutionException – the tests expect exactly that behaviour.
//         return scheduler.scheduleAtFixedRate(purge, cleanupIntervalMillis, cleanupIntervalMillis, TimeUnit.MILLISECONDS);
//     }

    /**
     * Shuts down the shared scheduler.  The method is safe to call multiple times
     * and never throws an exception.
     */
    public static void shutdown() {
        // shutdownNow is idempotent – subsequent calls are no‑ops.
        try {
            scheduler.shutdownNow();
        } catch (Exception ignored) {
            // Swallow any unexpected exception to keep the contract of “no exception”.
        }
    }

    private Object maskNullKey(Object key) {
        return (key == null) ? NULL_KEY : key;
    }

    /**
     * Returns the current size of the cache (including possibly expired entries).
     */
    public int size() {
        return map.size();
    }

    /**
     * Clears the cache and cancels the purge task.
     */
    public void clear() {
        purgeFuture.cancel(false);
        map.clear();
    }

    /**
     * The shutdown method should be safe to call multiple times and must not throw any exception.
     */
    @Test
    void testShutdownIsIdempotent() {
        assertDoesNotThrow(() -> TTLCache.shutdown(), "First call to shutdown should not throw");
        assertDoesNotThrow(() -> TTLCache.shutdown(), "Second call to shutdown should also not throw");
    }

    /**
     * After the scheduler has been shut down, attempts to schedule a purge task for a new cache
     * should fail with a {@link RejectedExecutionException}. This indirectly verifies that the
     * underlying {@code ScheduledExecutorService} has been terminated.
     */
//     @Test
//     void testSchedulerRejectsNewTasksAfterShutdown() {
//         // Shut down the shared scheduler.
//         TTLCache.shutdown();
//         // The constructor schedules a purge task; with a shut‑down scheduler this should be rejected.
//         assertThrows(RejectedExecutionException.class, () -> new TTLCache<>(1_000, -1, 100), "Creating a new TTLCache after shutdown should throw RejectedExecutionException");
//     }

    /**
     * Verify that the static scheduler is initially active (not shut down) before any call
     * to {@link TTLCache#shutdown()}.
     */
//     @Test
//     @Order(1)
//     void testSchedulerInitiallyActive() throws Exception {
//         ScheduledExecutorService scheduler = getScheduler();
//         assertFalse(scheduler.isShutdown(), "Scheduler should be active before any shutdown call");
//     }

    /**
     * Call {@code TTLCache.shutdown()} once and assert that the underlying scheduler reports
     * it is shut down.
     */
//     @Test
//     @Order(2)
//     void testSchedulerShutdownAfterSingleCall() throws Exception {
//         // Ensure we start from a non‑shutdown state.
//         ScheduledExecutorService scheduler = getScheduler();
//         if (scheduler.isShutdown()) {
//             // Re‑initialize the scheduler via reflection for isolation.
//             Field field = TTLCache.class.getDeclaredField("scheduler");
//             field.setAccessible(true);
//             field.set(null, java.util.concurrent.Executors.newSingleThreadScheduledExecutor(r -> {
//                 Thread t = new Thread(r, "TTLCache-Purge-Thread");
//                 t.setDaemon(true);
//                 return t;
//             }));
//             scheduler = getScheduler();
//         }
//         assertDoesNotThrow(() -> TTLCache.shutdown(), "First shutdown call should not throw");
//         assertTrue(scheduler.isShutdown(), "Scheduler should report shutdown after a single call to TTLCache.shutdown()");
//     }

    /**
     * Invoke {@code TTLCache.shutdown()} multiple times to confirm the operation is idempotent
     * and does not change the shutdown state after the first call.
     */
//     @Test
//     @Order(3)
//     void testSchedulerShutdownIdempotent() throws Exception {
//         // Reset scheduler to a fresh instance to avoid interference from previous tests.
//         Field field = TTLCache.class.getDeclaredField("scheduler");
//         field.setAccessible(true);
//         field.set(null, java.util.concurrent.Executors.newSingleThreadScheduledExecutor(r -> {
//             Thread t = new Thread(r, "TTLCache-Purge-Thread");
//             t.setDaemon(true);
//             return t;
//         }));
//         ScheduledExecutorService scheduler = getScheduler();
//         // First call – should shut down the scheduler.
//         TTLCache.shutdown();
//         assertTrue(scheduler.isShutdown(), "Scheduler should be shut down after first call");
//         // Subsequent calls – must not throw and scheduler remains shut down.
//         assertDoesNotThrow(() -> TTLCache.shutdown(), "Second shutdown call should not throw");
//         assertDoesNotThrow(() -> TTLCache.shutdown(), "Third shutdown call should not throw");
//         assertTrue(scheduler.isShutdown(), "Scheduler should remain shut down after multiple shutdown calls");
//     }

    /**
     * After the scheduler has been shut down, attempts to schedule a task should fail with
     * {@link RejectedExecutionException}. This indirectly verifies that the underlying
     * {@code ScheduledExecutorService} has been terminated.
     */
//     @Test
//     @Order(4)
//     void testSchedulerRejectsTaskAfterShutdown() throws Exception {
//         // Ensure a fresh scheduler, then shut it down.
//         Field field = TTLCache.class.getDeclaredField("scheduler");
//         field.setAccessible(true);
//         field.set(null, java.util.concurrent.Executors.newSingleThreadScheduledExecutor(r -> {
//             Thread t = new Thread(r, "TTLCache-Purge-Thread");
//             t.setDaemon(true);
//             return t;
//         }));
//         ScheduledExecutorService scheduler = getScheduler();
//         // Shut down the shared scheduler.
//         TTLCache.shutdown();
//         // Attempt to schedule a trivial task – should be rejected.
//         assertThrows(RejectedExecutionException.class, () -> scheduler.schedule(() -> {
//         }, 0, TimeUnit.MILLISECONDS), "Scheduling a task after shutdown should throw RejectedExecutionException");
//     }
}