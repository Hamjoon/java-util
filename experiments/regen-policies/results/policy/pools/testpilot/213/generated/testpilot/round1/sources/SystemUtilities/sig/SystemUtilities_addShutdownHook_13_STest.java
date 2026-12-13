package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.lang.reflect.Field;

/**
 * Tests for {@link SystemUtilities#addShutdownHook(Runnable)}.
 */
public class SystemUtilities_addShutdownHook_13_STest {

    @Test
    public void testAddShutdownHook() throws Exception {
        // Arrange – a flag that will be set when the hook runs
        final AtomicBoolean ran = new AtomicBoolean(false);
        Runnable hook = () -> ran.set(true);

        // Act – register the hook
        SystemUtilities.addShutdownHook(hook);

        // Use reflection to obtain the JVM's internal shutdown‑hook set
        Class<?> appHooksClass = Class.forName("java.lang.ApplicationShutdownHooks");
        Field hooksField = appHooksClass.getDeclaredField("hooks");
        hooksField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Thread> hooks = (Set<Thread>) hooksField.get(null);

        // Find the thread that wraps our Runnable
        Thread targetThread = null;
        for (Thread t : hooks) {
            // Thread stores the Runnable in a private field named "target"
            Field targetField = Thread.class.getDeclaredField("target");
            targetField.setAccessible(true);
            Object target = targetField.get(t);
            if (target == hook) {
                targetThread = t;
                break;
            }
        }

        assertNotNull("The shutdown hook thread should be present in the JVM hook set", targetThread);

        // Simulate JVM shutdown by starting the hook thread manually
        targetThread.start();
        targetThread.join();

        // Assert – the Runnable was executed
        assertTrue("The shutdown hook Runnable should have been executed", ran.get());
    }
}
