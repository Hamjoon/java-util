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

        // Act – register the shutdown hook
        SystemUtilities.addShutdownHook(mockHook);

        // Use reflection to obtain the private shutdown‑hook set inside Runtime
        Field hooksField;
        try {
            hooksField = Runtime.class.getDeclaredField("shutdownHooks"); // JDK 8+ name
        } catch (NoSuchFieldException e) {
            // Fallback for older JDKs where the field is named "hooks"
            hooksField = Runtime.class.getDeclaredField("hooks");
        }
        hooksField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Thread> hooks = (Set<Thread>) hooksField.get(Runtime.getRuntime());

        // Find the Thread that wraps our mock Runnable
        Thread registeredThread = null;
        for (Thread t : hooks) {
            // The target Runnable is stored in a private field named "target" inside Thread
            Field targetField = Thread.class.getDeclaredField("target");
            targetField.setAccessible(true);
            Object target = targetField.get(t);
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
