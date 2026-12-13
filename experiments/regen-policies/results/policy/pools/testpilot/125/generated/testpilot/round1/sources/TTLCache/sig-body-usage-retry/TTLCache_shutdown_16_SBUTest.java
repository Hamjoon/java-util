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
 * The test replaces the internal scheduler with a Mockito mock,
 * invokes {@code TTLCache.shutdown()}, and verifies that the mock's
 * {@code shutdown()} method is called exactly once.
 *
 * The original test failed because {@code TTLCache.scheduler} is declared
 * {@code static final}.  Setting a {@code final} field via reflection requires
 * clearing the {@code final} modifier before the assignment.  This version
 * does that safely and restores the original value after the test.
 */
public class TTLCache_shutdown_16_SBUTest {

    @Test
    public void testShutdown() throws Exception {
        // Obtain the private static final scheduler field from TTLCache
        Field schedulerField = TTLCache.class.getDeclaredField("scheduler");
        schedulerField.setAccessible(true);

        // Remove the final modifier so we can replace the value
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(schedulerField, schedulerField.getModifiers() & ~Modifier.FINAL);

        // Preserve the original scheduler so we can restore it after the test
        ScheduledExecutorService originalScheduler =
                (ScheduledExecutorService) schedulerField.get(null);

        // Create a Mockito mock for ScheduledExecutorService
        ScheduledExecutorService mockScheduler = Mockito.mock(ScheduledExecutorService.class);

        try {
            // Replace the internal scheduler with the mock
            schedulerField.set(null, mockScheduler);

            // Call the method under test
            TTLCache.shutdown();

            // Verify that the mock's shutdown() method was invoked exactly once
            Mockito.verify(mockScheduler, Mockito.times(1)).shutdown();
        } finally {
            // Restore the original scheduler to avoid side‑effects on other tests
            schedulerField.set(null, originalScheduler);
        }
    }
}
