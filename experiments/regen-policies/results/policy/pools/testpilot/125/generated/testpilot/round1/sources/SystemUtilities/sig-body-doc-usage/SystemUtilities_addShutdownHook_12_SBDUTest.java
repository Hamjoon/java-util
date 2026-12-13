package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Set;
import java.util.HashSet;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tests for {@link SystemUtilities#addShutdownHook(Runnable)}.
 */
public class SystemUtilities_addShutdownHook_12_SBDUTest {

    @Test
    public void testAddShutdownHook() throws Exception {
        // Arrange – a flag that will be set by the hook
        AtomicBoolean hookExecuted = new AtomicBoolean(false);
        Runnable hook = () -> hookExecuted.set(true);

        // Get the Runtime instance and the private shutdownHooks set via reflection
        Runtime runtime = Runtime.getRuntime();
        Field hooksField = Runtime.class.getDeclaredField("shutdownHooks");
        hooksField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Thread> before = new HashSet<>((Set<Thread>) hooksField.get(runtime));

        // Act – add the shutdown hook
        SystemUtilities.addShutdownHook(hook);

        // Capture the newly added thread
        @SuppressWarnings("unchecked")
        Set<Thread> after = (Set<Thread>) hooksField.get(runtime);
        after.removeAll(before);
        assertEquals("Exactly one new shutdown hook should be registered", 1, after.size());

        Thread hookThread = after.iterator().next();

        // Simulate JVM shutdown by starting the hook thread and waiting for it to finish
        hookThread.start();
        hookThread.join();

        // Assert – the hook's runnable was executed
        assertTrue("The shutdown hook should have set the flag to true", hookExecuted.get());

        // Clean‑up – remove the hook so it does not affect other tests
        // (removeShutdownHook throws IllegalArgumentException if the thread has already started,
        //  so we ignore any exception here)
        try {
            runtime.removeShutdownHook(hookThread);
        } catch (IllegalArgumentException ignored) {
        }
    }
}
