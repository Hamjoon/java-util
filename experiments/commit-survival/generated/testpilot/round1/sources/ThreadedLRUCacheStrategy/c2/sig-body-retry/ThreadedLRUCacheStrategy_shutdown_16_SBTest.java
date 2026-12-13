package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Tests for {@link ThreadedLRUCacheStrategy#shutdown()}.
 *
 * The original test attempted to replace the {@code scheduler} static final field via reflection,
 * which fails on recent JVMs because the {@code final} modifier prevents assignment.
 * This fixed version removes the {@code final} flag at runtime before setting the field.
 */
public class ThreadedLRUCacheStrategy_shutdown_16_SBTest {

    @Test
    public void testShutdown() throws Exception {
        // Obtain the private static scheduler field via reflection
        Field schedulerField = ThreadedLRUCacheStrategy.class.getDeclaredField("scheduler");
        schedulerField.setAccessible(true);

        // Remove the final modifier so we can replace the value
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(schedulerField, schedulerField.getModifiers() & ~Modifier.FINAL);

        // Preserve the original scheduler so we can restore it after the test
        Object originalScheduler = schedulerField.get(null);

        try {
            // -----------------------------------------------------------------
            // Scenario 1: awaitTermination returns true – shutdownNow should NOT be called
            // -----------------------------------------------------------------
            ScheduledExecutorService mockScheduler1 = Mockito.mock(ScheduledExecutorService.class);
            // scheduler.shutdown() does nothing (default void)
            Mockito.when(mockScheduler1.awaitTermination(Mockito.anyLong(), Mockito.any(TimeUnit.class)))
                    .thenReturn(true);
            schedulerField.set(null, mockScheduler1);

            ThreadedLRUCacheStrategy.shutdown();

            Mockito.verify(mockScheduler1, Mockito.times(1)).shutdown();
            Mockito.verify(mockScheduler1, Mockito.times(1))
                    .awaitTermination(5L, TimeUnit.SECONDS);
            Mockito.verify(mockScheduler1, Mockito.never()).shutdownNow();

            // -----------------------------------------------------------------
            // Scenario 2: awaitTermination returns false – shutdownNow should be called
            // -----------------------------------------------------------------
            ScheduledExecutorService mockScheduler2 = Mockito.mock(ScheduledExecutorService.class);
            Mockito.when(mockScheduler2.awaitTermination(Mockito.anyLong(), Mockito.any(TimeUnit.class)))
                    .thenReturn(false);
            schedulerField.set(null, mockScheduler2);

            ThreadedLRUCacheStrategy.shutdown();

            Mockito.verify(mockScheduler2, Mockito.times(1)).shutdown();
            Mockito.verify(mockScheduler2, Mockito.times(1))
                    .awaitTermination(5L, TimeUnit.SECONDS);
            Mockito.verify(mockScheduler2, Mockito.times(1)).shutdownNow();

            // -----------------------------------------------------------------
            // Scenario 3: awaitTermination throws InterruptedException – shutdownNow should be called
            // and the thread's interrupt flag should be set
            // -----------------------------------------------------------------
            ScheduledExecutorService mockScheduler3 = Mockito.mock(ScheduledExecutorService.class);
            Mockito.when(mockScheduler3.awaitTermination(Mockito.anyLong(), Mockito.any(TimeUnit.class)))
                    .thenThrow(new InterruptedException("forced"));
            schedulerField.set(null, mockScheduler3);

            // Ensure the current thread is not interrupted before the call
            Thread.interrupted(); // clear flag

            ThreadedLRUCacheStrategy.shutdown();

            Mockito.verify(mockScheduler3, Mockito.times(1)).shutdown();
            Mockito.verify(mockScheduler3, Mockito.times(1))
                    .awaitTermination(5L, TimeUnit.SECONDS);
            Mockito.verify(mockScheduler3, Mockito.times(1)).shutdownNow();

            // The shutdown method re‑interrupts the thread after catching InterruptedException
            assertTrue("Thread should be interrupted after shutdown()", Thread.interrupted());

        } finally {
            // Restore the original scheduler to avoid side effects on other tests
            schedulerField.set(null, originalScheduler);
        }
    }
}
