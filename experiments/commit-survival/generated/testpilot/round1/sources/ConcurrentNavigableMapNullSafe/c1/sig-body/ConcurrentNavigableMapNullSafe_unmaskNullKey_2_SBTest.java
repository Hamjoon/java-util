package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code unmaskNullKey(Object)} method of
 * {@link ConcurrentNavigableMapNullSafe}. The method is accessed via reflection
 * because it is not public.
 */
public class ConcurrentNavigableMapNullSafe_unmaskNullKey_2_SBTest {

    @Test
    public void testUnmaskNullKey() throws Exception {
        // Create a concrete instance of the class (it is not abstract in the library)
        ConcurrentNavigableMapNullSafe<Object, Object> mapInstance =
                new ConcurrentNavigableMapNullSafe<Object, Object>() {};

        // Obtain the protected method via reflection
        Method unmaskMethod = ConcurrentNavigableMapNullSafe.class
                .getDeclaredMethod("unmaskNullKey", Object.class);
        unmaskMethod.setAccessible(true);

        // Obtain the sentinel object used to represent a null key
        Field sentinelField = ConcurrentNavigableMapNullSafe.class
                .getDeclaredField("NULL_KEY_SENTINEL");
        sentinelField.setAccessible(true);
        Object nullKeySentinel = sentinelField.get(null);

        // 1. When the masked key is the sentinel, the method must return null
        Object resultForSentinel = unmaskMethod.invoke(mapInstance, nullKeySentinel);
        assertNull("unmaskNullKey should return null when given the sentinel", resultForSentinel);

        // 2. When the masked key is any other object, it should be returned unchanged
        String ordinaryKey = "ordinary-key";
        Object resultForOrdinary = unmaskMethod.invoke(mapInstance, ordinaryKey);
        assertSame("unmaskNullKey should return the original key when it is not the sentinel",
                ordinaryKey, resultForOrdinary);

        // 3. Verify that a different object that is equal to the sentinel (if possible) also yields null.
        // This is defensive – most implementations use a unique sentinel, but the contract uses equals().
        // We create a wrapper that delegates equals to the sentinel.
        Object equalToSentinel = new Object() {
            @Override
            public boolean equals(Object o) {
                return nullKeySentinel.equals(o);
            }
        };
        Object resultForEqual = unmaskMethod.invoke(mapInstance, equalToSentinel);
        assertNull("unmaskNullKey should return null when the masked key equals the sentinel", resultForEqual);
    }
}
