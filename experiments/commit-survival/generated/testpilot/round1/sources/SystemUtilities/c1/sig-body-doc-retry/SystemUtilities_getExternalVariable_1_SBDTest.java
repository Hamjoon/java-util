package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link SystemUtilities#getExternalVariable(String)}.
 */
public class SystemUtilities_getExternalVariable_1_SBDTest {

    @Test
    public void testGetExternalVariable() throws Exception {
        final String key = "TEST_VAR_123";

        // Clean any previous state
        System.clearProperty(key);
        setEnv(key, null);

        // 1) System property is present – it should win over the environment variable
        System.setProperty(key, "propValue");
        setEnv(key, "envValue");
        assertEquals("propValue", SystemUtilities.getExternalVariable(key));

        // 2) System property cleared – the environment variable should be returned
        System.clearProperty(key);
        assertEquals("envValue", SystemUtilities.getExternalVariable(key));

        // 3) Neither property nor environment variable – should return null
        setEnv(key, null);
        assertNull(SystemUtilities.getExternalVariable(key));
    }

    /**
     * Sets or removes an environment variable for the current JVM using {@link sun.misc.Unsafe}
     * to bypass the module encapsulation that prevents reflective access to the internal
     * {@code Collections$UnmodifiableMap} implementation used by {@link System#getenv()}.
     *
     * @param key   the environment variable name
     * @param value the value to set, or {@code null} to remove the variable
     */
    @SuppressWarnings("unchecked")
    private static void setEnv(String key, String value) throws Exception {
        // Obtain the Unsafe instance (theUnsafe is a private static final field)
        Field unsafeField = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe");
        unsafeField.setAccessible(true);
        final sun.misc.Unsafe unsafe = (sun.misc.Unsafe) unsafeField.get(null);

        // The map returned by System.getenv() is an unmodifiable wrapper.
        // Its concrete class is java.util.Collections$UnmodifiableMap which holds the
        // real mutable map in a private field named "m".
        Map<String, String> env = System.getenv();
        Class<?> unmodifiableMapClass = env.getClass();

        // Try to locate the "m" field (the underlying mutable map)
        Field mField;
        try {
            mField = unmodifiableMapClass.getDeclaredField("m");
        } catch (NoSuchFieldException e) {
            // On some JDKs the field name is different (e.g., "map").
            // Fall back to the known ProcessEnvironment fields.
            modifyProcessEnvironment(key, value);
            return;
        }

        // Use Unsafe to get the underlying mutable map without triggering
        // IllegalAccessException or InaccessibleObjectException.
        long offset = unsafe.objectFieldOffset(mField);
        Map<String, String> mutableEnv = (Map<String, String>) unsafe.getObject(env, offset);

        if (value == null) {
            mutableEnv.remove(key);
        } else {
            mutableEnv.put(key, value);
        }
    }

    /**
     * Fallback for JDKs where the unmodifiable map does not expose a field named "m".
     * Directly modifies the internal maps held by {@code java.lang.ProcessEnvironment}.
     */
    @SuppressWarnings("unchecked")
    private static void modifyProcessEnvironment(String key, String value) throws Exception {
        // java.lang.ProcessEnvironment holds two static maps:
        //   theEnvironment               – case‑sensitive (Unix)
        //   theCaseInsensitiveEnvironment – case‑insensitive (Windows)
        Class<?> pe = Class.forName("java.lang.ProcessEnvironment");

        // theEnvironment
        try {
            Field envField = pe.getDeclaredField("theEnvironment");
            envField.setAccessible(true);
            Map<String, String> env = (Map<String, String>) envField.get(null);
            if (value == null) {
                env.remove(key);
            } else {
                env.put(key, value);
            }
        } catch (NoSuchFieldException ignored) {
            // ignore – not present on all JDKs
        }

        // theCaseInsensitiveEnvironment (Windows)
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
            // ignore – not present on all JDKs
        }
    }
}
