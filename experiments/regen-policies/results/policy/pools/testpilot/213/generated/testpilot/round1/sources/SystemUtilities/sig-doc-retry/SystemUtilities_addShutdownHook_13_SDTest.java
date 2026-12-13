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
public class SystemUtilities_addShutdownHook_13_SDTest {

    @Test
    public void testAddShutdownHook() throws Exception {
        // Arrange – a mock Runnable that we can verify later
        Runnable mockHook = Mockito.mock(Runnable.class);

        // Act – register the shutdown hook via the utility method
        SystemUtilities.addShutdownHook(mockHook);

        // -----------------------------------------------------------------
        // Locate the internal set that holds shutdown‑hook threads.
        // In JDK 8 the set lives in Runtime (field "shutdownHooks").
        // In JDK 9+ it lives in java.lang.ApplicationShutdownHooks (field "hooks").
        // -----------------------------------------------------------------
        Set<Thread> hookThreads;
        try {
            // JDK 8 path
            Field hooksField = Runtime.class.getDeclaredField("shutdownHooks");
            hooksField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Set<Thread> set = (Set<Thread>) hooksField.get(Runtime.getRuntime());
            hookThreads = set;
        } catch (NoSuchFieldException e) {
            // JDK 9+ path – internal class ApplicationShutdownHooks
            Class<?> appHooksClass = Class.forName("java.lang.ApplicationShutdownHooks");
            Field hooksField = appHooksClass.getDeclaredField("hooks");
            hooksField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Set<Thread> set = (Set<Thread>) hooksField.get(null); // static field
            hookThreads = set;
        }

        // Find the Thread that wraps our mock Runnable
        Thread registeredThread = null;
        for (Thread t : hookThreads) {
            // The Runnable passed to Runtime.addShutdownHook ends up as the Thread's target.
            // In OpenJDK the field is named "target". If not present, fall back to "runnable".
            Object target = null;
            try {
                Field targetField = Thread.class.getDeclaredField("target");
                targetField.setAccessible(true);
                target = targetField.get(t);
            } catch (NoSuchFieldException ignored) {
                // Some JDKs (e.g., IBM) use a different name.
                try {
                    Field runnableField = Thread.class.getDeclaredField("runnable");
                    runnableField.setAccessible(true);
                    target = runnableField.get(t);
                } catch (NoSuchFieldException ignored2) {
                    // give up – this thread is not our hook
                }
            }
            if (target == mockHook) {
                registeredThread = t;
                break;
            }
        }

        // Assert that the hook was indeed registered
        assertNotNull("Shutdown hook thread should be registered", registeredThread);

        try {
            // Simulate JVM shutdown by invoking the thread's run method directly
            registeredThread.run();

            // Verify that the mock Runnable's run method was called exactly once
            Mockito.verify(mockHook, Mockito.times(1)).run();
        } finally {
            // Clean‑up: remove the hook so it does not affect other tests or the JVM shutdown
            try {
                Runtime.getRuntime().removeShutdownHook(registeredThread);
            } catch (IllegalStateException ignored) {
                // The hook may already be running; ignore for test purposes
            }
        }
    }
}
