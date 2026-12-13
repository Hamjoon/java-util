package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.TimeZone;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests for {@link SystemUtilities#getSystemTimeZone()}.
 *
 * This version avoids the {@code InaccessibleObjectException} that occurs when trying to
 * access the private {@code m} field of {@code java.util.Collections$UnmodifiableMap}
 * on Java 9+ modules.  Instead it mutates the internal mutable maps held by
 * {@code java.lang.ProcessEnvironment}, which are the actual backing stores for
 * {@code System.getenv()} on all supported JDKs.
 */
public class SystemUtilities_getSystemTimeZone_8_SBDTest {

    /**
     * Verifies that {@code getSystemTimeZone()} prefers the {@code TZ} environment variable
     * when it is present and falls back to {@code TimeZone.getDefault()} otherwise.
     */
    @Test
    public void testGetSystemTimeZone() throws Exception {
        // Preserve the original TZ value so we can restore it after the test.
        String originalTz = System.getenv("TZ");

        try {
            // -----------------------------------------------------------------
            // 1. When TZ is set, the method should return the corresponding zone.
            // -----------------------------------------------------------------
            setEnv("TZ", "UTC");
            TimeZone tzFromEnv = SystemUtilities.getSystemTimeZone();
            assertEquals("Expected the TZ environment variable to be honoured",
                         TimeZone.getTimeZone("UTC"), tzFromEnv);

            // -----------------------------------------------------------------
            // 2. When TZ is not set, the method should return the JVM default zone.
            // -----------------------------------------------------------------
            setEnv("TZ", null);
            TimeZone tzFromDefault = SystemUtilities.getSystemTimeZone();
            assertEquals("Expected fallback to TimeZone.getDefault() when TZ is absent",
                         TimeZone.getDefault(), tzFromDefault);
        } finally {
            // Restore the original environment (or clear it if it was originally absent).
            setEnv("TZ", originalTz);
        }
    }

    /**
     * Mutates the process environment map via reflection.
     *
     * <p>This implementation works on Java 8 through Java 21.  It first tries to
     * modify the internal mutable maps held by {@code java.lang.ProcessEnvironment}
     * (both the case‑insensitive map used on Windows and the normal map used on
     * other platforms).  Those maps back the unmodifiable map returned by
     * {@code System.getenv()}, so changes become visible to any subsequent
     * calls to {@code System.getenv()} without needing to touch the private
     * {@code m} field of {@code Collections$UnmodifiableMap}, which is blocked by
     * the module system.</p>
     *
     * @param key   the environment variable name
     * @param value the value to set, or {@code null} to remove the variable
     */
    @SuppressWarnings("unchecked")
    private static void setEnv(String key, String value) throws Exception {
        // -----------------------------------------------------------------
        // 1. Update the mutable maps inside ProcessEnvironment (JDK internal).
        // -----------------------------------------------------------------
        try {
            Class<?> pe = Class.forName("java.lang.ProcessEnvironment");

            // The normal (case‑sensitive) environment map.
            try {
                Field theEnvironment = pe.getDeclaredField("theEnvironment");
                theEnvironment.setAccessible(true);
                Map<String, String> env = (Map<String, String>) theEnvironment.get(null);
                if (value == null) {
                    env.remove(key);
                } else {
                    env.put(key, value);
                }
            } catch (NoSuchFieldException ignored) {
                // Some JDK builds (e.g., early JDK 9) do not expose this field.
            }

            // The case‑insensitive map used on Windows.
            try {
                Field ciEnvField = pe.getDeclaredField("theCaseInsensitiveEnvironment");
                ciEnvField.setAccessible(true);
                Map<String, String> ciEnv = (Map<String, String>) ciEnvField.get(null);
                if (value == null) {
                    ciEnv.remove(key);
                } else {
                    ciEnv.put(key, value);
                }
            } catch (NoSuchFieldException ignored) {
                // Not a Windows JDK or field not present – nothing more to do.
            }
        } catch (ClassNotFoundException e) {
            // Fallback for non‑standard JDKs – try to modify the map returned by System.getenv().
            // This path is only reached on very old JDKs where ProcessEnvironment does not exist.
            modifyUnmodifiableMap(key, value);
        }
    }

    /**
     * Fallback for very old JDKs where {@code ProcessEnvironment} is not present.
     * It accesses the private {@code m} field of the unmodifiable map returned by
     * {@code System.getenv()}.  This method is only used when the primary
     * {@code setEnv} logic cannot locate {@code ProcessEnvironment}.
     */
    @SuppressWarnings("unchecked")
    private static void modifyUnmodifiableMap(String key, String value) throws Exception {
        Map<String, String> env = System.getenv();
        Class<?> unmodifiableMapClass = env.getClass(); // java.util.Collections$UnmodifiableMap

        // The underlying mutable map is stored in a field named "m".
        Field m = unmodifiableMapClass.getDeclaredField("m");
        m.setAccessible(true);
        Map<String, String> mutable = (Map<String, String>) m.get(env);
        if (value == null) {
            mutable.remove(key);
        } else {
            mutable.put(key, value);
        }
    }
}
