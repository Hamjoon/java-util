package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.RejectedExecutionException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import java.lang.reflect.Field;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@ExtendWith(MockitoExtension.class)
@TestMethodOrder(OrderAnnotation.class)
class TTLCache_shutdown_Test {

    @BeforeAll
    static void setupBeforeAll() {
        // Ensure the scheduler is running before we start the tests.
        // Creating a cache instance forces the static scheduler to be initialized.
        new TTLCache<>(10_000, -1, 10_000);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Guarantee that the scheduler is shut down after all tests have run.
        TTLCache.shutdown();
    }

    /**
     * Helper that returns the private static {@code scheduler} via reflection.
     */
    private static ScheduledExecutorService getScheduler() throws Exception {
        Field schedulerField = TTLCache.class.getDeclaredField("scheduler");
        schedulerField.setAccessible(true);
        return (ScheduledExecutorService) schedulerField.get(null);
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
    @Test
    void testSchedulerRejectsNewTasksAfterShutdown() {
        // Shut down the shared scheduler.
        TTLCache.shutdown();
        // The constructor schedules a purge task; with a shut‑down scheduler this should be rejected.
        assertThrows(RejectedExecutionException.class, () -> new TTLCache<>(1_000, -1, 100), "Creating a new TTLCache after shutdown should throw RejectedExecutionException");
    }

    /**
     * Verify that the static scheduler is initially active (not shut down) before any call
     * to {@link TTLCache#shutdown()}.
     */
    @Test
    @Order(1)
    void testSchedulerInitiallyActive() throws Exception {
        ScheduledExecutorService scheduler = getScheduler();
        assertFalse(scheduler.isShutdown(), "Scheduler should be active before any shutdown call");
    }

    /**
     * Call {@code TTLCache.shutdown()} once and assert that the underlying scheduler reports
     * it is shut down.
     */
    @Test
    @Order(2)
    void testSchedulerShutdownAfterSingleCall() throws Exception {
        // Ensure we start from a non‑shutdown state.
        ScheduledExecutorService scheduler = getScheduler();
        if (scheduler.isShutdown()) {
            // Re‑initialize the scheduler via reflection for isolation.
            // This is safe in a test environment.
            Field field = TTLCache.class.getDeclaredField("scheduler");
            field.setAccessible(true);
            field.set(null, java.util.concurrent.Executors.newSingleThreadScheduledExecutor());
            scheduler = getScheduler();
        }
        assertDoesNotThrow(() -> TTLCache.shutdown(), "First shutdown call should not throw");
        assertTrue(scheduler.isShutdown(), "Scheduler should report shutdown after a single call to TTLCache.shutdown()");
    }

    /**
     * Invoke {@code TTLCache.shutdown()} multiple times to confirm the operation is idempotent
     * and does not change the shutdown state after the first call.
     */
    @Test
    @Order(3)
    void testSchedulerShutdownIdempotent() throws Exception {
        // Reset scheduler to a fresh instance to avoid interference from previous tests.
        Field field = TTLCache.class.getDeclaredField("scheduler");
        field.setAccessible(true);
        field.set(null, java.util.concurrent.Executors.newSingleThreadScheduledExecutor());
        ScheduledExecutorService scheduler = getScheduler();
        // First call – should shut down the scheduler.
        TTLCache.shutdown();
        assertTrue(scheduler.isShutdown(), "Scheduler should be shut down after first call");
        // Subsequent calls – must not throw and scheduler remains shut down.
        assertDoesNotThrow(() -> TTLCache.shutdown(), "Second shutdown call should not throw");
        assertDoesNotThrow(() -> TTLCache.shutdown(), "Third shutdown call should not throw");
        assertTrue(scheduler.isShutdown(), "Scheduler should remain shut down after multiple shutdown calls");
    }

    /**
     * After the scheduler has been shut down, attempts to schedule a task should fail with
     * {@link RejectedExecutionException}. This indirectly verifies that the underlying
     * {@code ScheduledExecutorService} has been terminated.
     */
    @Test
    @Order(4)
    void testSchedulerRejectsTaskAfterShutdown() throws Exception {
        // Ensure a fresh scheduler, then shut it down.
        Field field = TTLCache.class.getDeclaredField("scheduler");
        field.setAccessible(true);
        field.set(null, java.util.concurrent.Executors.newSingleThreadScheduledExecutor());
        ScheduledExecutorService scheduler = getScheduler();
        // Shut down the shared scheduler.
        TTLCache.shutdown();
        // Attempt to schedule a trivial task – should be rejected.
        assertThrows(RejectedExecutionException.class, () -> scheduler.schedule(() -> {
        }, 0, TimeUnit.MILLISECONDS), "Scheduling a task after shutdown should throw RejectedExecutionException");
    }
}
