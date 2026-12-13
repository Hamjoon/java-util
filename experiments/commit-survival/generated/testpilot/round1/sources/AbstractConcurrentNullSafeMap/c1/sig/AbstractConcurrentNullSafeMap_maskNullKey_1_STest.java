package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_maskNullKey_1_STest {

    @Test
    public void testMaskNullKey() throws Exception {
        // Create a mock of the abstract class that calls real methods where possible.
        @SuppressWarnings("unchecked")
        AbstractConcurrentNullSafeMap<Object, Object> map =
                (AbstractConcurrentNullSafeMap<Object, Object>) Mockito.mock(
                        AbstractConcurrentNullSafeMap.class,
                        Mockito.CALLS_REAL_METHODS);

        // Obtain the protected method via reflection.
        Method maskNullKeyMethod = AbstractConcurrentNullSafeMap.class
                .getDeclaredMethod("maskNullKey", Object.class);
        maskNullKeyMethod.setAccessible(true);

        // 1. Mask a null key – should return a non‑null sentinel object.
        Object maskedNull = maskNullKeyMethod.invoke(map, (Object) null);
        assertNotNull("maskNullKey(null) should not return null", maskedNull);

        // 2. Mask a non‑null key – should return the same key instance.
        String originalKey = "myKey";
        Object maskedNonNull = maskNullKeyMethod.invoke(map, originalKey);
        assertSame("maskNullKey(non‑null) should return the original key", originalKey, maskedNonNull);

        // 3. Re‑masking null should return the same sentinel (idempotent).
        Object maskedNullAgain = maskNullKeyMethod.invoke(map, (Object) null);
        assertSame("maskNullKey(null) should be idempotent", maskedNull, maskedNullAgain);

        // 4. (Optional) Verify that the sentinel is the internal NULL_KEY constant, if present.
        // This step is defensive – if the field does not exist the test still passes.
        try {
            Field nullKeyField = AbstractConcurrentNullSafeMap.class.getDeclaredField("NULL_KEY");
            nullKeyField.setAccessible(true);
            Object internalSentinel = nullKeyField.get(null);
            assertSame("Sentinel returned by maskNullKey should be the internal NULL_KEY constant",
                    internalSentinel, maskedNull);
        } catch (NoSuchFieldException ignored) {
            // The implementation may not expose a NULL_KEY field; the earlier assertions are sufficient.
        }
    }
}
