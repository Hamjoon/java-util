package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class ConcurrentNavigableMapNullSafe_unmaskNullKey_2_SBTest {

    @Test
    public void testUnmaskNullKey() throws Exception {
        // Create a concrete instance of the (possibly abstract) class via an anonymous subclass
        ConcurrentNavigableMapNullSafe<Object, Object> mapInstance =
                new ConcurrentNavigableMapNullSafe<Object, Object>() {};

        // Obtain the sentinel object used to represent a null key
        Field sentinelField = ConcurrentNavigableMapNullSafe.class.getDeclaredField("NULL_KEY_SENTINEL");
        sentinelField.setAccessible(true);
        Object nullKeySentinel = sentinelField.get(null);

        // Obtain the protected method we want to test
        Method unmaskMethod = ConcurrentNavigableMapNullSafe.class
                .getDeclaredMethod("unmaskNullKey", Object.class);
        unmaskMethod.setAccessible(true);

        // 1. When the masked key is the sentinel, the method should return null
        Object resultForSentinel = unmaskMethod.invoke(mapInstance, nullKeySentinel);
        assertNull("unmaskNullKey should return null for the sentinel value", resultForSentinel);

        // 2. When the masked key is a regular (non‑null) key, it should be returned unchanged
        String regularKey = "regularKey";
        Object resultForRegular = unmaskMethod.invoke(mapInstance, regularKey);
        assertSame("unmaskNullKey should return the original key when it is not the sentinel",
                regularKey, resultForRegular);

        // 3. Verify with a different type (e.g., Integer) to ensure generic casting works
        Integer intKey = 42;
        Object resultForInt = unmaskMethod.invoke(mapInstance, intKey);
        assertSame("unmaskNullKey should correctly handle non‑String keys", intKey, resultForInt);
    }
}
