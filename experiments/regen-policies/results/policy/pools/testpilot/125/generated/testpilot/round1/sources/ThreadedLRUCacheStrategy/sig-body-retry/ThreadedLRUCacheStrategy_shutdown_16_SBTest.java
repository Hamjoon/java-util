package com.cedarsoftware.util.cache;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class ThreadedLRUCacheStrategy_shutdown_16_SBTest {

    private ScheduledExecutorService originalScheduler;

    @Before
    public void setUp() throws Exception {
        // Save the original scheduler so we can restore it after the test
        Field schedulerField = ThreadedLRUCacheStrategy.class.getDeclaredField("scheduler");
        schedulerField.setAccessible(true);
        originalScheduler = (ScheduledExecutorService) schedulerField.get(null);
    }

    @After
    public void tearDown() throws Exception {
        // Restore the original scheduler (or null if it was never set)
        Field schedulerField = ThreadedLRUCacheStrategy.class.getDeclaredField("scheduler");
        schedulerField.setAccessible(true);

        // Remove the final modifier so we can set the field back
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(schedulerField, schedulerField.getModifiers() & ~Modifier.FINAL);

        schedulerField.set(null, originalScheduler);
    }

    @Test
    public void testShutdown() {
        // Arrange – create a mock scheduler and inject it via reflection
        ScheduledExecutorService mockScheduler = Mockito.mock(ScheduledExecutorService.class);
        try {
            Field schedulerField = ThreadedLRUCacheStrategy.class.getDeclaredField("scheduler");
            schedulerField.setAccessible(true);

            // Remove the final modifier so the static final field can be reassigned
            Field modifiersField = Field.class.getDeclaredField("modifiers");
            modifiersField.setAccessible(true);
            modifiersField.setInt(schedulerField, schedulerField.getModifiers() & ~Modifier.FINAL);

            schedulerField.set(null, mockScheduler);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to inject mock scheduler: " + e);
        }

        // Configure the mock to behave as if termination succeeds quickly
        try {
            when(mockScheduler.awaitTermination(eq(5L), eq(TimeUnit.SECONDS))).thenReturn(true);
        } catch (InterruptedException e) {
            // This will never happen because we are just stubbing the method
            fail("Unexpected InterruptedException while stubbing");
        }

        // Act – invoke the static shutdown method
        ThreadedLRUCacheStrategy.shutdown();

        // Assert – verify the expected interactions with the scheduler
        verify(mockScheduler, times(1)).shutdown();
        verify(mockScheduler, never()).shutdownNow();
        try {
            verify(mockScheduler, times(1)).awaitTermination(eq(5L), eq(TimeUnit.SECONDS));
        } catch (InterruptedException e) {
            // This verification does not throw; the catch is only to satisfy the compiler
            fail("InterruptedException during verification");
        }
    }
}
