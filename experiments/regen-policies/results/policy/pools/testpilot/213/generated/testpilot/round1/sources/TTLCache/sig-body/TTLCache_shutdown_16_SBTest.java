package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.concurrent.ScheduledExecutorService;
import java.lang.reflect.Field;

/**
 * Tests the static shutdown() method of {@link TTLCache}.
 * The test replaces the internal scheduler with a Mockito mock,
 * invokes {@code TTLCache.shutdown()}, and verifies that the
 * scheduler's {@code shutdown()} method is called exactly once.
 */
public class TTLCache_shutdown_16_SBTest {

    @Test
    public void testShutdown() throws Exception {
        // Obtain the private static field that holds the scheduler.
        Field schedulerField = TTLCache.class.getDeclaredField("scheduler");
        schedulerField.setAccessible(true);

        // Preserve the original scheduler so we can restore it after the test.
        Object originalScheduler = schedulerField.get(null);

        try {
            // Create a mock ScheduledExecutorService.
            ScheduledExecutorService mockScheduler = Mockito.mock(ScheduledExecutorService.class);

            // Inject the mock into the TTLCache class.
            schedulerField.set(null, mockScheduler);

            // Call the method under test.
            TTLCache.shutdown();

            // Verify that the mock's shutdown() method was invoked exactly once.
            Mockito.verify(mockScheduler, Mockito.times(1)).shutdown();
        } finally {
            // Restore the original scheduler to avoid side‑effects for other tests.
            schedulerField.set(null, originalScheduler);
        }
    }
}
