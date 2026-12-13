package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.HashSet;
import java.util.concurrent.atomic.AtomicBoolean;
import java.lang.reflect.Field;

public class SystemUtilities_addShutdownHook_13_SBUTest {

    @Test
    public void testAddShutdownHook() throws Exception {
        // Arrange: a flag that the hook will set
        AtomicBoolean hookExecuted = new AtomicBoolean(false);
        Runnable hook = () -> hookExecuted.set(true);

        // Get the Runtime instance and capture existing shutdown hooks
        Runtime runtime = Runtime.getRuntime();
        Field hooksField = Runtime.class.getDeclaredField("shutdownHooks");
        hooksField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Thread> before = new HashSet<>((Set<Thread>) hooksField.get(runtime));

        // Act: add our shutdown hook
        SystemUtilities.addShutdownHook(hook);

        // Capture the set after adding the hook
        @SuppressWarnings("unchecked")
        Set<Thread> after = (Set<Thread>) hooksField.get(runtime);

        // Determine the newly added thread
        after.removeAll(before);
        assertEquals("Exactly one new shutdown hook should be added", 1, after.size());
        Thread addedThread = after.iterator().next();

        // Simulate JVM shutdown by invoking the thread's run method directly
        addedThread.run();

        // Assert: the hook should have been executed
        assertTrue("The shutdown hook runnable must have been executed", hookExecuted.get());
    }
}
