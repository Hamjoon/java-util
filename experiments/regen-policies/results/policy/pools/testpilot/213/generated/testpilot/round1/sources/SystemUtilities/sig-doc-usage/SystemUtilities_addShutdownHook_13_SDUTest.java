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
 */
public class SystemUtilities_addShutdownHook_13_SDUTest {

    @Test
    public void testAddShutdownHook() throws Exception {
        // Arrange – create a mock Runnable that we can verify later.
        Runnable mockHook = Mockito.mock(Runnable.class);

        // Capture the current set of shutdown hooks before we add ours.
        Runtime runtime = Runtime.getRuntime();
        Field hooksField = Runtime.class.getDeclaredField("shutdownHooks");
        hooksField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Thread> beforeHooks = new HashSet<>((Set<Thread>) hooksField.get(runtime));

        // Act – add the shutdown hook via the utility method.
        SystemUtilities.addShutdownHook(mockHook);

        // Capture the set after the addition and locate the newly added thread.
        @SuppressWarnings("unchecked")
        Set<Thread> afterHooks = (Set<Thread>) hooksField.get(runtime);
        assertThat("A new shutdown hook should have been added", afterHooks.size(), is(beforeHooks.size() + 1));

        Thread newHookThread = afterHooks.stream()
                .filter(t -> !beforeHooks.contains(t))
                .findFirst()
                .orElseThrow(() -> new AssertionError("New shutdown hook thread not found"));

        // The thread should be alive (or at least not started yet) – we don't start it, we just invoke its run method.
        // This simulates the JVM invoking the shutdown hook.
        newHookThread.run();

        // Assert – the mock Runnable's run method should have been called exactly once.
        Mockito.verify(mockHook, Mockito.times(1)).run();
    }
}
