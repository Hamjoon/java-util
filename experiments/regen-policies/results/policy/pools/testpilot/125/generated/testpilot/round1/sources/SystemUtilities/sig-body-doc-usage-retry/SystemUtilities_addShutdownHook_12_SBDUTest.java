package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;

/**
 * Tests for {@link SystemUtilities#addShutdownHook(Runnable)}.
 *
 * The original test relied on a private field named {@code shutdownHooks} inside {@link Runtime},
 * which no longer exists in recent JDK releases (the field was renamed to {@code hooks}).
 * This fixed version attempts to locate the correct field name dynamically, falling back to the
 * older name if necessary. The rest of the test logic remains unchanged.
 */
public class SystemUtilities_addShutdownHook_12_SBDUTest {

    @Test
    public void testAddShutdownHook() throws Exception {
        // Arrange – a flag that will be set by the hook
        AtomicBoolean hookExecuted = new AtomicBoolean(false);
        Runnable hook = () -> hookExecuted.set(true);

        // Obtain the Runtime instance
        Runtime runtime = Runtime.getRuntime();

        // Locate the private Set<Thread> that holds shutdown hooks.
        // In older JDKs the field is called "shutdownHooks", in newer ones it is "hooks".
        Field hooksField;
        try {
            hooksField = Runtime.class.getDeclaredField("shutdownHooks");
        } catch (NoSuchFieldException e) {
            // Fallback for newer JDKs
            hooksField = Runtime.class.getDeclaredField("hooks");
        }
        hooksField.setAccessible(true);

        // Capture the set of hooks before we add our own
        @SuppressWarnings("unchecked")
        Set<Thread> before = new HashSet<>((Set<Thread>) hooksField.get(runtime));

        // Act – add the shutdown hook via the utility method
        SystemUtilities.addShutdownHook(hook);

        // Capture the set after registration and determine the newly added thread
        @SuppressWarnings("unchecked")
        Set<Thread> after = (Set<Thread>) hooksField.get(runtime);
        after.removeAll(before);
        assertEquals("Exactly one new shutdown hook should be registered", 1, after.size());

        Thread hookThread = after.iterator().next();

        // Simulate JVM shutdown by starting the hook thread directly
        hookThread.start();
        hookThread.join();

        // Assert – the hook's runnable was executed
        assertTrue("The shutdown hook should have set the flag to true", hookExecuted.get());

        // Clean‑up – remove the hook so it does not affect other tests.
        // removeShutdownHook throws IllegalArgumentException if the thread has already started,
        // so we ignore any exception here.
        try {
            runtime.removeShutdownHook(hookThread);
        } catch (IllegalArgumentException ignored) {
        }
    }
}
