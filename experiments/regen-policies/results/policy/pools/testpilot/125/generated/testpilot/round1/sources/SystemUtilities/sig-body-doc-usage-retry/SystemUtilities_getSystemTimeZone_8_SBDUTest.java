package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.TimeZone;

/**
 * Tests for {@link SystemUtilities#getSystemTimeZone()}.
 * The test manipulates the process environment variable {@code TZ}
 * via {@code sun.misc.Unsafe} to verify both code paths:
 * <ul>
 *   <li>When {@code TZ} is set, the returned {@link TimeZone} should correspond to that value.</li>
 *   <li>When {@code TZ} is absent, the returned {@link TimeZone} should be the JVM default.</li>
 * </ul>
 */
public class SystemUtilities_getSystemTimeZone_8_SBDUTest {

    // -----------------------------------------------------------------
    // Unsafe helper – allows us to modify the unmodifiable map returned by
    // System.getenv() without needing to open java.base modules.
    // -----------------------------------------------------------------
    private static final sun.misc.Unsafe UNSAFE;

    static {
        try {
            Field f = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
            f.setAccessible(true);
            UNSAFE = (sun.misc.Unsafe) f.get(null);
        } catch (Exception e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    @Test
    public void testGetSystemTimeZone() throws Exception {
        // Preserve original TZ value so we can restore it after the test.
        String originalTz = System.getenv("TZ");

        try {
            // -------------------------------------------------------------
            // 1) Verify behavior when TZ environment variable is set.
            // -------------------------------------------------------------
            setEnv("TZ", "UTC");

            TimeZone tzFromMethod = SystemUtilities.getSystemTimeZone();
            TimeZone expectedTz = TimeZone.getTimeZone("UTC");

            // TimeZone#getID may return a normalized ID (e.g., "UTC" or "GMT").
            // Compare IDs to ensure they represent the same zone.
            assertEquals(
                    "When TZ is set, the returned TimeZone should match the TZ value.",
                    expectedTz.getID(),
                    tzFromMethod.getID()
            );

            // -------------------------------------------------------------
            // 2) Verify behavior when TZ environment variable is absent.
            // -------------------------------------------------------------
            setEnv("TZ", null);

            TimeZone tzWhenMissing = SystemUtilities.getSystemTimeZone();
            TimeZone defaultTz = TimeZone.getDefault();

            assertEquals(
                    "When TZ is not set, the returned TimeZone should be the JVM default.",
                    defaultTz.getID(),
                    tzWhenMissing.getID()
            );
        } finally {
            // Restore the original TZ environment variable (or remove it if it was absent).
            setEnv("TZ", originalTz);
        }
    }

    /**
     * Modifies the process environment map using {@code sun.misc.Unsafe}.
     *
     * @param key   the environment variable name
     * @param value the value to set; if {@code null} the variable is removed
     */
    @SuppressWarnings("unchecked")
    private static void setEnv(String key, String value) throws Exception {
        // The map returned by System.getenv() is an unmodifiable view.
        // Its underlying modifiable map is stored in a private field named "m".
        Map<String, String> env = System.getenv();
        Class<?> envClass = env.getClass();

        // Obtain the "m" field (the backing map) via Unsafe.
        Field mField = envClass.getDeclaredField("m");
        long offset = UNSAFE.objectFieldOffset(mField);
        Object backingMap = UNSAFE.getObject(env, offset);

        Map<String, String> modifiableEnv = (Map<String, String>) backingMap;

        if (value == null) {
            modifiableEnv.remove(key);
        } else {
            modifiableEnv.put(key, value);
        }
    }
}
