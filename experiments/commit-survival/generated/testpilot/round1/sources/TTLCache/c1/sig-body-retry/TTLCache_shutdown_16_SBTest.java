package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.concurrent.ScheduledExecutorService;

import static org.mockito.Mockito.*;

public class TTLCache_shutdown_16_SBTest {

    @Test
    public void testShutdown() throws Exception {
        // Obtain the private static final scheduler field from TTLCache
        Field schedulerField = TTLCache.class.getDeclaredField("scheduler");
        schedulerField.setAccessible(true);

        // Remove the 'final' modifier so we can replace the value
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(schedulerField, schedulerField.getModifiers() & ~Modifier.FINAL);

        // Preserve the original scheduler so we can restore it after the test
        Object originalScheduler = schedulerField.get(null);

        // Create a mock ScheduledExecutorService
        ScheduledExecutorService mockScheduler = mock(ScheduledExecutorService.class);

        // Replace the real scheduler with our mock
        schedulerField.set(null, mockScheduler);

        try {
            // Invoke the method under test
            TTLCache.shutdown();

            // Verify that the mock's shutdown() method was called exactly once
            verify(mockScheduler, times(1)).shutdown();
        } finally {
            // Restore the original scheduler (and the final modifier) to avoid side‑effects for other tests
            schedulerField.set(null, originalScheduler);
            // Restore the 'final' flag (optional, but keeps the class state clean)
            modifiersField.setInt(schedulerField, schedulerField.getModifiers() | Modifier.FINAL);
        }
    }
}
