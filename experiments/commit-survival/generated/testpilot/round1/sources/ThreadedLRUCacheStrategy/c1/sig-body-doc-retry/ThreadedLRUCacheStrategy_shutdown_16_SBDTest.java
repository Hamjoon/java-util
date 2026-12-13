package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import static org.mockito.Mockito.*;

public class ThreadedLRUCacheStrategy_shutdown_16_SBDTest {

    @Test
    public void testShutdown() throws Exception {
        // Obtain the private static *final* scheduler field via reflection
        Field schedulerField = ThreadedLRUCacheStrategy.class.getDeclaredField("scheduler");
        schedulerField.setAccessible(true);

        // Remove the final modifier so we can replace the value
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(schedulerField, schedulerField.getModifiers() & ~Modifier.FINAL);

        // Preserve the original scheduler so we can restore it after the test
        Object originalScheduler = schedulerField.get(null);

        // Create a mock ScheduledExecutorService
        ScheduledExecutorService mockScheduler = mock(ScheduledExecutorService.class);

        // Configure the mock:
        // - shutdown() does nothing (default)
        // - awaitTermination returns false to force shutdownNow()
        when(mockScheduler.awaitTermination(5L, TimeUnit.SECONDS)).thenReturn(false);

        // Replace the real scheduler with our mock
        schedulerField.set(null, mockScheduler);

        try {
            // Invoke the method under test
            ThreadedLRUCacheStrategy.shutdown();

            // Verify the expected interactions
            verify(mockScheduler, times(1)).shutdown();
            verify(mockScheduler, times(1)).awaitTermination(5L, TimeUnit.SECONDS);
            verify(mockScheduler, times(1)).shutdownNow();
        } finally {
            // Restore the original scheduler to avoid side‑effects for other tests
            schedulerField.set(null, originalScheduler);
        }
    }
}
