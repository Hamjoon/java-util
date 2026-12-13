package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.concurrent.ScheduledExecutorService;
import static org.mockito.ArgumentMatchers.*;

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
        // Ensure any interrupt flag set by a test does not leak.
        // clear flag
        Thread.interrupted();
        restoreScheduler();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Final shutdown – safe to call multiple times.
        ThreadedLRUCacheStrategy.shutdown();
    }

    /**
     * Replace the private static final scheduler with a mock.
     */
    private static void setSchedulerMock(ScheduledExecutorService mock) throws Exception {
        Field field = ThreadedLRUCacheStrategy.class.getDeclaredField("scheduler");
        field.setAccessible(true);
        // remove the final modifier (required for Java 8+)
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.setInt(field, field.getModifiers() & ~Modifier.FINAL);
        field.set(null, mock);
    }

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
        // clears the flag
        Thread.interrupted();
    }

    /**
     * Verify that a normal shutdown (awaitTermination returns true) only calls
     * {@code shutdown()} and never {@code shutdownNow()}.
     */
//     @Test
//     void testNormalShutdownPath() throws Exception {
//         ScheduledExecutorService mockScheduler = mock(ScheduledExecutorService.class);
//         when(mockScheduler.awaitTermination(5, TimeUnit.SECONDS)).thenReturn(true);
//         setSchedulerMock(mockScheduler);
//         assertDoesNotThrow(() -> ThreadedLRUCacheStrategy.shutdown(), "Normal shutdown should not throw");
//         verify(mockScheduler).shutdown();
//         verify(mockScheduler).awaitTermination(5, TimeUnit.SECONDS);
//         verify(mockScheduler, never()).shutdownNow();
//     }

    /**
     * Verify that when the executor does not terminate within the timeout,
     * {@code shutdownNow()} is invoked exactly once.
     */
//     @Test
//     void testTimeoutPath() throws Exception {
//         ScheduledExecutorService mockScheduler = mock(ScheduledExecutorService.class);
//         when(mockScheduler.awaitTermination(5, TimeUnit.SECONDS)).thenReturn(false);
//         setSchedulerMock(mockScheduler);
//         ThreadedLRUCacheStrategy.shutdown();
//         verify(mockScheduler).shutdown();
//         verify(mockScheduler).awaitTermination(5, TimeUnit.SECONDS);
//         verify(mockScheduler, times(1)).shutdownNow();
//     }

    /**
     * Verify that an {@link InterruptedException} from {@code awaitTermination}
     * triggers {@code shutdownNow()} and re‑sets the thread's interrupt flag.
     */
//     @Test
//     void testInterruptedPath() throws Exception {
//         ScheduledExecutorService mockScheduler = mock(ScheduledExecutorService.class);
//         when(mockScheduler.awaitTermination(5, TimeUnit.SECONDS)).thenThrow(new InterruptedException());
//         setSchedulerMock(mockScheduler);
//         // Ensure the thread is not already interrupted
//         Thread.interrupted();
//         ThreadedLRUCacheStrategy.shutdown();
//         assertTrue(Thread.currentThread().isInterrupted(), "Thread interrupt flag must be set after handling InterruptedException");
//         verify(mockScheduler).shutdown();
//         verify(mockScheduler).awaitTermination(5, TimeUnit.SECONDS);
//         verify(mockScheduler, times(1)).shutdownNow();
//     }

    /**
     * Verify that calling {@code shutdown()} multiple times is safe (idempotent).
     */
//     @Test
//     void testIdempotentCalls() throws Exception {
//         ScheduledExecutorService mockScheduler = mock(ScheduledExecutorService.class);
//         when(mockScheduler.awaitTermination(5, TimeUnit.SECONDS)).thenReturn(true);
//         setSchedulerMock(mockScheduler);
//         // first call
//         ThreadedLRUCacheStrategy.shutdown();
//         // second call
//         ThreadedLRUCacheStrategy.shutdown();
//         // Both calls should invoke shutdown() and awaitTermination()
//         verify(mockScheduler, times(2)).shutdown();
//         verify(mockScheduler, times(2)).awaitTermination(5, TimeUnit.SECONDS);
//         verify(mockScheduler, never()).shutdownNow();
//     }

    /**
     * Verify that a {@link RuntimeException} thrown by {@code awaitTermination}
     * propagates out of {@code shutdown()}.
     */
//     @Test
//     void testRuntimeExceptionFromAwaitTermination() throws Exception {
//         ScheduledExecutorService mockScheduler = mock(ScheduledExecutorService.class);
//         RuntimeException ex = new RuntimeException("boom");
//         when(mockScheduler.awaitTermination(5, TimeUnit.SECONDS)).thenThrow(ex);
//         setSchedulerMock(mockScheduler);
//         RuntimeException thrown = assertThrows(RuntimeException.class, ThreadedLRUCacheStrategy::shutdown, "RuntimeException from awaitTermination should propagate");
//         assertSame(ex, thrown);
//         verify(mockScheduler).shutdown();
//         verify(mockScheduler).awaitTermination(5, TimeUnit.SECONDS);
//         verify(mockScheduler, never()).shutdownNow();
//     }

    /**
     * Verify that a {@link RuntimeException} thrown by {@code shutdownNow()}
     * after a timeout propagates.
     */
//     @Test
//     void testRuntimeExceptionFromShutdownNowTimeoutPath() throws Exception {
//         ScheduledExecutorService mockScheduler = mock(ScheduledExecutorService.class);
//         when(mockScheduler.awaitTermination(5, TimeUnit.SECONDS)).thenReturn(false);
//         RuntimeException ex = new RuntimeException("shutdownNow failure");
//         when(mockScheduler.shutdownNow()).thenThrow(ex);
//         setSchedulerMock(mockScheduler);
//         RuntimeException thrown = assertThrows(RuntimeException.class, ThreadedLRUCacheStrategy::shutdown, "RuntimeException from shutdownNow (timeout path) should propagate");
//         assertSame(ex, thrown);
//         verify(mockScheduler).shutdown();
//         verify(mockScheduler).awaitTermination(5, TimeUnit.SECONDS);
//         verify(mockScheduler, times(1)).shutdownNow();
//     }

    /**
     * Verify that a {@link RuntimeException} thrown by {@code shutdownNow()}
     * after an {@code InterruptedException} propagates, and the interrupt flag
     * remains set.
     */
//     @Test
//     void testRuntimeExceptionFromShutdownNowInterruptedPath() throws Exception {
//         ScheduledExecutorService mockScheduler = mock(ScheduledExecutorService.class);
//         RuntimeException ex = new RuntimeException("shutdownNow after interrupt");
//         when(mockScheduler.awaitTermination(5, TimeUnit.SECONDS)).thenThrow(new InterruptedException());
//         when(mockScheduler.shutdownNow()).thenThrow(ex);
//         setSchedulerMock(mockScheduler);
//         // Ensure clean interrupt state before call
//         Thread.interrupted();
//         RuntimeException thrown = assertThrows(RuntimeException.class, ThreadedLRUCacheStrategy::shutdown, "RuntimeException from shutdownNow (interrupted path) should propagate");
//         assertSame(ex, thrown);
//         assertTrue(Thread.currentThread().isInterrupted(), "Interrupt flag must stay set after exception handling");
//         verify(mockScheduler).shutdown();
//         verify(mockScheduler).awaitTermination(5, TimeUnit.SECONDS);
//         verify(mockScheduler, times(1)).shutdownNow();
//     }

    /**
     * Verify that a {@link RuntimeException} thrown by {@code shutdown()} itself
     * propagates.
     */
//     @Test
//     void testRuntimeExceptionFromShutdown() throws Exception {
//         ScheduledExecutorService mockScheduler = mock(ScheduledExecutorService.class);
//         RuntimeException ex = new RuntimeException("shutdown failure");
//         doThrow(ex).when(mockScheduler).shutdown();
//         setSchedulerMock(mockScheduler);
//         RuntimeException thrown = assertThrows(RuntimeException.class, ThreadedLRUCacheStrategy::shutdown, "RuntimeException from shutdown() should propagate");
//         assertSame(ex, thrown);
//         verify(mockScheduler).shutdown();
//         verify(mockScheduler, never()).awaitTermination(anyLong(), any());
//         verify(mockScheduler, never()).shutdownNow();
//     }

    /**
     * Verify that a {@link SecurityException} thrown by {@code shutdownNow()}
     * during the timeout path propagates.
     */
//     @Test
//     void testSecurityExceptionFromShutdownNow() throws Exception {
//         ScheduledExecutorService mockScheduler = mock(ScheduledExecutorService.class);
//         when(mockScheduler.awaitTermination(5, TimeUnit.SECONDS)).thenReturn(false);
//         SecurityException ex = new SecurityException("no permission");
//         when(mockScheduler.shutdownNow()).thenThrow(ex);
//         setSchedulerMock(mockScheduler);
//         SecurityException thrown = assertThrows(SecurityException.class, ThreadedLRUCacheStrategy::shutdown, "SecurityException from shutdownNow should propagate");
//         assertSame(ex, thrown);
//         verify(mockScheduler).shutdown();
//         verify(mockScheduler).awaitTermination(5, TimeUnit.SECONDS);
//         verify(mockScheduler, times(1)).shutdownNow();
//     }

    /**
     * Verify that a {@link SecurityException} thrown by {@code shutdown()}
     * propagates.
     */
//     @Test
//     void testSecurityExceptionFromShutdown() throws Exception {
//         ScheduledExecutorService mockScheduler = mock(ScheduledExecutorService.class);
//         SecurityException ex = new SecurityException("shutdown not allowed");
//         doThrow(ex).when(mockScheduler).shutdown();
//         setSchedulerMock(mockScheduler);
//         SecurityException thrown = assertThrows(SecurityException.class, ThreadedLRUCacheStrategy::shutdown, "SecurityException from shutdown() should propagate");
//         assertSame(ex, thrown);
//         verify(mockScheduler).shutdown();
//         verify(mockScheduler, never()).awaitTermination(anyLong(), any());
//         verify(mockScheduler, never()).shutdownNow();
//     }

    /**
     * Verify that an {@link IllegalArgumentException} from {@code awaitTermination}
     * propagates.
     */
//     @Test
//     void testIllegalArgumentExceptionFromAwaitTermination() throws Exception {
//         ScheduledExecutorService mockScheduler = mock(ScheduledExecutorService.class);
//         IllegalArgumentException ex = new IllegalArgumentException("bad timeout");
//         when(mockScheduler.awaitTermination(5, TimeUnit.SECONDS)).thenThrow(ex);
//         setSchedulerMock(mockScheduler);
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, ThreadedLRUCacheStrategy::shutdown, "IllegalArgumentException from awaitTermination should propagate");
//         assertSame(ex, thrown);
//         verify(mockScheduler).shutdown();
//         verify(mockScheduler).awaitTermination(5, TimeUnit.SECONDS);
//         verify(mockScheduler, never()).shutdownNow();
//     }

    /**
     * Verify that if the thread is already interrupted before the call,
     * the interrupt flag remains set after {@code shutdown()} handles the
     * {@code InterruptedException}.
     */
//     @Test
//     void testInterruptFlagAlreadySet() throws Exception {
//         ScheduledExecutorService mockScheduler = mock(ScheduledExecutorService.class);
//         when(mockScheduler.awaitTermination(5, TimeUnit.SECONDS)).thenThrow(new InterruptedException());
//         setSchedulerMock(mockScheduler);
//         // Pre‑interrupt the thread
//         Thread.currentThread().interrupt();
//         ThreadedLRUCacheStrategy.shutdown();
//         assertTrue(Thread.currentThread().isInterrupted(), "Interrupt flag should stay set when it was already set before shutdown");
//         verify(mockScheduler).shutdown();
//         verify(mockScheduler).awaitTermination(5, TimeUnit.SECONDS);
//         verify(mockScheduler, times(1)).shutdownNow();
//     }
}