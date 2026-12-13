package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import org.junit.After;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.lang.reflect.Field;
import java.util.concurrent.ScheduledExecutorService;

/**
 * Tests the static {@code TTLCache.shutdown()} method.
 * The test replaces the internal scheduler with a Mockito mock,
 * invokes {@code shutdown()}, and verifies that the scheduler's
 * {@code shutdown()} method is called exactly once.
 */
public class TTLCache_shutdown_16_SBUTest {

    // Hold the original scheduler so we can restore it after the test
    private ScheduledExecutorService originalScheduler;

    @Before
    public void setUp() throws Exception {
        // Grab the private static field named "scheduler"
        Field schedulerField = TTLCache.class.getDeclaredField("scheduler");
        schedulerField.setAccessible(true);
        // Save the original value (may be null)
        originalScheduler = (ScheduledExecutorService) schedulerField.get(null);
    }

    @After
    public void tearDown() throws Exception {
        // Restore the original scheduler to avoid side‑effects for other tests
        Field schedulerField = TTLCache.class.getDeclaredField("scheduler");
        schedulerField.setAccessible(true);
        schedulerField.set(null, originalScheduler);
    }

    @Test
    public void testShutdown() throws Exception {
        // Create a mock ScheduledExecutorService
        ScheduledExecutorService mockScheduler = mock(ScheduledExecutorService.class);

        // Inject the mock into TTLCache
        Field schedulerField = TTLCache.class.getDeclaredField("scheduler");
        schedulerField.setAccessible(true);
        schedulerField.set(null, mockScheduler);

        // Call the method under test
        TTLCache.shutdown();

        // Verify that the mock's shutdown() method was invoked exactly once
        verify(mockScheduler, times(1)).shutdown();
    }
}
