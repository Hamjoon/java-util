package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SystemUtilities_isJavaVersionAtLeast_5_SBUTest {

    /**
     * Uses {@code sun.misc.Unsafe} to overwrite a static final field.
     *
     * @param field    the field to modify (must be static)
     * @param newValue the new value to write
     * @throws Exception if reflection fails
     */
    private static void setStaticFinalField(Field field, Object newValue) throws Exception {
        // Obtain the Unsafe instance
        Field unsafeField = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe");
        unsafeField.setAccessible(true);
        Object unsafe = unsafeField.get(null);

        // Compute the base object and offset for the static field
        MethodHandles.Lookup lookup = MethodHandles.privateLookupIn(Field.class, MethodHandles.lookup());
        MethodHandle staticFieldBase = lookup.findVirtual(Field.class, "staticFieldBase", MethodType.methodType(Object.class));
        MethodHandle staticFieldOffset = lookup.findVirtual(Field.class, "staticFieldOffset", MethodType.methodType(long.class));

        Object base = (Object) staticFieldBase.invoke(field);
        long offset = (long) staticFieldOffset.invoke(field);

        // Call Unsafe.putObjectVolatile to write the new value
        Method putObject = unsafe.getClass().getMethod("putObjectVolatile", Object.class, long.class, Object.class);
        putObject.invoke(unsafe, base, offset, newValue);
    }

    @Test
    public void testIsJavaVersionAtLeast() throws Exception {
        // Obtain the private static final field that holds the Java version string.
        Field versionField = SystemUtilities.class.getDeclaredField("JAVA_VERSION");
        versionField.setAccessible(true);

        // Preserve the original value to restore it after the test.
        String originalVersion = (String) versionField.get(null);

        try {
            // ---- Test case 1: modern version "17.0.1" ----
            setStaticFinalField(versionField, "17.0.1");
            assertTrue("17.0.1 should be at least 17.0", SystemUtilities.isJavaVersionAtLeast(17, 0));
            assertFalse("17.0.1 should not be at least 18.0", SystemUtilities.isJavaVersionAtLeast(18, 0));
            assertFalse("17.0.1 should not be at least 17.1", SystemUtilities.isJavaVersionAtLeast(17, 1));

            // ---- Test case 2: older version "1.8.0_271" ----
            setStaticFinalField(versionField, "1.8.0_271");
            assertTrue("1.8.0_271 should be at least 1.8", SystemUtilities.isJavaVersionAtLeast(1, 8));
            assertFalse("1.8.0_271 should not be at least 1.9", SystemUtilities.isJavaVersionAtLeast(1, 9));
            assertFalse("1.8.0_271 should not be at least 2.0", SystemUtilities.isJavaVersionAtLeast(2, 0));

            // ---- Test case 3: edge case "11" (no minor part) ----
            setStaticFinalField(versionField, "11");
            assertTrue("11 should be at least 11.0", SystemUtilities.isJavaVersionAtLeast(11, 0));
            assertFalse("11 should not be at least 11.1", SystemUtilities.isJavaVersionAtLeast(11, 1));
            assertFalse("11 should not be at least 12.0", SystemUtilities.isJavaVersionAtLeast(12, 0));

        } finally {
            // Restore the original Java version string so other tests are not affected.
            setStaticFinalField(versionField, originalVersion);
        }
    }
}
