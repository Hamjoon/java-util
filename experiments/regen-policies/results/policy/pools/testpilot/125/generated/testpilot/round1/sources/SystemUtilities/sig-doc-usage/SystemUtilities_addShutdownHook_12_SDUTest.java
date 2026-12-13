package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.lang.reflect.Field;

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

        // Retrieve the Runtime's internal shutdown‑hook array via reflection.
        // This is JVM‑specific but works on the standard HotSpot/OpenJDK runtime
        // used by the test harness.
        Runtime runtime = Runtime.getRuntime();
        Field hooksField = Runtime.class.getDeclaredField("hooks");
        hooksField.setAccessible(true);
        Thread[] hooks = (Thread[]) hooksField.get(runtime);

        // Simulate JVM shutdown by invoking each registered hook's run() method.
        // The hook we added will be among them.
        for (Thread t : hooks) {
            if (t != null) {
                t.run();   // runs the hook in the current thread (no side‑effects)
            }
        }

        // Assert – our hook must have been executed.
        assertTrue("The shutdown hook should have been executed", hookExecuted.get());
    }
}
