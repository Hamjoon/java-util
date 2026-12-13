package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link SystemUtilities#addShutdownHook(Runnable)}.
 */
public class SystemUtilities_addShutdownHook_12_SBDTest {

    @Test
    public void testAddShutdownHook() throws Exception {
        // Arrange – a flag that the hook will set
        final boolean[] hookRan = {false};
        Runnable hook = () -> hookRan[0] = true;

        // Act – add the shutdown hook using the utility method
        Thread hookThread = SystemUtilities.addShutdownHook(hook);
        assertNotNull("addShutdownHook should return the created Thread", hookThread);
        // The thread created for a shutdown hook is a daemon and is not started yet
        assertTrue("Shutdown hook thread should be a daemon", hookThread.isDaemon());

        // Simulate JVM shutdown by invoking the thread's run method directly
        hookThread.run();

        // Assert – the hook's runnable was executed
        assertTrue("The shutdown hook runnable should have been executed", hookRan[0]);

        // Clean‑up – remove the hook so it does not affect other tests
        Runtime.getRuntime().removeShutdownHook(hookThread);
    }
}
