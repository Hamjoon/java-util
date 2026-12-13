package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.lang.reflect.Field;

/**
 * Tests for {@link SystemUtilities#addShutdownHook(Runnable)}.
 */
public class SystemUtilities_addShutdownHook_13_SBDUTest {

    @Test
    public void testAddShutdownHook() throws Exception {
        // -----------------------------------------------------------------
        // Helper to fetch the current shutdown‑hook map from Runtime.
        // -----------------------------------------------------------------
        Runtime runtime = Runtime.getRuntime();
        Field hooksField = Runtime.class.getDeclaredField("shutdownHooks");
        hooksField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Thread, Thread> beforeHooks = new HashMap<>((Map<Thread, Thread>) hooksField.get(runtime));

        // -----------------------------------------------------------------
        // 1) Verify that a normal Runnable is executed when the hook thread runs.
        // -----------------------------------------------------------------
        AtomicBoolean ran = new AtomicBoolean(false);
        Runnable good = () -> ran.set(true);
        SystemUtilities.addShutdownHook(good);

        // Capture the newly added hook thread.
        @SuppressWarnings("unchecked")
        Map<Thread, Thread> afterHooks1 = (Map<Thread, Thread>) hooksField.get(runtime);
        Thread hookThread1 = null;
        for (Thread t : afterHooks1.keySet()) {
            if (!beforeHooks.containsKey(t)) {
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
        // Record the current set of hooks again.
        beforeHooks = new HashMap<>(afterHooks1);

        Runnable bad = () -> { throw new RuntimeException("expected"); };
        SystemUtilities.addShutdownHook(bad);

        @SuppressWarnings("unchecked")
        Map<Thread, Thread> afterHooks2 = (Map<Thread, Thread>) hooksField.get(runtime);
        Thread hookThread2 = null;
        for (Thread t : afterHooks2.keySet()) {
            if (!beforeHooks.containsKey(t)) {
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
        afterHooks2.remove(hookThread2);
        afterHooks2.remove(hookThread1);
    }
}
