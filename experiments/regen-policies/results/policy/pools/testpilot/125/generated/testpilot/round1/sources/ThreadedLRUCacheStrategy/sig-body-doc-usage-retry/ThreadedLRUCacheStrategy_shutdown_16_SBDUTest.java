package com.cedarsoftware.util.cache;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

public class ThreadedLRUCacheStrategy_shutdown_16_SBDUTest {

    /**
     * Utility that removes the {@code final} modifier from a {@code static} field so that it can be
     * reassigned via reflection. This is required because {@code ThreadedLRUCacheStrategy.scheduler}
     * is declared {@code private static final}.
     */
    private static void makeFieldWritable(Field field) throws Exception {
        field.setAccessible(true);
        // Remove the final flag from the field's modifiers
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(field, field.getModifiers() & ~Modifier.FINAL);
    }

    @Test
    public void testShutdown() throws Exception {
        // ------------------------------------------------------------
        // Obtain the private static scheduler field from the strategy
        // ------------------------------------------------------------
        Field schedulerField = ThreadedLRUCacheStrategy.class.getDeclaredField("scheduler");
        makeFieldWritable(schedulerField);                     // allow reassignment
        Object originalScheduler = schedulerField.get(null);   // may be null if not yet initialized

        try {
            // ------------------------------------------------------------
            // Scenario 1: awaitTermination returns true -> shutdownNow NOT called
            // ------------------------------------------------------------
            ScheduledExecutorService mockScheduler1 = mock(ScheduledExecutorService.class);
            when(mockScheduler1.awaitTermination(anyLong(), any(TimeUnit.class))).thenReturn(true);

            // inject mock
            schedulerField.set(null, mockScheduler1);

            // invoke shutdown
            ThreadedLRUCacheStrategy.shutdown();

            // verify interactions
            verify(mockScheduler1, times(1)).shutdown();
            verify(mockScheduler1, never()).shutdownNow();

            // ------------------------------------------------------------
            // Scenario 2: awaitTermination returns false -> shutdownNow called
            // ------------------------------------------------------------
            ScheduledExecutorService mockScheduler2 = mock(ScheduledExecutorService.class);
            when(mockScheduler2.awaitTermination(anyLong(), any(TimeUnit.class))).thenReturn(false);

            // inject second mock
            schedulerField.set(null, mockScheduler2);

            // invoke shutdown again
            ThreadedLRUCacheStrategy.shutdown();

            // verify interactions for the second mock
            verify(mockScheduler2, times(1)).shutdown();
            verify(mockScheduler2, times(1)).shutdownNow();

        } finally {
            // ------------------------------------------------------------
            // Restore original scheduler (or null) to avoid side‑effects
            // ------------------------------------------------------------
            schedulerField.set(null, originalScheduler);
        }
    }
}
