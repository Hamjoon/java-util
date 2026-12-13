package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.concurrent.ScheduledExecutorService;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Tests the static {@code shutdown()} method of {@link TTLCache}.
 * The test replaces the internal scheduler with a Mockito mock,
 * invokes {@code TTLCache.shutdown()}, and verifies that the
 * scheduler's {@code shutdown()} method is called exactly once.
 *
 * The original {@code TTLCache.scheduler} field is {@code static final},
 * therefore the test temporarily removes the {@code final} modifier via
 * reflection before injecting the mock, and restores the original value
 * afterwards.
 */
public class TTLCache_shutdown_16_SBTest {

    @Test
    public void testShutdown() throws Exception {
        // Obtain the private static final field that holds the scheduler.
        Field schedulerField = TTLCache.class.getDeclaredField("scheduler");
        schedulerField.setAccessible(true);

        // Preserve the original scheduler so we can restore it after the test.
        Object originalScheduler = schedulerField.get(null);

        // --- make the field non‑final so we can inject a mock -----------------
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(schedulerField,
                schedulerField.getModifiers() & ~Modifier.FINAL);
        // ---------------------------------------------------------------------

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
            // Restore the original scheduler (and its final modifier) to avoid side‑effects.
            schedulerField.set(null, originalScheduler);
            modifiersField.setInt(schedulerField,
                    schedulerField.getModifiers() | Modifier.FINAL);
        }
    }
}
