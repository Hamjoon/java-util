package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.concurrent.ScheduledExecutorService;

/**
 * Tests the static {@code shutdown()} method of {@link TTLCache}.
 * The test replaces the internal {@code scheduler} with a Mockito mock
 * and verifies that {@code shutdown()} delegates to the scheduler.
 *
 * The original test failed because {@code TTLCache.scheduler} is declared
 * {@code static final}.  The fix clears the {@code final} modifier via
 * reflection before assigning the mock instance.
 */
public class TTLCache_shutdown_16_SBTest {

    @Test
    public void testShutdown() throws Exception {
        // Arrange: create a mock scheduler
        ScheduledExecutorService mockScheduler = Mockito.mock(ScheduledExecutorService.class);

        // Obtain the private static field
        Field schedulerField = TTLCache.class.getDeclaredField("scheduler");
        schedulerField.setAccessible(true);

        // Remove the final modifier so we can replace the value
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(schedulerField, schedulerField.getModifiers() & ~Modifier.FINAL);

        // Preserve the original scheduler to restore later (optional but clean)
        Object originalScheduler = schedulerField.get(null);
        schedulerField.set(null, mockScheduler);

        try {
            // Act: invoke the static shutdown method
            TTLCache.shutdown();

            // Assert: verify that the mock scheduler's shutdown method was called exactly once
            Mockito.verify(mockScheduler, Mockito.times(1)).shutdown();
        } finally {
            // Clean‑up: restore the original scheduler and re‑apply the final modifier
            schedulerField.set(null, originalScheduler);
            modifiersField.setInt(schedulerField, schedulerField.getModifiers() | Modifier.FINAL);
        }
    }
}
