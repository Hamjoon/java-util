package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_maskNullKey_1_SBTest {

    @Test
    public void testMaskNullKey() throws Exception {
        // Create an instance of the class under test (it has a public no‑arg constructor)
        ConcurrentNavigableMapNullSafe<String, String> map = new ConcurrentNavigableMapNullSafe<>();

        // Obtain the protected method via reflection
        Method maskNullKey = ConcurrentNavigableMapNullSafe.class
                .getDeclaredMethod("maskNullKey", Object.class);
        maskNullKey.setAccessible(true);

        // Obtain the sentinel object used for null keys
        Field sentinelField = ConcurrentNavigableMapNullSafe.class
                .getDeclaredField("NULL_KEY_SENTINEL");
        sentinelField.setAccessible(true);
        Object sentinel = sentinelField.get(null);   // static field, instance not required

        // 1. When the key is null the sentinel should be returned
        Object resultForNull = maskNullKey.invoke(map, (Object) null);
        assertSame("maskNullKey(null) should return the NULL_KEY_SENTINEL", sentinel, resultForNull);

        // 2. When the key is non‑null the same key should be returned unchanged
        String key = "testKey";
        Object resultForKey = maskNullKey.invoke(map, key);
        assertEquals("maskNullKey(non‑null) should return the original key", key, resultForKey);
        assertNotSame("Result should not be the sentinel for a non‑null key", sentinel, resultForKey);
    }
}
