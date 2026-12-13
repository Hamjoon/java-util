package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ClassUtilities#setUseUnsafe(boolean)}.
 */
public class ClassUtilities_setUseUnsafe_19_SBUTest {

    @Test
    public void testSetUseUnsafe() throws Exception {
        // -----------------------------------------------------------------
        // Helper to read a private static field from ClassUtilities
        // -----------------------------------------------------------------
        java.util.function.Function<String, Object> getStatic = name -> {
            try {
                Field f = ClassUtilities.class.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(null);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };

        // -----------------------------------------------------------------
        // Helper to write a private static field in ClassUtilities
        // -----------------------------------------------------------------
        java.util.function.BiConsumer<String, Object> setStatic = (name, value) -> {
            try {
                Field f = ClassUtilities.class.getDeclaredField(name);
                f.setAccessible(true);
                f.set(null, value);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };

        // -----------------------------------------------------------------
        // Ensure a clean start: unsafe disabled and no Unsafe instance
        // -----------------------------------------------------------------
        setStatic.accept("useUnsafe", false);
        setStatic.accept("unsafe", null);
        assertFalse("useUnsafe should start as false", (Boolean) getStatic.apply("useUnsafe"));
        assertNull("unsafe should start as null", getStatic.apply("unsafe"));

        // -----------------------------------------------------------------
        // Enable unsafe usage
        // -----------------------------------------------------------------
        ClassUtilities.setUseUnsafe(true);
        Boolean afterEnable = (Boolean) getStatic.apply("useUnsafe");
        Object unsafeInstance = getStatic.apply("unsafe");

        // If the Unsafe constructor succeeded we expect useUnsafe == true and a non‑null instance.
        // If it failed (e.g., due to an InvocationTargetException) the method resets useUnsafe to false.
        if (unsafeInstance != null) {
            assertTrue("useUnsafe should be true when Unsafe instance is created", afterEnable);
        } else {
            assertFalse("useUnsafe should be false when Unsafe instance creation fails", afterEnable);
        }

        // -----------------------------------------------------------------
        // Disable unsafe usage again
        // -----------------------------------------------------------------
        // Capture the current unsafe field value before disabling so we can verify
        // whether setUseUnsafe(false) clears it or leaves it untouched.
        Object unsafeBeforeDisable = getStatic.apply("unsafe");

        ClassUtilities.setUseUnsafe(false);
        assertFalse("useUnsafe should be false after disabling", (Boolean) getStatic.apply("useUnsafe"));

        // The current implementation does **not** clear the Unsafe instance when disabling.
        // Therefore we assert that the field value remains unchanged (either null or the same instance).
        Object unsafeAfterDisable = getStatic.apply("unsafe");
        assertSame("unsafe field should retain its previous value after disabling", unsafeBeforeDisable, unsafeAfterDisable);
    }
}
