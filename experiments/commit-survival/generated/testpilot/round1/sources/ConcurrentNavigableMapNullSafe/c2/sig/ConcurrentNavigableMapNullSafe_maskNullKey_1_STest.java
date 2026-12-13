package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests the protected {@code maskNullKey(K)} method of {@link ConcurrentNavigableMapNullSafe}.
 * The method should replace a {@code null} key with the internal sentinel object
 * (named {@code NULL_KEY}) and return any non‑null key unchanged.
 */
public class ConcurrentNavigableMapNullSafe_maskNullKey_1_STest {

    @Test
    public void testMaskNullKey() throws Exception {
        // Create a real‑method‑calling mock of the abstract class.
        @SuppressWarnings("unchecked")
        ConcurrentNavigableMapNullSafe<String, Integer> map =
                (ConcurrentNavigableMapNullSafe<String, Integer>) Mockito.mock(
                        ConcurrentNavigableMapNullSafe.class,
                        Mockito.CALLS_REAL_METHODS);

        // Access the protected method via reflection.
        Method maskNullKey = ConcurrentNavigableMapNullSafe.class
                .getDeclaredMethod("maskNullKey", Object.class);
        maskNullKey.setAccessible(true);

        // Access the internal sentinel used for null keys.
        Field nullKeyField = ConcurrentNavigableMapNullSafe.class
                .getDeclaredField("NULL_KEY");
        nullKeyField.setAccessible(true);
        Object nullSentinel = nullKeyField.get(null);

        // 1. When the key is null, the sentinel should be returned.
        Object resultForNull = maskNullKey.invoke(map, (Object) null);
        assertSame("maskNullKey(null) should return the internal NULL_KEY sentinel",
                nullSentinel, resultForNull);

        // 2. When the key is non‑null, the same instance should be returned.
        String nonNullKey = "myKey";
        Object resultForNonNull = maskNullKey.invoke(map, nonNullKey);
        assertSame("maskNullKey(non‑null) should return the original key instance",
                nonNullKey, resultForNonNull);
    }
}
