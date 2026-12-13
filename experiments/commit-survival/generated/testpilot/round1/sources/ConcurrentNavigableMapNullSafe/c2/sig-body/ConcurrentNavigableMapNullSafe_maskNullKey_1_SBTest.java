package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class ConcurrentNavigableMapNullSafe_maskNullKey_1_SBTest {

    @Test
    public void testMaskNullKey() throws Exception {
        // Create an instance of the class under test (it has a public no‑arg constructor)
        ConcurrentNavigableMapNullSafe<Object, Object> map = new ConcurrentNavigableMapNullSafe<>();

        // Obtain the protected method maskNullKey via reflection
        Method maskMethod = ConcurrentNavigableMapNullSafe.class
                .getDeclaredMethod("maskNullKey", Object.class);
        maskMethod.setAccessible(true);

        // Obtain the sentinel object used for null keys
        Field sentinelField = ConcurrentNavigableMapNullSafe.class
                .getDeclaredField("NULL_KEY_SENTINEL");
        sentinelField.setAccessible(true);
        Object sentinel = sentinelField.get(null); // static field

        // 1. When the key is null the method must return the sentinel
        Object resultForNull = maskMethod.invoke(map, new Object[]{null});
        assertSame("maskNullKey(null) should return the NULL_KEY_SENTINEL", sentinel, resultForNull);

        // 2. When the key is non‑null the method must return the key itself
        String nonNullKey = "someKey";
        Object resultForKey = maskMethod.invoke(map, nonNullKey);
        assertSame("maskNullKey(non‑null) should return the original key", nonNullKey, resultForKey);
        assertNotSame("Result for non‑null key must not be the sentinel", sentinel, resultForKey);
    }
}
