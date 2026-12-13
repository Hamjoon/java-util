package com.cedarsoftware.util.cache;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ThreadedLRUCacheStrategy_shutdown_16_SBTest {

    @Test
    public void testShutdown() throws Exception {
        // Arrange – create a mock scheduler and inject it into the class via reflection
        ScheduledExecutorService mockScheduler = mock(ScheduledExecutorService.class);
        when(mockScheduler.awaitTermination(5, TimeUnit.SECONDS)).thenReturn(false); // force fallback

        // The scheduler field is private static final; make it mutable via reflection
        Field schedulerField = ThreadedLRUCacheStrategy.class.getDeclaredField("scheduler");
        schedulerField.setAccessible(true);

        // Remove the final modifier so we can replace the value
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(schedulerField, schedulerField.getModifiers() & ~Modifier.FINAL);

        // Store original value to restore later (good practice, not strictly required for this test)
        Object originalScheduler = schedulerField.get(null);
        schedulerField.set(null, mockScheduler);

        try {
            // Act – invoke the method under test
            ThreadedLRUCacheStrategy.shutdown();

            // Assert – verify the expected interactions with the mock scheduler
            verify(mockScheduler, times(1)).shutdown();
            verify(mockScheduler, times(1)).awaitTermination(5, TimeUnit.SECONDS);
            verify(mockScheduler, times(1)).shutdownNow();
            verifyNoMoreInteractions(mockScheduler);
        } finally {
            // Restore the original scheduler to avoid side‑effects on other tests
            schedulerField.set(null, originalScheduler);
        }
    }
}
