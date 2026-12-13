package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_shutdown_16_SBDTest {

    @Test
    public void testShutdown() throws Exception {
        // Obtain the private static scheduler field via reflection
        Field schedulerField = ThreadedLRUCacheStrategy.class.getDeclaredField("scheduler");
        schedulerField.setAccessible(true);
        Object originalScheduler = schedulerField.get(null); // preserve original to restore later

        try {
            // -------------------------------------------------
            // Scenario 1: awaitTermination returns true (normal shutdown)
            // -------------------------------------------------
            ScheduledExecutorService mockScheduler1 = Mockito.mock(ScheduledExecutorService.class);
            Mockito.when(mockScheduler1.awaitTermination(5, TimeUnit.SECONDS)).thenReturn(true);

            // inject mock
            schedulerField.set(null, mockScheduler1);

            // invoke shutdown
            ThreadedLRUCacheStrategy.shutdown();

            // verify interactions
            Mockito.verify(mockScheduler1).shutdown();
            Mockito.verify(mockScheduler1).awaitTermination(5, TimeUnit.SECONDS);
            Mockito.verify(mockScheduler1, Mockito.never()).shutdownNow();

            // -------------------------------------------------
            // Scenario 2: awaitTermination returns false (forced shutdownNow)
            // -------------------------------------------------
            ScheduledExecutorService mockScheduler2 = Mockito.mock(ScheduledExecutorService.class);
            Mockito.when(mockScheduler2.awaitTermination(5, TimeUnit.SECONDS)).thenReturn(false);

            // inject second mock
            schedulerField.set(null, mockScheduler2);

            // invoke shutdown again
            ThreadedLRUCacheStrategy.shutdown();

            // verify interactions for the second scenario
            Mockito.verify(mockScheduler2).shutdown();
            Mockito.verify(mockScheduler2).awaitTermination(5, TimeUnit.SECONDS);
            Mockito.verify(mockScheduler2).shutdownNow();
        } finally {
            // Restore the original scheduler to avoid side‑effects for other tests
            schedulerField.set(null, originalScheduler);
        }
    }
}
