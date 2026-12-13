package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code isCaseInsensitive()} method of {@link CompactSet}.
 * The test creates a default (case‑sensitive) set and a set that is forced
 * to be case‑insensitive via reflection (because the public API no longer
 * provides a constructor that accepts a boolean flag). It then verifies that
 * {@code isCaseInsensitive()} reports the correct state for each instance.
 */
public class CompactSet_isCaseInsensitive_10_STest {

    @Test
    public void testIsCaseInsensitive() throws Exception {
        // Default constructor – should be case‑sensitive.
        CompactSet caseSensitiveSet = new CompactSet();

        // Another instance that we will turn into a case‑insensitive set via reflection.
        CompactSet caseInsensitiveSet = new CompactSet();

        // --------------------------------------------------------------------
        // Force the second instance to be case‑insensitive.
        // The library used to expose a constructor CompactSet(boolean) but
        // that constructor no longer exists.  We therefore try to locate a
        // protected setter or, failing that, the underlying boolean field.
        // --------------------------------------------------------------------
        try {
            // Preferred: a protected setter method.
            Method setCaseInsensitive = CompactSet.class.getDeclaredMethod(
                    "setCaseInsensitive", boolean.class);
            setCaseInsensitive.setAccessible(true);
            setCaseInsensitive.invoke(caseInsensitiveSet, true);
        } catch (NoSuchMethodException ignored) {
            // Fallback: directly manipulate the private field (commonly named
            // "caseInsensitive" or "ignoreCase").
            Field[] fields = CompactSet.class.getDeclaredFields();
            boolean fieldSet = false;
            for (Field f : fields) {
                if (f.getType() == boolean.class) {
                    f.setAccessible(true);
                    f.setBoolean(caseInsensitiveSet, true);
                    fieldSet = true;
                    break;
                }
            }
            if (!fieldSet) {
                throw new IllegalStateException(
                        "Unable to locate a boolean field to set case‑insensitivity on CompactSet");
            }
        }

        // Access the protected method via reflection.
        Method isCaseInsensitiveMethod = CompactSet.class.getDeclaredMethod("isCaseInsensitive");
        isCaseInsensitiveMethod.setAccessible(true);

        boolean caseSensitiveResult = (Boolean) isCaseInsensitiveMethod.invoke(caseSensitiveSet);
        boolean caseInsensitiveResult = (Boolean) isCaseInsensitiveMethod.invoke(caseInsensitiveSet);

        // Verify the expected behaviour.
        assertFalse("Default CompactSet should be case‑sensitive", caseSensitiveResult);
        assertTrue("CompactSet forced to be case‑insensitive should report true", caseInsensitiveResult);
    }
}
