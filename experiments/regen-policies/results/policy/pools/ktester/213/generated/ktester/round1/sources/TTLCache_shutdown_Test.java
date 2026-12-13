package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

@TestMethodOrder(OrderAnnotation.class)
class TTLCache_shutdown_Test {

    /**
     * Each test gets a fresh cache instance so that the internal scheduler is known
     * to be running before we invoke {@code TTLCache.shutdown()}.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Create a cache to guarantee that the scheduler has been started.
        // The instance is not used directly; its purpose is only to trigger the
        // scheduling of the purge task.
        new TTLCache<>(1000L, -1, 100L);
    }

    /**
     * After all tests have run, make sure the scheduler is shut down so that the JVM can
     * exit cleanly. This is a safety net in case a test did not invoke shutdown.
     */
    @AfterAll
    static void teardownAfterAll() {
        TTLCache.shutdown();
    }

    /**
     * Retrieves the private static {@code scheduler} field from {@link TTLCache}
     * using reflection.
     */
    private ScheduledExecutorService getScheduler() throws Exception {
        Field f = TTLCache.class.getDeclaredField("scheduler");
        f.setAccessible(true);
        return (ScheduledExecutorService) f.get(null);
    }

    /**
     * Re‑creates the static scheduler after a test has called {@code shutdown()}.
     * This is necessary because the scheduler cannot be restarted once shut down.
     */
    private void resetScheduler() throws Exception {
        Field schedulerField = TTLCache.class.getDeclaredField("scheduler");
        schedulerField.setAccessible(true);
        // Remove the final modifier (required for Java 8‑15; newer JDKs may ignore it)
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(schedulerField, schedulerField.getModifiers() & ~Modifier.FINAL);
        ScheduledExecutorService fresh = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "TTLCache-Purge-Thread-Test");
            t.setDaemon(true);
            return t;
        });
        schedulerField.set(null, fresh);
    }

    /**
     * Verify that calling {@code TTLCache.shutdown()} more than once does not throw
     * any exception (the operation should be idempotent).
     */
    @Test
    void testShutdownIsIdempotent() {
        assertDoesNotThrow(() -> TTLCache.shutdown(), "First shutdown should not throw");
        assertDoesNotThrow(() -> TTLCache.shutdown(), "Second shutdown should also not throw");
    }

    /**
     * After the scheduler has been shut down, attempts to create a new {@code TTLCache}
     * instance must fail because the constructor tries to schedule a purge task on the
     * now‑terminated executor. The expected failure is {@link RejectedExecutionException}.
     */
    @Test
    void testShutdownPreventsNewCacheCreation() {
        // Ensure the scheduler is active (handled by @BeforeEach).
        // Shut down the shared scheduler.
        TTLCache.shutdown();
        // Creating a new cache after shutdown should be rejected.
        assertThrows(RejectedExecutionException.class, () -> new TTLCache<>(1000L, -1, 100L), "Creating a TTLCache after shutdown should throw RejectedExecutionException");
    }

    /**
     * Verify that after a single call to {@code shutdown()} the internal scheduler
     * reports {@code isShutdown()==true}.
     */
    @Test
    @Order(3)
    void basicFunctionality_verifySchedulerShutdown() throws Exception {
        TTLCache.shutdown();
        ScheduledExecutorService scheduler = getScheduler();
        assertTrue(scheduler.isShutdown(), "Scheduler should be shut down after shutdown()");
        // Restore for other tests
        resetScheduler();
    }

    /**
     * Invoke {@code shutdown()} twice and ensure idempotence (already covered,
     * but we also check the scheduler state).
     */
    @Test
    @Order(4)
    void basicFunctionality_idempotenceCheck() throws Exception {
        TTLCache.shutdown();
        // second call
        TTLCache.shutdown();
        ScheduledExecutorService scheduler = getScheduler();
        assertTrue(scheduler.isShutdown(), "Scheduler must remain shut down after second call");
        resetScheduler();
    }

    /**
     * Concurrency safety: call {@code shutdown()} from several threads
     * simultaneously and verify that the scheduler ends up shut down without
     * throwing unexpected exceptions.
     */
    @Test
    @Order(5)
    void concurrencySafety_multipleThreadsShutdown() throws Exception {
        int threadCount = 5;
        ExecutorService exec = Executors.newFixedThreadPool(threadCount);
        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            futures.add(exec.submit(() -> {
                // Each thread attempts to shut down the scheduler.
                TTLCache.shutdown();
                return null;
            }));
        }
        // Wait for all threads and ensure none threw.
        for (Future<?> f : futures) {
            assertDoesNotThrow(() -> f.get(), "Shutdown from multiple threads must not throw");
        }
        exec.shutdownNow();
        ScheduledExecutorService scheduler = getScheduler();
        assertTrue(scheduler.isShutdown(), "Scheduler should be shut down after concurrent calls");
        resetScheduler();
    }

    /**
     * Rapid repeated calls: invoke {@code shutdown()} ten times from a single
     * thread and verify no exception and final shutdown state.
     */
    @Test
    @Order(6)
    void repeatedRapidCalls_tenInvocations() throws Exception {
        for (int i = 0; i < 10; i++) {
            assertDoesNotThrow(() -> TTLCache.shutdown(), "Shutdown call #" + (i + 1) + " must not throw");
        }
        ScheduledExecutorService scheduler = getScheduler();
        assertTrue(scheduler.isShutdown(), "Scheduler must be shut down after rapid calls");
        resetScheduler();
    }

    /**
     * After shutdown, attempts to submit a new task must be rejected.
     */
    @Test
    @Order(7)
    void submitTaskAfterShutdown_throwsRejectedExecutionException() throws Exception {
        TTLCache.shutdown();
        ScheduledExecutorService scheduler = getScheduler();
        assertThrows(RejectedExecutionException.class, () -> scheduler.submit(() -> {
        }), "Submitting a task after shutdown should be rejected");
        assertTrue(scheduler.isShutdown(), "Scheduler must remain shut down");
        resetScheduler();
    }

    /**
     * Schedule a long‑running dummy purge task, then shut down while it is
     * executing.  Verify that shutdown does not throw and the scheduler reports
     * {@code isShutdown()==true}.
     */
    @Test
    @Order(8)
    void shutdownDuringActivePurgeTask() throws Exception {
        ScheduledExecutorService scheduler = getScheduler();
        // Submit a dummy task that sleeps for 5 seconds.
        Future<?> longTask = scheduler.submit(() -> {
            try {
                Thread.sleep(5000);
            } catch (InterruptedException ignored) {
                // ignore
            }
        });
        // Give the task a moment to start.
        Thread.sleep(200);
        // Now shutdown while the task is still running.
        assertDoesNotThrow(() -> TTLCache.shutdown(), "Shutdown during active task must not throw");
        // The task should still complete (or be cancelled) without propagating an exception.
        assertDoesNotThrow(() -> longTask.get(3, TimeUnit.SECONDS), "Long‑running task should finish or be cancelled after shutdown");
        assertTrue(scheduler.isShutdown(), "Scheduler must be shut down after shutdown call");
        resetScheduler();
    }

    /**
     * Call {@code shutdown()}, await termination, then call {@code shutdown()}
     * again.  The second call must be a no‑op and the scheduler stays shut down.
     */
    @Test
    @Order(9)
    void afterAwaitTermination_secondShutdownNoOp() throws Exception {
        TTLCache.shutdown();
        ScheduledExecutorService scheduler = getScheduler();
        // Await termination (timeout short because the scheduler is already shutting down)
        boolean terminated = scheduler.awaitTermination(2, TimeUnit.SECONDS);
        assertTrue(terminated || scheduler.isShutdown(), "Scheduler should be terminated or at least report shutdown");
        // Second shutdown must not throw and scheduler stays shut down.
        assertDoesNotThrow(() -> TTLCache.shutdown(), "Second shutdown after awaitTermination must not throw");
        assertTrue(scheduler.isShutdown(), "Scheduler must still be shut down");
        resetScheduler();
    }
}
