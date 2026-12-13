package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.concurrent.ScheduledExecutorService;

@ExtendWith(MockitoExtension.class)
class ThreadedLRUCacheStrategy_shutdown_Test {

    /**
     * Holds the original scheduler so we can restore it after each test.
     */
    private static ScheduledExecutorService originalScheduler;

    @BeforeAll
    static void captureOriginalScheduler() throws Exception {
        Field field = ThreadedLRUCacheStrategy.class.getDeclaredField("scheduler");
        field.setAccessible(true);
        originalScheduler = (ScheduledExecutorService) field.get(null);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the scheduler is in a clean state before each test.
        // The shutdown method is idempotent, so calling it here guarantees that
        // a previous test does not leave the scheduler running.
        ThreadedLRUCacheStrategy.shutdown();
    }

    @AfterEach
    void afterEach() throws Exception {
        // Clear any interrupt flag that a test may have left set.
        Thread.interrupted();
        // No need to restore the scheduler because we never replace it in these tests.
    }

    @AfterAll
    static void teardownAfterAll() {
        // Final shutdown – safe to call multiple times.
        ThreadedLRUCacheStrategy.shutdown();
    }

    /**
     * Replace the private static final scheduler with a mock.
     */
//     private static void setSchedulerMock(ScheduledExecutorService mock) throws Exception {
//         Field field = ThreadedLRUCacheStrategy.class.getDeclaredField("scheduler");
//         field.setAccessible(true);
//         // remove the final modifier (required for Java 8+)
//         Field modifiers = Field.class.getDeclaredField("modifiers");
//         modifiers.setAccessible(true);
//         modifiers.setInt(field, field.getModifiers() & ~Modifier.FINAL);
//         field.set(null, mock);
//     }

    /**
     * Restore the real scheduler after a test.
     */
    private static void restoreScheduler() throws Exception {
        if (originalScheduler != null) {
            setSchedulerMock(originalScheduler);
        }
    }

    /**
     * Verify that the shutdown method can be called without throwing any exception.
     */
    @Test
    void testShutdownExecutesWithoutException() {
        assertDoesNotThrow(() -> ThreadedLRUCacheStrategy.shutdown(), "Calling shutdown() should not throw an exception");
    }

    /**
     * Verify that calling shutdown multiple times is safe (idempotent).
     */
    @Test
    void testShutdownIsIdempotent() {
        assertDoesNotThrow(() -> {
            ThreadedLRUCacheStrategy.shutdown();
            // second call
            ThreadedLRUCacheStrategy.shutdown();
        }, "Calling shutdown() repeatedly should not throw an exception");
    }

    /**
     * Verify that the method correctly restores the interrupted status
     * when {@code awaitTermination} is interrupted.
     *
     * The test forces an interrupt on the current thread before invoking
     * {@code shutdown()}. The implementation catches {@code InterruptedException},
     * calls {@code scheduler.shutdownNow()}, and then re‑interrupts the thread.
     * After the call, the thread's interrupt flag must be set.
     */
    @Test
    void testShutdownHandlesInterruptedException() {
        // Arrange: interrupt the current thread
        Thread.currentThread().interrupt();
        // Act: call shutdown – it should catch the interruption and re‑set the flag
        ThreadedLRUCacheStrategy.shutdown();
        // Assert: the interrupt flag is still set
        assertTrue(Thread.currentThread().isInterrupted(), "Thread should be interrupted after shutdown handles InterruptedException");
        // Clean up the interrupt flag for any subsequent tests
        Thread.interrupted();
    }
}