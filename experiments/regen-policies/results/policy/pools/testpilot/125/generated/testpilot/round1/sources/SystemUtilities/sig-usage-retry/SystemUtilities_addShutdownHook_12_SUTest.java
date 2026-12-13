package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;

public class SystemUtilities_addShutdownHook_12_SUTest {

    /**
     * Retrieves the internal Set that holds the JVM shutdown‑hook threads.
     * The implementation differs between JDK versions:
     * <ul>
     *   <li>JDK 8 – Runtime has a private instance field named {@code shutdownHooks}.</li>
     *   <li>JDK 9+ – the set lives in {@code java.lang.ApplicationShutdownHooks} as a private static field {@code hooks}.</li>
     * </ul>
     *
     * @return a {@link Set} containing the current shutdown‑hook threads
     * @throws Exception if the internal structure cannot be accessed
     */
    @SuppressWarnings("unchecked")
    private Set<Thread> getShutdownHookSet() throws Exception {
        // First try the JDK‑8 style field in Runtime.
        try {
            Field f = Runtime.class.getDeclaredField("shutdownHooks");
            f.setAccessible(true);
            Runtime rt = Runtime.getRuntime();
            return (Set<Thread>) f.get(rt);
        } catch (NoSuchFieldException ignored) {
            // Fall back to the JDK‑9+ location.
        }

        // JDK 9+ stores the hooks in java.lang.ApplicationShutdownHooks.hooks
        Class<?> appHooksClass = Class.forName("java.lang.ApplicationShutdownHooks");
        Field f = appHooksClass.getDeclaredField("hooks");
        f.setAccessible(true);
        return (Set<Thread>) f.get(null); // static field, instance is null
    }

    @Test
    public void testAddShutdownHook() throws Exception {
        // Capture the current set of hooks.
        Set<Thread> before = new HashSet<>(getShutdownHookSet());

        // Prepare a runnable that records its execution.
        AtomicBoolean ran = new AtomicBoolean(false);
        Runnable hook = () -> ran.set(true);

        // Call the method under test.
        SystemUtilities.addShutdownHook(hook);

        // Determine which thread was added.
        Set<Thread> after = getShutdownHookSet();
        after.removeAll(before); // now 'after' contains only the newly added thread(s)

        assertEquals("Exactly one shutdown hook should be added", 1, after.size());

        Thread hookThread = after.iterator().next();

        // Execute the hook thread manually to verify the runnable runs.
        hookThread.start();
        hookThread.join();

        assertTrue("Shutdown hook runnable should have been executed", ran.get());

        // Clean up: remove the hook so it does not affect other tests or JVM shutdown.
        try {
            Runtime.getRuntime().removeShutdownHook(hookThread);
        } catch (IllegalArgumentException ignored) {
            // The hook may have already been started; ignore.
        }
    }
}
