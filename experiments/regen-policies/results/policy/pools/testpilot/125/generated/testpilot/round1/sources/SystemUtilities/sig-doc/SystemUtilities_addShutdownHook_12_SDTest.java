package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Set;

/**
 * Tests for {@link SystemUtilities#addShutdownHook(Runnable)}.
 */
public class SystemUtilities_addShutdownHook_12_SDTest {

    @Test
    public void testAddShutdownHook() throws Exception {
        // Arrange – create a mock Runnable that we can verify later.
        Runnable mockHook = Mockito.mock(Runnable.class);

        // Act – register the mock as a shutdown hook.
        SystemUtilities.addShutdownHook(mockHook);

        // Obtain the private Runtime shutdown‑hook set via reflection.
        Runtime runtime = Runtime.getRuntime();
        Field hooksField = Runtime.class.getDeclaredField("shutdownHooks");
        hooksField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Thread> hooks = (Set<Thread>) hooksField.get(runtime);

        // Find the Thread that wraps our mock Runnable.
        Thread hookThread = null;
        for (Thread t : hooks) {
            // The Thread class stores the original Runnable in a private field named "target".
            Field targetField = Thread.class.getDeclaredField("target");
            targetField.setAccessible(true);
            Object target = targetField.get(t);
            if (target == mockHook) {
                hookThread = t;
                break;
            }
        }

        // Assert – the hook thread must have been added.
        assertNotNull("The shutdown hook thread should be registered", hookThread);

        // Simulate JVM shutdown by invoking the thread's run method directly.
        hookThread.run();

        // Verify that the mock Runnable's run method was called exactly once.
        Mockito.verify(mockHook, Mockito.times(1)).run();
    }
}
