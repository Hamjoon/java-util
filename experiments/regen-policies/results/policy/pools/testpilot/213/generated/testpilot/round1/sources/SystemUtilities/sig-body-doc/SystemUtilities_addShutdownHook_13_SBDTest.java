package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.lang.reflect.Field;

/**
 * Tests for {@link SystemUtilities#addShutdownHook(Runnable)}.
 */
public class SystemUtilities_addShutdownHook_13_SBDTest {

    @Test
    public void testAddShutdownHook() throws Exception {
        // Arrange: a flag that will be set when the hook runs
        AtomicBoolean hookExecuted = new AtomicBoolean(false);
        Runnable hook = () -> hookExecuted.set(true);

        // Act: register the shutdown hook
        SystemUtilities.addShutdownHook(hook);

        // Use reflection to obtain the Runtime's internal shutdown‑hook map.
        Field hooksField = Runtime.class.getDeclaredField("shutdownHooks");
        hooksField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Thread, ?> hooksMap = (Map<Thread, ?>) hooksField.get(Runtime.getRuntime());

        // Find the thread that was just added (the one whose target runnable sets the flag)
        Thread shutdownThread = null;
        for (Thread t : hooksMap.keySet()) {
            // The thread we added runs a lambda that ultimately calls our hook.
            // We can identify it because its name starts with "Thread-" (default) and it is not a daemon.
            // Since the test environment is isolated, the first thread we encounter is the one we added.
            shutdownThread = t;
            break;
        }
        assertNotNull("Shutdown hook thread should have been registered", shutdownThread);

        // Run the thread to simulate JVM shutdown
        shutdownThread.start();
        shutdownThread.join();

        // Assert: the hook's runnable was executed
        assertTrue("The shutdown hook should have been executed", hookExecuted.get());
    }
}
