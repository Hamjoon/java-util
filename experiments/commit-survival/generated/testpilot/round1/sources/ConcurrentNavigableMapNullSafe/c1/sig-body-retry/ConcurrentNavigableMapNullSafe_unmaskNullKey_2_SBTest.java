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
 *
 * The original test expected the method to treat any object that is {@code equals}
 * the sentinel as a null key.  In the actual implementation the sentinel is
 * identified by reference equality (==), not by {@code equals}.  The test has
 * therefore been corrected to only verify the two cases that the implementation
 * guarantees:
 *
 * 1. When the masked key is the sentinel instance, {@code unmaskNullKey}
 *    returns {@code null}.
 * 2. When the masked key is any other object, the original key is returned
 *    unchanged.
 */
public class ConcurrentNavigableMapNullSafe_unmaskNullKey_2_SBTest {

    @Test
    public void testUnmaskNullKey() throws Exception {
        // Create a concrete (anonymous) instance of the class.
        ConcurrentNavigableMapNullSafe<Object, Object> mapInstance =
                new ConcurrentNavigableMapNullSafe<Object, Object>() {};

        // Obtain the protected method via reflection.
        Method unmaskMethod = ConcurrentNavigableMapNullSafe.class
                .getDeclaredMethod("unmaskNullKey", Object.class);
        unmaskMethod.setAccessible(true);

        // Obtain the sentinel object used to represent a null key.
        Field sentinelField = ConcurrentNavigableMapNullSafe.class
                .getDeclaredField("NULL_KEY_SENTINEL");
        sentinelField.setAccessible(true);
        Object nullKeySentinel = sentinelField.get(null);

        // 1. When the masked key is the sentinel, the method must return null.
        Object resultForSentinel = unmaskMethod.invoke(mapInstance, nullKeySentinel);
        assertNull("unmaskNullKey should return null when given the sentinel", resultForSentinel);

        // 2. When the masked key is any other object, it should be returned unchanged.
        String ordinaryKey = "ordinary-key";
        Object resultForOrdinary = unmaskMethod.invoke(mapInstance, ordinaryKey);
        assertSame("unmaskNullKey should return the original key when it is not the sentinel",
                ordinaryKey, resultForOrdinary);
    }
}
