package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.HashSet;
import java.util.concurrent.atomic.AtomicBoolean;
import java.lang.reflect.Field;

public class SystemUtilities_addShutdownHook_12_SUTest {

    @Test
    public void testAddShutdownHook() throws Exception {
        // Obtain the Runtime instance and reflectively access its shutdown‑hook set.
        Runtime runtime = Runtime.getRuntime();
        Field hooksField;
        try {
            // JDK 8+ uses the name "shutdownHooks"
            hooksField = Runtime.class.getDeclaredField("shutdownHooks");
        } catch (NoSuchFieldException e) {
            // Older JDKs (or some implementations) may use "hooks"
            hooksField = Runtime.class.getDeclaredField("hooks");
        }
        hooksField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Set<Thread> before = new HashSet<>((Set<Thread>) hooksField.get(runtime));

        // Prepare a runnable that records its execution.
        AtomicBoolean ran = new AtomicBoolean(false);
        Runnable hook = () -> ran.set(true);

        // Call the method under test.
        SystemUtilities.addShutdownHook(hook);

        // Capture the set after the call and determine the newly added thread.
        @SuppressWarnings("unchecked")
        Set<Thread> after = (Set<Thread>) hooksField.get(runtime);
        after.removeAll(before); // now 'after' contains only the new hook thread(s)

        assertEquals("Exactly one shutdown hook should be added", 1, after.size());

        Thread hookThread = after.iterator().next();

        // Execute the hook thread manually to verify the runnable runs.
        hookThread.start();
        hookThread.join();

        assertTrue("Shutdown hook runnable should have been executed", ran.get());

        // Clean up: remove the hook so it does not affect other tests or JVM shutdown.
        try {
            runtime.removeShutdownHook(hookThread);
        } catch (IllegalArgumentException ignored) {
            // The hook may have already been started; ignore.
        }
    }
}
