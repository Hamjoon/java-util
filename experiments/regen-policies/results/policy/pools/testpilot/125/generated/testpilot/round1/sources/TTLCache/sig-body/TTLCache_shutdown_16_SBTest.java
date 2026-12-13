package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.ScheduledExecutorService;

/**
 * Tests the static {@code shutdown()} method of {@link TTLCache}.
 * The test replaces the internal {@code scheduler} with a Mockito mock
 * and verifies that {@code shutdown()} delegates to the scheduler.
 */
public class TTLCache_shutdown_16_SBTest {

    @Test
    public void testShutdown() throws Exception {
        // Arrange: create a mock scheduler and inject it into TTLCache via reflection
        ScheduledExecutorService mockScheduler = Mockito.mock(ScheduledExecutorService.class);
        Field schedulerField = TTLCache.class.getDeclaredField("scheduler");
        schedulerField.setAccessible(true);
        // Preserve the original scheduler so we can restore it after the test (optional but clean)
        Object originalScheduler = schedulerField.get(null);
        schedulerField.set(null, mockScheduler);

        try {
            // Act: invoke the static shutdown method
            TTLCache.shutdown();

            // Assert: verify that the mock scheduler's shutdown method was called exactly once
            Mockito.verify(mockScheduler, Mockito.times(1)).shutdown();
        } finally {
            // Clean‑up: restore the original scheduler to avoid side‑effects on other tests
            schedulerField.set(null, originalScheduler);
        }
    }
}
