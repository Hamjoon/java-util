package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.concurrent.ScheduledExecutorService;

/**
 * Tests the {@code TTLCache.shutdown()} method.
 *
 * The test replaces the internal static {@code scheduler} field (which is declared
 * {@code private static final}) with a Mockito mock, invokes {@code shutdown()},
 * and verifies that the mock's {@code shutdown()} method is called exactly once.
 * The original scheduler is restored after the test to avoid side‑effects for
 * other tests.
 */
public class TTLCache_shutdown_16_SBDTest {

    @Test
    public void testShutdown() throws Exception {
        // --------------------------------------------------------------------
        // 1. Obtain the private static final scheduler field from TTLCache.
        // --------------------------------------------------------------------
        Field schedulerField = TTLCache.class.getDeclaredField("scheduler");
        schedulerField.setAccessible(true);

        // Remove the final modifier so we can replace the value.
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(schedulerField, schedulerField.getModifiers() & ~Modifier.FINAL);

        // Save the original scheduler so we can restore it later.
        Object originalScheduler = schedulerField.get(null);

        // --------------------------------------------------------------------
        // 2. Create a Mockito mock for ScheduledExecutorService.
        // --------------------------------------------------------------------
        ScheduledExecutorService mockScheduler = Mockito.mock(ScheduledExecutorService.class);

        // Replace the static scheduler with our mock.
        schedulerField.set(null, mockScheduler);

        try {
            // ----------------------------------------------------------------
            // 3. Call the method under test.
            // ----------------------------------------------------------------
            TTLCache.shutdown();

            // ----------------------------------------------------------------
            // 4. Verify that the mock's shutdown() method was invoked exactly once.
            // ----------------------------------------------------------------
            Mockito.verify(mockScheduler, Mockito.times(1)).shutdown();
        } finally {
            // ----------------------------------------------------------------
            // 5. Restore the original scheduler to keep the JVM state clean.
            // ----------------------------------------------------------------
            schedulerField.set(null, originalScheduler);
        }
    }
}
