package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link SystemUtilities#addShutdownHook(Runnable)}.
 */
public class SystemUtilities_addShutdownHook_12_SDUTest {

    @Test
    public void testAddShutdownHook() throws Exception {
        // Arrange – a flag that will be set by the shutdown hook
        AtomicBoolean hookExecuted = new AtomicBoolean(false);
        Runnable hook = () -> hookExecuted.set(true);

        // Act – register the hook
        SystemUtilities.addShutdownHook(hook);

        // Retrieve the Runtime's internal shutdown‑hook collection via reflection.
        // The field name changed between JDK versions:
        //   * JDK 8  : "hooks"  (Map<Thread, Thread>)
        //   * JDK 9+ : "shutdownHooks" (Map<Thread, Thread>)
        Runtime runtime = Runtime.getRuntime();
        Field hooksField;
        try {
            hooksField = Runtime.class.getDeclaredField("hooks");
        } catch (NoSuchFieldException e) {
            // JDK 9+ uses a different name
            hooksField = Runtime.class.getDeclaredField("shutdownHooks");
        }
        hooksField.setAccessible(true);

        // The field is a Map<Thread, Thread> where the key and value are the same Thread instance.
        @SuppressWarnings("unchecked")
        Map<Thread, Thread> hookMap = (Map<Thread, Thread>) hooksField.get(runtime);
        Collection<Thread> hookThreads = hookMap.values();

        // Simulate JVM shutdown by invoking each registered hook's run() method.
        // The hook we added will be among them.
        for (Thread t : hookThreads) {
            if (t != null) {
                t.run();   // runs the hook in the current thread (no side‑effects)
            }
        }

        // Assert – our hook must have been executed.
        assertTrue("The shutdown hook should have been executed", hookExecuted.get());
    }
}
