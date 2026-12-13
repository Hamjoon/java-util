package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link SystemUtilities#addShutdownHook(Runnable)}.
 *
 * The original test accessed a private field {@code Runtime.shutdownHooks} which no longer exists
 * in recent JDKs (the shutdown‑hook set was moved to {@code java.lang.Shutdown}).  This version
 * obtains the hook set reflectively from either location, making the test work on all supported
 * JDK versions.
 */
public class SystemUtilities_addShutdownHook_13_SDUTest {

    /**
     * Retrieves the internal {@code Set<Thread>} that holds the JVM shutdown hooks.
     * <p>
     * In JDK 8 the field is {@code Runtime.shutdownHooks}.  Starting with JDK 9 the field was
     * moved to the internal class {@code java.lang.Shutdown} and renamed to {@code hooks}.
     *
     * @return the mutable set that contains the currently registered shutdown‑hook threads
     * @throws Exception if the internal representation cannot be accessed
     */
    @SuppressWarnings("unchecked")
    private static Set<Thread> getShutdownHookSet() throws Exception {
        // Try the old JDK 8 location first.
        try {
            Runtime runtime = Runtime.getRuntime();
            Field f = Runtime.class.getDeclaredField("shutdownHooks");
            f.setAccessible(true);
            return (Set<Thread>) f.get(runtime);
        } catch (NoSuchFieldException ignored) {
            // JDK 9+ – the hooks are stored in java.lang.Shutdown.hooks
            Class<?> shutdownClass = Class.forName("java.lang.Shutdown");
            Field f = shutdownClass.getDeclaredField("hooks");
            f.setAccessible(true);
            return (Set<Thread>) f.get(null);   // static field, instance is null
        }
    }

    @Test
    public void testAddShutdownHook() throws Exception {
        // Arrange – a mock Runnable that we can verify later.
        Runnable mockHook = Mockito.mock(Runnable.class);

        // Capture the current set of shutdown hooks before we add ours.
        Set<Thread> beforeHooks = new HashSet<>(getShutdownHookSet());

        // Act – add the shutdown hook via the utility method.
        SystemUtilities.addShutdownHook(mockHook);

        // Capture the set after the addition and locate the newly added thread.
        Set<Thread> afterHooks = getShutdownHookSet();
        assertThat("A new shutdown hook should have been added",
                afterHooks.size(), is(beforeHooks.size() + 1));

        Thread newHookThread = afterHooks.stream()
                .filter(t -> !beforeHooks.contains(t))
                .findFirst()
                .orElseThrow(() -> new AssertionError("New shutdown hook thread not found"));

        // Simulate the JVM invoking the shutdown hook.
        newHookThread.run();

        // Assert – the mock Runnable's run method should have been called exactly once.
        Mockito.verify(mockHook, Mockito.times(1)).run();
    }
}
