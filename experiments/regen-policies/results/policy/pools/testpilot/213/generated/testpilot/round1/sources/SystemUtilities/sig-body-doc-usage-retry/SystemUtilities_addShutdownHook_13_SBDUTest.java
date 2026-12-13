package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Set;
import java.util.HashSet;
import java.util.concurrent.atomic.AtomicBoolean;
import java.lang.reflect.Field;

/**
 * Tests for {@link SystemUtilities#addShutdownHook(Runnable)}.
 *
 * The original test accessed a non‑existent field {@code Runtime.shutdownHooks}.
 * In modern JDKs the shutdown‑hook collection lives in the internal class
 * {@code java.lang.Shutdown} as a private static {@code Set<Thread>} named
 * {@code hooks}.  This version reflects into that class to obtain the current
 * hooks, adds new ones via {@code SystemUtilities.addShutdownHook}, and then
 * verifies the behaviour of the created hook threads.
 */
public class SystemUtilities_addShutdownHook_13_SBDUTest {

    /**
     * Retrieves the internal {@code Set<Thread>} that holds the JVM shutdown hooks.
     *
     * @return the mutable set of registered shutdown‑hook threads
     * @throws Exception if reflection fails
     */
    @SuppressWarnings("unchecked")
    private static Set<Thread> getShutdownHooks() throws Exception {
        // The internal class is {@code java.lang.Shutdown} (JDK 8+ and JDK 9+)
        Class<?> shutdownClass = Class.forName("java.lang.Shutdown");
        Field hooksField = shutdownClass.getDeclaredField("hooks");
        hooksField.setAccessible(true);
        // The field is static, so we pass {@code null} as the target instance.
        return (Set<Thread>) hooksField.get(null);
    }

    @Test
    public void testAddShutdownHook() throws Exception {
        // -----------------------------------------------------------------
        // 0) Capture the current set of shutdown‑hook threads.
        // -----------------------------------------------------------------
        Set<Thread> beforeHooks = new HashSet<>(getShutdownHooks());

        // -----------------------------------------------------------------
        // 1) Verify that a normal Runnable is executed when the hook thread runs.
        // -----------------------------------------------------------------
        AtomicBoolean ran = new AtomicBoolean(false);
        Runnable good = () -> ran.set(true);
        SystemUtilities.addShutdownHook(good);

        // Capture the newly added hook thread.
        Set<Thread> afterHooks1 = getShutdownHooks();
        Thread hookThread1 = null;
        for (Thread t : afterHooks1) {
            if (!beforeHooks.contains(t)) {
                hookThread1 = t;
                break;
            }
        }
        assertNotNull("Shutdown hook thread should have been added", hookThread1);

        // Run the hook thread manually and verify the runnable executed.
        hookThread1.run();
        assertTrue("Runnable added via addShutdownHook should have been executed", ran.get());

        // -----------------------------------------------------------------
        // 2) Verify that an exception thrown by the Runnable is caught and does not escape.
        // -----------------------------------------------------------------
        // Record the current set of hooks again (including the first one we added).
        beforeHooks = new HashSet<>(afterHooks1);

        Runnable bad = () -> { throw new RuntimeException("expected"); };
        SystemUtilities.addShutdownHook(bad);

        Set<Thread> afterHooks2 = getShutdownHooks();
        Thread hookThread2 = null;
        for (Thread t : afterHooks2) {
            if (!beforeHooks.contains(t)) {
                hookThread2 = t;
                break;
            }
        }
        assertNotNull("Second shutdown hook thread should have been added", hookThread2);

        // The run() call must not propagate the exception.
        try {
            hookThread2.run();
        } catch (Exception e) {
            fail("Exception from the hook runnable should have been caught inside addShutdownHook");
        }

        // -----------------------------------------------------------------
        // Clean‑up: remove the hooks we added so they do not affect other tests.
        // -----------------------------------------------------------------
        Set<Thread> currentHooks = getShutdownHooks();
        currentHooks.remove(hookThread1);
        currentHooks.remove(hookThread2);
    }
}
