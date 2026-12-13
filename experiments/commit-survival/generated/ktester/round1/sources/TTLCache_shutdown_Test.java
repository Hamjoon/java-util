package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class TTLCache_shutdown_Test {

    /**
     * After all tests have run we make sure the scheduler is shut down so that the JVM can exit
     * cleanly when the test suite is executed in isolation.
     */
    @AfterAll
    static void teardownAfterAll() {
        TTLCache.shutdown();
    }

    /**
     * Returns the private static {@code scheduler} field from {@link TTLCache}
     * using reflection.
     */
    private static ScheduledExecutorService getScheduler() throws Exception {
        Field field = TTLCache.class.getDeclaredField("scheduler");
        field.setAccessible(true);
        return (ScheduledExecutorService) field.get(null);
    }

    /**
     * Replaces the private static final {@code scheduler} with a brand‑new
     * {@link ScheduledExecutorService}.  This is required because the original
     * scheduler may have been shut down by a previous test.
     */
    private static void resetScheduler() throws Exception {
        Field field = TTLCache.class.getDeclaredField("scheduler");
        field.setAccessible(true);
        // Remove the {@code final} modifier (required for Java 8‑15; works on newer JDKs as well)
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.setInt(field, field.getModifiers() & ~Modifier.FINAL);
        // Install a fresh single‑thread executor
        ScheduledExecutorService fresh = Executors.newSingleThreadScheduledExecutor();
        field.set(null, fresh);
    }

    /**
     * Verifies that after invoking {@link TTLCache#shutdown()} the static scheduler can no longer
     * accept new tasks. The {@code TTLCache} constructor schedules a purge task on that scheduler,
     * so constructing a new cache after shutdown must throw {@link RejectedExecutionException}.
     */
    @Test
    void shutdownPreventsFurtherCacheScheduling() {
        // Ensure the scheduler is active before we shut it down.
        TTLCache<Integer, String> activeCache = new TTLCache<>(1000, -1, 100);
        assertNotNull(activeCache, "Cache should be created while scheduler is alive");
        // Shut down the shared scheduler.
        TTLCache.shutdown();
        // Attempt to create a new cache – this should try to schedule a purge task and therefore
        // fail with RejectedExecutionException because the executor has been shut down.
        assertThrows(RejectedExecutionException.class, () -> new TTLCache<Integer, String>(1000, -1, 100), "Creating a TTLCache after shutdown must fail due to a rejected task");
    }

    /**
     * Normal shutdown – a single call to {@link TTLCache#shutdown()} must
     * shut down the internal scheduler.
     */
    @Test
    void normalShutdown() throws Exception {
        // Arrange: fresh scheduler that is not yet shut down
        resetScheduler();
        ScheduledExecutorService scheduler = getScheduler();
        assertFalse(scheduler.isShutdown(), "Scheduler should be active before shutdown");
        // Act
        TTLCache.shutdown();
        // Assert
        assertTrue(scheduler.isShutdown(), "Scheduler must be shut down after TTLCache.shutdown()");
    }

    /**
     * Idempotent shutdown – calling {@code shutdown()} multiple times must not
     * throw and must leave the scheduler shut down.
     */
    @Test
    void idempotentShutdown() throws Exception {
        // Arrange
        resetScheduler();
        ScheduledExecutorService scheduler = getScheduler();
        assertFalse(scheduler.isShutdown(), "Scheduler should be active before first shutdown");
        // Act & Assert: first call
        assertDoesNotThrow(() -> TTLCache.shutdown(), "First shutdown should not throw");
        assertTrue(scheduler.isShutdown(), "Scheduler must be shut down after first call");
        // Act & Assert: second call (idempotent)
        assertDoesNotThrow(() -> TTLCache.shutdown(), "Second shutdown should be idempotent and not throw");
        assertTrue(scheduler.isShutdown(), "Scheduler must remain shut down after second call");
    }

    /**
     * Concurrent shutdown calls – multiple threads invoking {@code shutdown()}
     * concurrently must not cause race‑condition exceptions and the scheduler must
     * end up shut down.
     */
    @Test
    void concurrentShutdownCalls() throws Exception {
        // Arrange
        resetScheduler();
        ScheduledExecutorService scheduler = getScheduler();
        assertFalse(scheduler.isShutdown(), "Scheduler should be active before concurrent calls");
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        ConcurrentLinkedQueue<Throwable> errors = new ConcurrentLinkedQueue<>();
        // Create tasks that wait for the start signal then call shutdown()
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    // synchronize start
                    startLatch.await();
                    // may be called many times
                    TTLCache.shutdown();
                } catch (Throwable t) {
                    errors.add(t);
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // Act
        // let all threads proceed
        startLatch.countDown();
        assertTrue(doneLatch.await(2, TimeUnit.SECONDS), "All shutdown threads should finish quickly");
        // Cleanup executor used for the test
        executor.shutdownNow();
        // Assert
        assertTrue(errors.isEmpty(), () -> "No thread should throw, but got: " + errors);
        assertTrue(scheduler.isShutdown(), "Scheduler must be shut down after concurrent calls");
    }

    /**
     * Shutdown after termination – schedule a trivial task, shut down the executor,
     * await its termination and then call {@code shutdown()} again.  The scheduler must
     * stay terminated and no exception should be thrown.
     */
    @Test
    void shutdownAfterTermination() throws Exception {
        // Arrange
        resetScheduler();
        ScheduledExecutorService scheduler = getScheduler();
        // Schedule a harmless task so the executor has something to run
        ScheduledFuture<?> future = scheduler.schedule(() -> {
        }, 10, TimeUnit.MILLISECONDS);
        assertFalse(future.isDone(), "Task should not be done immediately");
        // Act: first shutdown
        TTLCache.shutdown();
        // Wait for the executor to finish all tasks
        assertTrue(scheduler.awaitTermination(2, TimeUnit.SECONDS), "Scheduler should terminate within the timeout");
        // Assert termination state
        assertTrue(scheduler.isShutdown(), "Scheduler must be shut down after first call");
        assertTrue(scheduler.isTerminated(), "Scheduler must be terminated after awaiting termination");
        // Act & Assert: second shutdown must be safe
        assertDoesNotThrow(() -> TTLCache.shutdown(), "Calling shutdown again after termination must not throw");
        assertTrue(scheduler.isShutdown() && scheduler.isTerminated(), "Scheduler must remain shut down and terminated after second call");
    }
}
