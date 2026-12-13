package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.concurrent.ScheduledExecutorService;

/**
 * Tests the static {@code shutdown()} method of {@link TTLCache}.
 * The test replaces the internal {@code scheduler} with a Mockito mock,
 * invokes {@code TTLCache.shutdown()}, and verifies that the mock's
 * {@code shutdown()} method is called exactly once.
 *
 * The original test failed because {@code TTLCache.scheduler} is declared
 * as {@code static final}.  The fix removes the {@code final} modifier
 * via reflection before injecting the mock.
 */
public class TTLCache_shutdown_16_SBTest {

    @Test
    public void testShutdown() throws Exception {
        // Obtain the private static scheduler field from TTLCache
        Field schedulerField = TTLCache.class.getDeclaredField("scheduler");
        schedulerField.setAccessible(true);

        // Remove the final modifier so we can replace the value
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(schedulerField, schedulerField.getModifiers() & ~Modifier.FINAL);

        // Preserve the original scheduler so we can restore it after the test
        Object originalScheduler = schedulerField.get(null);

        // Create a mock ScheduledExecutorService
        ScheduledExecutorService mockScheduler = Mockito.mock(ScheduledExecutorService.class);

        try {
            // Inject the mock into the TTLCache class
            schedulerField.set(null, mockScheduler);

            // Call the method under test
            TTLCache.shutdown();

            // Verify that the mock's shutdown() method was invoked exactly once
            Mockito.verify(mockScheduler, Mockito.times(1)).shutdown();
        } finally {
            // Restore the original scheduler (and its final modifier) to avoid side‑effects
            schedulerField.set(null, originalScheduler);
            // Re‑apply the final modifier for cleanliness (optional)
            modifiersField.setInt(schedulerField, schedulerField.getModifiers() | Modifier.FINAL);
        }
    }
}
