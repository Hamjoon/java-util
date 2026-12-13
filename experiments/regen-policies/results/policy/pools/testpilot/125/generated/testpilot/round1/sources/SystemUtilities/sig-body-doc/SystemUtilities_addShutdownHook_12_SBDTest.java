package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link SystemUtilities#addShutdownHook(Runnable)}.
 */
public class SystemUtilities_addShutdownHook_12_SBDTest {

    @Test
    public void testAddShutdownHook() throws Exception {
        // Arrange – a flag that the hook will set
        final boolean[] hookRan = {false};
        Runnable hook = () -> hookRan[0] = true;

        // Get the Runtime instance and the private shutdownHooks set via reflection
        Runtime runtime = Runtime.getRuntime();
        Field hooksField = Runtime.class.getDeclaredField("shutdownHooks");
        hooksField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Thread> beforeHooks = new HashSet<>((Set<Thread>) hooksField.get(runtime));

        // Act – add the shutdown hook
        SystemUtilities.addShutdownHook(hook);

        // Capture the new set of hooks and locate the newly added thread
        @SuppressWarnings("unchecked")
        Set<Thread> afterHooks = (Set<Thread>) hooksField.get(runtime);
        Set<Thread> newHooks = new HashSet<>(afterHooks);
        newHooks.removeAll(beforeHooks);

        // There must be exactly one new hook thread
        assertEquals("Exactly one new shutdown hook should be added", 1, newHooks.size());

        Thread hookThread = newHooks.iterator().next();

        // Simulate JVM shutdown by invoking the thread's run method directly
        hookThread.run();

        // Assert – the hook's runnable was executed
        assertTrue("The shutdown hook runnable should have been executed", hookRan[0]);

        // Clean‑up – remove the hook so it does not affect other tests
        runtime.removeShutdownHook(hookThread);
    }
}
