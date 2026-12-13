package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;

public class SystemUtilities_addShutdownHook_13_SBUTest {

    /**
     * Retrieves the internal set that the JDK uses to store shutdown‑hook threads.
     * <p>
     * In Java 8 the field is {@code Runtime.shutdownHooks}. Starting with Java 9 the
     * implementation was moved to {@code java.lang.ApplicationShutdownHooks.hooks}.
     * This helper method tries both locations and returns a mutable copy of the set.
     * </p>
     */
    @SuppressWarnings("unchecked")
    private static Set<Thread> getShutdownHooks() throws Exception {
        // Try the old Java 8 location first
        try {
            Field f = Runtime.class.getDeclaredField("shutdownHooks");
            f.setAccessible(true);
            return new HashSet<>((Set<Thread>) f.get(Runtime.getRuntime()));
        } catch (NoSuchFieldException ignored) {
            // Fall back to the Java 9+ location
            Class<?> appHooks = Class.forName("java.lang.ApplicationShutdownHooks");
            Field f = appHooks.getDeclaredField("hooks");
            f.setAccessible(true);
            // The field is static, so pass null as the instance
            return new HashSet<>((Set<Thread>) f.get(null));
        }
    }

    @Test
    public void testAddShutdownHook() throws Exception {
        // Arrange: a flag that the hook will set
        AtomicBoolean hookExecuted = new AtomicBoolean(false);
        Runnable hook = () -> hookExecuted.set(true);

        // Capture the set of shutdown hooks before we add ours
        Set<Thread> before = getShutdownHooks();

        // Act: add our shutdown hook via the utility method
        SystemUtilities.addShutdownHook(hook);

        // Capture the set after adding the hook
        Set<Thread> after = getShutdownHooks();

        // Determine the newly added thread
        after.removeAll(before);
        assertEquals("Exactly one new shutdown hook should be added", 1, after.size());
        Thread addedThread = after.iterator().next();

        // Simulate JVM shutdown by invoking the thread's run method directly
        addedThread.run();

        // Assert: the hook should have been executed
        assertTrue("The shutdown hook runnable must have been executed", hookExecuted.get());

        // Clean‑up: remove the hook we added so it does not affect other tests
        try {
            Runtime.getRuntime().removeShutdownHook(addedThread);
        } catch (IllegalStateException ignored) {
            // The VM is already shutting down – nothing we can do
        }
    }
}
