package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.TimeZone;

/**
 * Tests for {@link SystemUtilities#getSystemTimeZone()}.
 * <p>
 * The test manipulates the process environment map via {@code sun.misc.Unsafe}
 * to avoid the {@code InaccessibleObjectException} that occurs when trying to
 * use {@code setAccessible(true)} on JDK‑9+ modules.
 * </p>
 */
public class SystemUtilities_getSystemTimeZone_9_SBTest {

    // -----------------------------------------------------------------
    // Unsafe helper – obtains the singleton instance of sun.misc.Unsafe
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
        // Preserve the original TZ value (may be null)
        String originalTz = System.getenv("TZ");

        // -------------------------------------------------------------
        // 1) When TZ is set, the method must return the corresponding zone.
        // -------------------------------------------------------------
        setEnv("TZ", "UTC");
        TimeZone tzFromMethod = SystemUtilities.getSystemTimeZone();
        TimeZone expected = TimeZone.getTimeZone("UTC");
        assert expected != null;
        assert expected.getID().equals(tzFromMethod.getID()) :
                "When TZ=UTC the returned zone should be UTC";

        // -------------------------------------------------------------
        // 2) When TZ is not set, the method must fall back to the default zone.
        // -------------------------------------------------------------
        setEnv("TZ", null);
        TimeZone tzFromMethod2 = SystemUtilities.getSystemTimeZone();
        TimeZone defaultTz = TimeZone.getDefault();
        assert defaultTz != null;
        assert defaultTz.getID().equals(tzFromMethod2.getID()) :
                "When TZ is unset the returned zone should be the default";

        // -------------------------------------------------------------
        // Restore original environment to avoid side‑effects for other tests.
        // -------------------------------------------------------------
        setEnv("TZ", originalTz);
    }

    /**
     * Sets or removes an environment variable for the current JVM.
     * This implementation uses {@code sun.misc.Unsafe} to obtain a reference
     * to the underlying mutable map inside the unmodifiable map returned by
     * {@code System.getenv()}.
     *
     * @param key   the environment variable name
     * @param value the value to set, or {@code null} to remove the variable
     */
    @SuppressWarnings("unchecked")
    private static void setEnv(String key, String value) throws Exception {
        // The map returned by System.getenv() is an unmodifiable wrapper.
        Map<String, String> env = System.getenv();
        Class<?> envClass = env.getClass();

        // -----------------------------------------------------------------
        // Try the "m" field used by java.util.Collections$UnmodifiableMap.
        // -----------------------------------------------------------------
        try {
            Field mField = envClass.getDeclaredField("m");
            // Use Unsafe to read the value of the private final field without
            // triggering module encapsulation checks.
            long offset = UNSAFE.objectFieldOffset(mField);
            Object mutable = UNSAFE.getObject(env, offset);
            Map<String, String> mutableMap = (Map<String, String>) mutable;
            if (value == null) {
                mutableMap.remove(key);
            } else {
                mutableMap.put(key, value);
            }
            return;
        } catch (NoSuchFieldException ignored) {
            // Fall back to the ProcessEnvironment approach for older JDKs.
        }

        // -----------------------------------------------------------------
        // JDK internal class that holds the real environment map.
        // -----------------------------------------------------------------
        Class<?> pe = Class.forName("java.lang.ProcessEnvironment");

        // theEnvironment – case‑sensitive map (Linux/macOS)
        try {
            Field theEnvironment = pe.getDeclaredField("theEnvironment");
            long offset = UNSAFE.objectFieldOffset(theEnvironment);
            Map<String, String> envMap = (Map<String, String>) UNSAFE.getObject(null, offset);
            if (value == null) {
                envMap.remove(key);
            } else {
                envMap.put(key, value);
            }
        } catch (NoSuchFieldException ignored) {
            // No such field – continue to the case‑insensitive map.
        }

        // theCaseInsensitiveEnvironment – used on Windows
        try {
            Field ciEnv = pe.getDeclaredField("theCaseInsensitiveEnvironment");
            long offset = UNSAFE.objectFieldOffset(ciEnv);
            Map<String, String> ciMap = (Map<String, String>) UNSAFE.getObject(null, offset);
            if (value == null) {
                ciMap.remove(key);
            } else {
                ciMap.put(key, value);
            }
        } catch (NoSuchFieldException ignored) {
            // If both attempts fail, we cannot modify the environment;
            // the test will still run but may not reflect the intended state.
        }
    }
}
