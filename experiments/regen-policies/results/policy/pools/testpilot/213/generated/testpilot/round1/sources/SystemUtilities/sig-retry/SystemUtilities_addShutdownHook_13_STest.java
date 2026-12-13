package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

/**
 * Tests for {@link SystemUtilities#addShutdownHook(Runnable)}.
 *
 * The original test accessed {@code java.lang.ApplicationShutdownHooks.hooks} via reflection,
 * which fails on JDK 9+ because the {@code java.base} module does not open the {@code java.lang}
 * package to unnamed modules.  This fixed version avoids that problem by using {@code sun.misc.Unsafe}
 * to read the private {@code Thread.target} field, which is allowed even when the module is not opened.
 */
public class SystemUtilities_addShutdownHook_13_STest {

    @Test
    public void testAddShutdownHook() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – a flag that will be set when the hook runs
        // -----------------------------------------------------------------
        final AtomicBoolean ran = new AtomicBoolean(false);
        Runnable hook = () -> ran.set(true);

        // -----------------------------------------------------------------
        // Act – register the hook
        // -----------------------------------------------------------------
        SystemUtilities.addShutdownHook(hook);

        // -----------------------------------------------------------------
        // Obtain an instance of sun.misc.Unsafe (allowed even without module opens)
        // -----------------------------------------------------------------
        Field unsafeField = Class.forName("sun.misc.Unsafe")
                                 .getDeclaredField("theUnsafe");
        unsafeField.setAccessible(true);
        final sun.misc.Unsafe unsafe = (sun.misc.Unsafe) unsafeField.get(null);

        // -----------------------------------------------------------------
        // Determine the offset of the private Thread.target field
        // -----------------------------------------------------------------
        Field targetField = Thread.class.getDeclaredField("target");
        final long targetOffset = unsafe.objectFieldOffset(targetField);

        // -----------------------------------------------------------------
        // Scan all live threads for the one whose target is our hook
        // -----------------------------------------------------------------
        Thread targetThread = null;
        for (Thread t : Thread.getAllStackTraces().keySet()) {
            // Only consider threads that have not yet been started (shutdown hooks are idle)
            if (t.getState() != Thread.State.NEW) {
                continue;
            }
            Object target = unsafe.getObject(t, targetOffset);
            if (target == hook) {
                targetThread = t;
                break;
            }
        }

        assertNotNull("The shutdown hook thread should be present in the JVM hook set", targetThread);

        // -----------------------------------------------------------------
        // Simulate JVM shutdown by starting the hook thread manually
        // -----------------------------------------------------------------
        targetThread.start();
        targetThread.join();

        // -----------------------------------------------------------------
        // Assert – the Runnable was executed
        // -----------------------------------------------------------------
        assertTrue("The shutdown hook Runnable should have been executed", ran.get());
    }
}
