package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Constructor;

public class ConcurrentNavigableMapNullSafe_unmaskNullKey_2_SBTest {

    @Test
    public void testUnmaskNullKey() throws Exception {
        // Obtain the sentinel object used to represent a null key
        Field sentinelField = ConcurrentNavigableMapNullSafe.class.getDeclaredField("NULL_KEY_SENTINEL");
        sentinelField.setAccessible(true);
        Object sentinel = sentinelField.get(null);

        // Create an instance of the class (it has a no‑arg constructor; if not, adjust accordingly)
        Constructor<ConcurrentNavigableMapNullSafe> ctor =
                ConcurrentNavigableMapNullSafe.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        ConcurrentNavigableMapNullSafe<?, ?> mapInstance = ctor.newInstance();

        // Access the protected method via reflection
        Method unmaskMethod = ConcurrentNavigableMapNullSafe.class
                .getDeclaredMethod("unmaskNullKey", Object.class);
        unmaskMethod.setAccessible(true);

        // 1. When the masked key is the sentinel, the method must return null
        Object resultSentinel = unmaskMethod.invoke(mapInstance, sentinel);
        assertNull("unmaskNullKey should return null for the sentinel value", resultSentinel);

        // 2. When the masked key is a regular (non‑sentinel) object, it should be returned unchanged
        String regularKey = "regularKey";
        Object resultRegular = unmaskMethod.invoke(mapInstance, regularKey);
        assertEquals("unmaskNullKey should return the original key when it is not the sentinel",
                regularKey, resultRegular);
    }
}
