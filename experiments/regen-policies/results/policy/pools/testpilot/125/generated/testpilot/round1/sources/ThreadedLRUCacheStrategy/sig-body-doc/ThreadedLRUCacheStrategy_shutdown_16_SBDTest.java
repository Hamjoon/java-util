package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_shutdown_16_SBDTest {

    @Test
    public void testShutdown() throws Exception {
        // Arrange: create a mock scheduler that will *not* terminate in time
        ScheduledExecutorService mockScheduler = Mockito.mock(ScheduledExecutorService.class);
        Mockito.when(mockScheduler.awaitTermination(5L, TimeUnit.SECONDS)).thenReturn(false);

        // Inject the mock into the private static field of ThreadedLRUCacheStrategy
        java.lang.reflect.Field schedulerField = ThreadedLRUCacheStrategy.class
                .getDeclaredField("scheduler");
        schedulerField.setAccessible(true);
        schedulerField.set(null, mockScheduler);

        // Act: invoke the shutdown method
        ThreadedLRUCacheStrategy.shutdown();

        // Assert: verify the expected interactions with the scheduler
        Mockito.verify(mockScheduler).shutdown();                     // graceful shutdown requested
        Mockito.verify(mockScheduler).awaitTermination(5L, TimeUnit.SECONDS); // waited for termination
        Mockito.verify(mockScheduler).shutdownNow();                 // forced shutdown because await timed out
    }
}
