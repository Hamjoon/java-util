package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;

public class SystemUtilities_addShutdownHook_12_SBTest {

    /**
     * Retrieves the internal set that the JDK uses to store shutdown‑hook threads.
     * <p>
     * The implementation changed between Java 8 (field {@code shutdownHooks} in {@code Runtime})
     * and Java 9+ (static field {@code hooks} in the private inner class {@code Runtime$Shutdown}).
     * This helper abstracts over those differences so the test works on all supported JDKs.
     */
    @SuppressWarnings("unchecked")
    private static Set<Thread> getShutdownHooks() throws Exception {
        Runtime runtime = Runtime.getRuntime();

        // Java 8 – Runtime has a private field named "shutdownHooks"
        try {
            Field f = Runtime.class.getDeclaredField("shutdownHooks");
            f.setAccessible(true);
            return (Set<Thread>) f.get(runtime);
        } catch (NoSuchFieldException ignored) {
            // Java 9+ – the hooks are stored in a static field of the private inner class Runtime$Shutdown
            Class<?> shutdownClass = Class.forName("java.lang.Runtime$Shutdown");
            Field f = shutdownClass.getDeclaredField("hooks");
            f.setAccessible(true);
            // static field, so instance argument is null
            return (Set<Thread>) f.get(null);
        }
    }

    @Test
    public void testAddShutdownHook() throws Exception {
        // Capture the set of shutdown hooks that already exist (if any)
        Set<Thread> before = new HashSet<>(getShutdownHooks());

        // The runnable we will register – it flips an AtomicBoolean when executed
        AtomicBoolean executed = new AtomicBoolean(false);
        Runnable hook = () -> executed.set(true);

        // Call the method under test
        SystemUtilities.addShutdownHook(hook);

        // Retrieve the set of hooks after registration and locate the newly added thread
        Set<Thread> after = getShutdownHooks();
        Set<Thread> newHooks = new HashSet<>(after);
        newHooks.removeAll(before);                     // keep only the newly added hook(s)

        assertEquals("Exactly one new shutdown hook should be added", 1, newHooks.size());

        Thread hookThread = newHooks.iterator().next();

        // Simulate JVM shutdown by starting the hook thread manually
        hookThread.start();
        hookThread.join(1000); // wait a reasonable time for it to finish

        // Verify that the runnable was indeed executed
        assertTrue("The shutdown hook runnable should have been executed", executed.get());

        // Clean‑up: remove the hook so it does not interfere with other tests or the real JVM shutdown
        Runtime.getRuntime().removeShutdownHook(hookThread);
    }
}
