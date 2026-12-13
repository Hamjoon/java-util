package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;

import sun.misc.Unsafe;

/**
 * Fixed version of the original test. The failure was caused by the
 * Java module system preventing reflective access to the private static
 * {@code hooks} field inside {@code java.lang.ApplicationShutdownHooks}.
 * <p>
 * The fix uses {@code sun.misc.Unsafe} to read the value of the field
 * without needing to open the {@code java.lang} package. {@code Unsafe}
 * can access static fields directly via their memory offset, bypassing
 * the access checks that throw {@code InaccessibleObjectException}.
 * </p>
 */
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
        // We obtain that set using Unsafe (which bypasses module‑access
        // restrictions) and then invoke the registered thread(s) directly
        // (without actually shutting down the JVM). This allows us to verify
        // that the Runnable we passed is indeed executed when the shutdown
        // hook is run.
        // --------------------------------------------------------------

        // Obtain the private class that holds the hooks
        Class<?> appHooksClass = Class.forName("java.lang.ApplicationShutdownHooks");
        Field hooksField = appHooksClass.getDeclaredField("hooks"); // no setAccessible needed

        // Get an instance of Unsafe
        Unsafe unsafe = getUnsafe();

        // Read the static field value via Unsafe
        @SuppressWarnings("unchecked")
        Set<Thread> hooks = (Set<Thread>) unsafe.getObject(
                unsafe.staticFieldBase(hooksField),
                unsafe.staticFieldOffset(hooksField));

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

    /**
     * Retrieves the {@code sun.misc.Unsafe} instance via reflection.
     *
     * @return the Unsafe instance
     * @throws Exception if the field cannot be accessed
     */
    private static Unsafe getUnsafe() throws Exception {
        Field f = Unsafe.class.getDeclaredField("theUnsafe");
        f.setAccessible(true);
        return (Unsafe) f.get(null);
    }
}
