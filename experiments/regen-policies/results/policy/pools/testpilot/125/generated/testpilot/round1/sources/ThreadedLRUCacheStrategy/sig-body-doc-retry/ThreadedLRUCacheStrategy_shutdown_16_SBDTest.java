package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_shutdown_16_SBDTest {

    // keep a reference to the original scheduler so we can restore it after the test
    private ScheduledExecutorService originalScheduler;

    @Before
    public void setUp() throws Exception {
        // capture the original scheduler (may be null if not yet initialised)
        Field schedulerField = ThreadedLRUCacheStrategy.class.getDeclaredField("scheduler");
        schedulerField.setAccessible(true);
        originalScheduler = (ScheduledExecutorService) schedulerField.get(null);
    }

    @After
    public void tearDown() throws Exception {
        // restore the original scheduler to avoid side‑effects for other tests
        Field schedulerField = ThreadedLRUCacheStrategy.class.getDeclaredField("scheduler");
        schedulerField.setAccessible(true);

        // remove the final modifier so we can set the field back
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(schedulerField, schedulerField.getModifiers() & ~Modifier.FINAL);

        schedulerField.set(null, originalScheduler);
    }

    @Test
    public void testShutdown() throws Exception {
        // Arrange: create a mock scheduler that will *not* terminate in time
        ScheduledExecutorService mockScheduler = Mockito.mock(ScheduledExecutorService.class);
        Mockito.when(mockScheduler.awaitTermination(5L, TimeUnit.SECONDS)).thenReturn(false);

        // Inject the mock into the private static final field of ThreadedLRUCacheStrategy
        Field schedulerField = ThreadedLRUCacheStrategy.class.getDeclaredField("scheduler");
        schedulerField.setAccessible(true);

        // The field is declared as `static final`.  To overwrite it we must also clear the
        // `final` flag via reflection (this works on Java 8‑17; for newer versions additional
        // handling may be required, but it is sufficient for the test environment).
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(schedulerField, schedulerField.getModifiers() & ~Modifier.FINAL);

        schedulerField.set(null, mockScheduler);

        // Act: invoke the shutdown method
        ThreadedLRUCacheStrategy.shutdown();

        // Assert: verify the expected interactions with the scheduler
        Mockito.verify(mockScheduler).shutdown(); // graceful shutdown requested
        Mockito.verify(mockScheduler).awaitTermination(5L, TimeUnit.SECONDS); // waited for termination
        Mockito.verify(mockScheduler).shutdownNow(); // forced shutdown because await timed out
    }
}
