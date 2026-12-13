package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.times;

/**
 * Tests the {@code shutdown()} method of {@link ThreadedLRUCacheStrategy}.
 */
public class ThreadedLRUCacheStrategy_shutdown_16_SDTest {

    @Test
    public void testShutdown() throws Exception {
        // Locate the static ScheduledExecutorService field inside ThreadedLRUCacheStrategy.
        Field schedulerField = null;
        for (Field f : ThreadedLRUCacheStrategy.class.getDeclaredFields()) {
            if (ScheduledExecutorService.class.isAssignableFrom(f.getType())) {
                schedulerField = f;
                break;
            }
        }
        assertNotNull("ThreadedLRUCacheStrategy does not contain a ScheduledExecutorService field", schedulerField);
        schedulerField.setAccessible(true);

        // If the field is declared as final, remove the final modifier so we can inject a mock.
        if (Modifier.isFinal(schedulerField.getModifiers())) {
            Field modifiersField = Field.class.getDeclaredField("modifiers");
            modifiersField.setAccessible(true);
            modifiersField.setInt(schedulerField, schedulerField.getModifiers() & ~Modifier.FINAL);
        }

        // Preserve the original scheduler so we can restore it after the test.
        Object originalScheduler = schedulerField.get(null);

        // Create a mock scheduler and inject it.
        ScheduledExecutorService mockScheduler = Mockito.mock(ScheduledExecutorService.class);
        schedulerField.set(null, mockScheduler);

        try {
            // Invoke the method under test.
            ThreadedLRUCacheStrategy.shutdown();

            // Verify that the mock scheduler received a shutdownNow() call.
            Mockito.verify(mockScheduler, times(1)).shutdownNow();
        } finally {
            // Restore the original scheduler to avoid side‑effects for other tests.
            schedulerField.set(null, originalScheduler);
        }
    }
}
