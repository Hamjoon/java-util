package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.ConcurrentSkipListMap;

public class ConcurrentNavigableMapNullSafe_unmaskNullKey_2_SBTest {

    @Test
    public void testUnmaskNullKey() throws Exception {
        // Create a concrete instance of the class (it wraps a real ConcurrentNavigableMap)
        ConcurrentNavigableMapNullSafe<String, String> map =
                new ConcurrentNavigableMapNullSafe<>(new ConcurrentSkipListMap<String, String>());

        // Access the protected method via reflection
        Method unmaskMethod = ConcurrentNavigableMapNullSafe.class
                .getDeclaredMethod("unmaskNullKey", Object.class);
        unmaskMethod.setAccessible(true);

        // Obtain the sentinel object used to represent a null key
        Field sentinelField = ConcurrentNavigableMapNullSafe.class
                .getDeclaredField("NULL_KEY_SENTINEL");
        sentinelField.setAccessible(true);
        Object nullKeySentinel = sentinelField.get(null);

        // 1. When the masked key is the sentinel, the method must return null
        Object resultForSentinel = unmaskMethod.invoke(map, nullKeySentinel);
        assertNull("unmaskNullKey should return null for the sentinel value", resultForSentinel);

        // 2. For any other key the method should return the key itself (same instance)
        String regularKey = "regularKey";
        Object resultForRegular = unmaskMethod.invoke(map, regularKey);
        assertSame("unmaskNullKey should return the original key instance for non‑sentinel values",
                regularKey, resultForRegular);
    }
}
