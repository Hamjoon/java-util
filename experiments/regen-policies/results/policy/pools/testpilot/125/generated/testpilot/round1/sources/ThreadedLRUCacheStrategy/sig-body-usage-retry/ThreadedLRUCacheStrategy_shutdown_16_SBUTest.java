package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import org.mockito.InOrder;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ThreadedLRUCacheStrategy_shutdown_16_SBUTest {

    @Test
    public void testShutdown() throws Exception {
        // ------------------------------------------------------------
        // Arrange – replace the private static final scheduler with a mock
        // ------------------------------------------------------------
        Field schedulerField = ThreadedLRUCacheStrategy.class.getDeclaredField("scheduler");
        schedulerField.setAccessible(true);

        // Remove the final modifier so we can inject a mock
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(schedulerField, schedulerField.getModifiers() & ~Modifier.FINAL);

        // Preserve the original scheduler so we can restore it after the test
        ScheduledExecutorService originalScheduler = (ScheduledExecutorService) schedulerField.get(null);

        // Create a mock scheduler
        ScheduledExecutorService mockScheduler = mock(ScheduledExecutorService.class);
        // Simulate a graceful shutdown: awaitTermination returns true
        when(mockScheduler.awaitTermination(5, TimeUnit.SECONDS)).thenReturn(true);

        // Inject the mock into the class
        schedulerField.set(null, mockScheduler);

        try {
            // ------------------------------------------------------------
            // Act – invoke the static shutdown method
            // ------------------------------------------------------------
            ThreadedLRUCacheStrategy.shutdown();

            // ------------------------------------------------------------
            // Assert – verify correct interaction order with the mock
            // ------------------------------------------------------------
            InOrder inOrder = inOrder(mockScheduler);
            // shutdown() must be called first
            inOrder.verify(mockScheduler).shutdown();
            // then awaitTermination(...)
            inOrder.verify(mockScheduler).awaitTermination(5, TimeUnit.SECONDS);
            // Since awaitTermination returned true, shutdownNow() must NOT be called
            verify(mockScheduler, never()).shutdownNow();

        } finally {
            // ------------------------------------------------------------
            // Cleanup – restore the original scheduler to avoid side‑effects
            // ------------------------------------------------------------
            schedulerField.set(null, originalScheduler);
        }
    }
}
