package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ThreadedLRUCacheStrategy_shutdown_Test {

    /**
     * Holds the original scheduler so we can restore it after each test.
     */
    private static ScheduledExecutorService originalScheduler;

    /**
     * Mock that will replace the real scheduler for the duration of a test.
     */
    @Mock
    private ScheduledExecutorService mockScheduler;

    /**
     * Ensure the original scheduler is saved once before any test runs.
     */
    @BeforeAll
    static void captureOriginalScheduler() throws Exception {
        Field f = ThreadedLRUCacheStrategy.class.getDeclaredField("scheduler");
        f.setAccessible(true);
        originalScheduler = (ScheduledExecutorService) f.get(null);
    }

    /**
     * Replace the static scheduler with a mock before each test.
     */
    @BeforeEach
    void replaceScheduler() throws Exception {
        Field f = ThreadedLRUCacheStrategy.class.getDeclaredField("scheduler");
        f.setAccessible(true);
        // remove final modifier (required on some JVMs)
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.setInt(f, f.getModifiers() & ~java.lang.reflect.Modifier.FINAL);
        f.set(null, mockScheduler);
    }

    /**
     * Restore the original scheduler and clear the thread‑interrupt flag after each test.
     */
    @AfterEach
    void restoreSchedulerAndClearInterrupt() throws Exception {
        Field f = ThreadedLRUCacheStrategy.class.getDeclaredField("scheduler");
        f.setAccessible(true);
        f.set(null, originalScheduler);
        // clear interrupt flag so subsequent tests start clean
        Thread.interrupted();
    }

    /**
     * Verify that invoking {@code shutdown()} does not throw any exception.
     */
    @Test
    void shutdownCompletesWithoutException() {
        assertDoesNotThrow(() -> ThreadedLRUCacheStrategy.shutdown(), "ThreadedLRUCacheStrategy.shutdown() should complete without throwing");
    }

    /**
     * Verify that calling {@code shutdown()} multiple times is safe and does not throw.
     */
    @Test
    void shutdownIsIdempotent() {
        // First call – should succeed.
        assertDoesNotThrow(() -> ThreadedLRUCacheStrategy.shutdown(), "First call to shutdown() should not throw");
        // Second call – the executor may already be shut down, but the method must handle it gracefully.
        assertDoesNotThrow(() -> ThreadedLRUCacheStrategy.shutdown(), "Second call to shutdown() should also not throw");
    }

    /**
     * Verify that after shutting down the scheduler, creating a new cache instance does not
     * cause an immediate failure. The internal scheduled purge task may be rejected, but the
     * constructor itself should not throw.
     *
     * <p>This test ensures that shutdown does not corrupt the class's public API.</p>
     */
    @Test
    void creatingCacheAfterShutdownDoesNotThrow() {
        // Ensure the scheduler is shut down first.
        ThreadedLRUCacheStrategy.shutdown();
        // The constructor validates its arguments; we use valid values.
        assertDoesNotThrow(() -> new ThreadedLRUCacheStrategy<>(10, 50), "Creating a new ThreadedLRUCacheStrategy after shutdown should not throw");
    }

    /**
     * Normal termination – {@code awaitTermination} returns {@code true}.
     * Expect {@code shutdownNow()} never to be called.
     */
    @Test
    void normalTermination() throws Exception {
        // arrange
        doNothing().when(mockScheduler).shutdown();
        when(mockScheduler.awaitTermination(5, TimeUnit.SECONDS)).thenReturn(true);
        // act
        assertDoesNotThrow(() -> ThreadedLRUCacheStrategy.shutdown());
        // assert
        verify(mockScheduler, times(1)).shutdown();
        verify(mockScheduler, times(1)).awaitTermination(5, TimeUnit.SECONDS);
        verify(mockScheduler, never()).shutdownNow();
        assertFalse(Thread.currentThread().isInterrupted(), "Thread interrupt flag must remain false");
    }

    /**
     * Timeout termination – {@code awaitTermination} returns {@code false}.
     * Expect a single call to {@code shutdownNow()}.
     */
    @Test
    void timeoutTermination() throws Exception {
        doNothing().when(mockScheduler).shutdown();
        when(mockScheduler.awaitTermination(5, TimeUnit.SECONDS)).thenReturn(false);
        when(mockScheduler.shutdownNow()).thenReturn(Collections.emptyList());
        assertDoesNotThrow(() -> ThreadedLRUCacheStrategy.shutdown());
        verify(mockScheduler).shutdown();
        verify(mockScheduler).awaitTermination(5, TimeUnit.SECONDS);
        verify(mockScheduler, times(1)).shutdownNow();
        assertFalse(Thread.currentThread().isInterrupted(), "Thread interrupt flag must remain false");
    }

    /**
     * {@code awaitTermination} throws {@link InterruptedException}.
     * Expect {@code shutdownNow()} to be called and the thread's interrupt flag set.
     */
    @Test
    void interruptedDuringAwaitTermination() throws Exception {
        doNothing().when(mockScheduler).shutdown();
        when(mockScheduler.awaitTermination(5, TimeUnit.SECONDS)).thenThrow(new InterruptedException("test interruption"));
        when(mockScheduler.shutdownNow()).thenReturn(Collections.emptyList());
        assertDoesNotThrow(() -> ThreadedLRUCacheStrategy.shutdown());
        verify(mockScheduler).shutdown();
        verify(mockScheduler).awaitTermination(5, TimeUnit.SECONDS);
        verify(mockScheduler, times(1)).shutdownNow();
        assertTrue(Thread.currentThread().isInterrupted(), "Thread interrupt flag must be set after InterruptedException");
    }

    /**
     * Idempotent calls – two successive {@code shutdown()} invocations where both
     * {@code awaitTermination} calls succeed. No {@code shutdownNow()} should be called.
     */
    @Test
    void idempotentShutdownCalls() throws Exception {
        doNothing().when(mockScheduler).shutdown();
        when(mockScheduler.awaitTermination(5, TimeUnit.SECONDS)).thenReturn(true);
        // first call
        ThreadedLRUCacheStrategy.shutdown();
        // second call
        ThreadedLRUCacheStrategy.shutdown();
        verify(mockScheduler, times(2)).shutdown();
        verify(mockScheduler, times(2)).awaitTermination(5, TimeUnit.SECONDS);
        verify(mockScheduler, never()).shutdownNow();
        assertFalse(Thread.currentThread().isInterrupted(), "Thread interrupt flag must remain false after idempotent calls");
    }

    /**
     * Scheduler already terminated – {@code awaitTermination} returns {@code true}
     * immediately. No {@code shutdownNow()} should be called.
     */
    @Test
    void alreadyTerminatedExecutor() throws Exception {
        doNothing().when(mockScheduler).shutdown();
        when(mockScheduler.awaitTermination(5, TimeUnit.SECONDS)).thenReturn(true);
        ThreadedLRUCacheStrategy.shutdown();
        verify(mockScheduler).shutdown();
        verify(mockScheduler).awaitTermination(5, TimeUnit.SECONDS);
        verify(mockScheduler, never()).shutdownNow();
        assertFalse(Thread.currentThread().isInterrupted(), "Thread interrupt flag must remain false");
    }

    /**
     * {@code awaitTermination} throws an unchecked {@link RuntimeException}.
     * The exception must propagate; {@code shutdownNow()} is never invoked.
     */
    @Test
    void runtimeExceptionFromAwaitTermination() throws Exception {
        doNothing().when(mockScheduler).shutdown();
        when(mockScheduler.awaitTermination(5, TimeUnit.SECONDS)).thenThrow(new RuntimeException("boom"));
        RuntimeException ex = assertThrows(RuntimeException.class, ThreadedLRUCacheStrategy::shutdown);
        assertEquals("boom", ex.getMessage());
        verify(mockScheduler).shutdown();
        verify(mockScheduler).awaitTermination(5, TimeUnit.SECONDS);
        verify(mockScheduler, never()).shutdownNow();
        assertFalse(Thread.currentThread().isInterrupted(), "Thread interrupt flag must remain false after RuntimeException");
    }

    /**
     * {@code shutdownNow()} returns a non‑empty list of pending tasks.
     * The method should ignore the list and complete normally.
     */
    @Test
    void shutdownNowReturnsPendingTasks() throws Exception {
        doNothing().when(mockScheduler).shutdown();
        when(mockScheduler.awaitTermination(5, TimeUnit.SECONDS)).thenReturn(false);
        List<Runnable> pending = Collections.singletonList(() -> {
        });
        when(mockScheduler.shutdownNow()).thenReturn(pending);
        assertDoesNotThrow(() -> ThreadedLRUCacheStrategy.shutdown());
        verify(mockScheduler).shutdownNow();
        assertFalse(Thread.currentThread().isInterrupted(), "Thread interrupt flag must remain false");
    }

    /**
     * {@code shutdown()} itself throws a {@link RuntimeException}.
     * The exception must propagate and no further interactions occur.
     */
    @Test
    void runtimeExceptionFromShutdown() throws Exception {
        doThrow(new RuntimeException("shutdown failed")).when(mockScheduler).shutdown();
        RuntimeException ex = assertThrows(RuntimeException.class, ThreadedLRUCacheStrategy::shutdown);
        assertEquals("shutdown failed", ex.getMessage());
        verify(mockScheduler).shutdown();
        verify(mockScheduler, never()).awaitTermination(anyLong(), any());
        verify(mockScheduler, never()).shutdownNow();
        assertFalse(Thread.currentThread().isInterrupted(), "Thread interrupt flag must remain false");
    }

    /**
     * {@code shutdownNow()} throws a {@link RuntimeException} after a timeout.
     * The exception must propagate.
     */
    @Test
    void runtimeExceptionFromShutdownNowAfterTimeout() throws Exception {
        doNothing().when(mockScheduler).shutdown();
        when(mockScheduler.awaitTermination(5, TimeUnit.SECONDS)).thenReturn(false);
        doThrow(new RuntimeException("shutdownNow failed")).when(mockScheduler).shutdownNow();
        RuntimeException ex = assertThrows(RuntimeException.class, ThreadedLRUCacheStrategy::shutdown);
        assertEquals("shutdownNow failed", ex.getMessage());
        verify(mockScheduler).shutdown();
        verify(mockScheduler).awaitTermination(5, TimeUnit.SECONDS);
        verify(mockScheduler).shutdownNow();
        assertFalse(Thread.currentThread().isInterrupted(), "Thread interrupt flag must remain false");
    }

    /**
     * {@code shutdownNow()} throws a {@link RuntimeException} while handling an
     * {@link InterruptedException}. The RuntimeException overrides the re‑interrupt.
     */
    @Test
    void runtimeExceptionFromShutdownNowDuringInterruptedHandling() throws Exception {
        doNothing().when(mockScheduler).shutdown();
        when(mockScheduler.awaitTermination(5, TimeUnit.SECONDS)).thenThrow(new InterruptedException("interrupted"));
        doThrow(new RuntimeException("shutdownNow failed")).when(mockScheduler).shutdownNow();
        RuntimeException ex = assertThrows(RuntimeException.class, ThreadedLRUCacheStrategy::shutdown);
        assertEquals("shutdownNow failed", ex.getMessage());
        verify(mockScheduler).shutdown();
        verify(mockScheduler).awaitTermination(5, TimeUnit.SECONDS);
        verify(mockScheduler).shutdownNow();
        // the thread should NOT be marked as interrupted because the RuntimeException escaped first
        assertFalse(Thread.currentThread().isInterrupted(), "Thread interrupt flag must remain false when RuntimeException overrides");
    }

    /**
     * {@code shutdownNow()} throws a {@link SecurityException} after a timeout.
     * The exception must propagate.
     */
    @Test
    void securityExceptionFromShutdownNowAfterTimeout() throws Exception {
        doNothing().when(mockScheduler).shutdown();
        when(mockScheduler.awaitTermination(5, TimeUnit.SECONDS)).thenReturn(false);
        doThrow(new SecurityException("security breach")).when(mockScheduler).shutdownNow();
        SecurityException ex = assertThrows(SecurityException.class, ThreadedLRUCacheStrategy::shutdown);
        assertEquals("security breach", ex.getMessage());
        verify(mockScheduler).shutdownNow();
        assertFalse(Thread.currentThread().isInterrupted(), "Thread interrupt flag must remain false");
    }

    /**
     * {@code shutdown()} throws a {@link SecurityException}.
     * The exception must propagate and no further calls are made.
     */
    @Test
    void securityExceptionFromShutdown() throws Exception {
        doThrow(new SecurityException("cannot shutdown")).when(mockScheduler).shutdown();
        SecurityException ex = assertThrows(SecurityException.class, ThreadedLRUCacheStrategy::shutdown);
        assertEquals("cannot shutdown", ex.getMessage());
        verify(mockScheduler).shutdown();
        verify(mockScheduler, never()).awaitTermination(anyLong(), any());
        verify(mockScheduler, never()).shutdownNow();
        assertFalse(Thread.currentThread().isInterrupted(), "Thread interrupt flag must remain false");
    }
}
