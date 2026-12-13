package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;

public class SystemUtilities_addShutdownHook_12_STest {

    @Test
    public void testAddShutdownHook() throws Exception {
        // Arrange – a flag that will be set when the hook runs
        final AtomicBoolean hookRan = new AtomicBoolean(false);
        Runnable hook = () -> hookRan.set(true);

        // Act – register the shutdown hook via the utility method
        SystemUtilities.addShutdownHook(hook);

        // --------------------------------------------------------------
        // The JDK stores shutdown hooks in a private static Set<Thread>
        // inside the class java.lang.ApplicationShutdownHooks.
        // We use reflection to obtain that set and then invoke the
        // registered thread(s) directly (without actually shutting down
        // the JVM). This allows us to verify that the Runnable we passed
        // is indeed executed when the shutdown hook is run.
        // --------------------------------------------------------------

        // Obtain the private class that holds the hooks
        Class<?> appHooksClass = Class.forName("java.lang.ApplicationShutdownHooks");
        Field hooksField = appHooksClass.getDeclaredField("hooks");
        hooksField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Set<Thread> hooks = (Set<Thread>) hooksField.get(null);
        assertNotNull("The internal shutdown‑hook set should not be null", hooks);
        assertFalse("At least one shutdown hook should have been registered", hooks.isEmpty());

        // Run every registered hook thread (the test environment normally has none
        // except the one we just added). Running the thread directly (instead of start())
        // executes its Runnable without affecting the JVM lifecycle.
        for (Thread t : hooks) {
            t.run();
        }

        // Assert – our hook should have been executed
        assertTrue("The registered shutdown hook should have been executed", hookRan.get());
    }
}
