package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;

public class SystemUtilities_addShutdownHook_12_SBTest {

    @Test
    public void testAddShutdownHook() throws Exception {
        // Capture the set of shutdown hooks that already exist (if any)
        Runtime runtime = Runtime.getRuntime();
        Field hooksField = Runtime.class.getDeclaredField("shutdownHooks");
        hooksField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Thread> before = new HashSet<>((Set<Thread>) hooksField.get(runtime));

        // The runnable we will register – it flips an AtomicBoolean when executed
        AtomicBoolean executed = new AtomicBoolean(false);
        Runnable hook = () -> executed.set(true);

        // Call the method under test
        SystemUtilities.addShutdownHook(hook);

        // Retrieve the set of hooks after registration and locate the newly added thread
        @SuppressWarnings("unchecked")
        Set<Thread> after = (Set<Thread>) hooksField.get(runtime);
        after.removeAll(before);                     // keep only the newly added hook(s)
        assertEquals("Exactly one new shutdown hook should be added", 1, after.size());

        Thread hookThread = after.iterator().next();

        // Simulate JVM shutdown by starting the hook thread manually
        hookThread.start();
        hookThread.join(1000); // wait a reasonable time for it to finish

        // Verify that the runnable was indeed executed
        assertTrue("The shutdown hook runnable should have been executed", executed.get());
    }
}
