package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code maskNullKey(K)} method of {@link ConcurrentNavigableMapNullSafe}.
 * The method should return a special sentinel object when the supplied key is {@code null},
 * and return the key itself for non‑null values.
 */
public class ConcurrentNavigableMapNullSafe_maskNullKey_1_STest {

    @Test
    public void testMaskNullKey() throws Exception {
        // Create an instance of the class (raw type is sufficient for the test)
        ConcurrentNavigableMapNullSafe map = new ConcurrentNavigableMapNullSafe();

        // Obtain the protected method via reflection
        Method maskNullKey = ConcurrentNavigableMapNullSafe.class
                .getDeclaredMethod("maskNullKey", Object.class);
        maskNullKey.setAccessible(true);

        // Invoke with a null key
        Object resultForNull = maskNullKey.invoke(map, new Object[]{null});

        // Invoke with a non‑null key
        String nonNullKey = "myKey";
        Object resultForNonNull = maskNullKey.invoke(map, nonNullKey);

        // Try to obtain the sentinel field (if it exists) to make a precise assertion
        Object sentinel = null;
        try {
            Field nullKeyField = ConcurrentNavigableMapNullSafe.class
                    .getDeclaredField("NULL_KEY");
            nullKeyField.setAccessible(true);
            sentinel = nullKeyField.get(null);
        } catch (NoSuchFieldException ignored) {
            // The implementation may not expose a sentinel field; fall back to generic checks.
        }

        // Assertions
        if (sentinel != null) {
            // Precise check against the known sentinel object
            assertSame("maskNullKey(null) should return the NULL_KEY sentinel", sentinel, resultForNull);
        } else {
            // At a minimum the result must be non‑null and different from the original key
            assertNotNull("maskNullKey(null) should not return null", resultForNull);
            assertNotEquals("maskNullKey(null) should not equal the original key", null, resultForNull);
        }

        // Non‑null key should be returned unchanged
        assertSame("maskNullKey(non‑null) should return the original key", nonNullKey, resultForNonNull);
    }
}
