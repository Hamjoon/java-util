package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentSkipListMap;
import java.lang.reflect.Method;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code unmaskNullKey(Object)} method of {@link ConcurrentNavigableMapNullSafe}.
 * The method is accessed via reflection because it is not public.
 */
public class ConcurrentNavigableMapNullSafe_unmaskNullKey_2_STest {

    @Test
    public void testUnmaskNullKey() throws Exception {
        // Create a concrete instance of the class (it is not abstract in the current library version)
        ConcurrentNavigableMapNullSafe<String, String> mapNullSafe =
                new ConcurrentNavigableMapNullSafe<>(new ConcurrentSkipListMap<>());

        // Obtain the protected method via reflection
        Method unmaskMethod = ConcurrentNavigableMapNullSafe.class
                .getDeclaredMethod("unmaskNullKey", Object.class);
        unmaskMethod.setAccessible(true);

        // Obtain the internal mask object used for null keys (usually a private static final field)
        Field maskField = ConcurrentNavigableMapNullSafe.class
                .getDeclaredField("NULL_KEY");
        maskField.setAccessible(true);
        Object nullMask = maskField.get(null); // static field, instance is null

        // 1. When the mask object is supplied, the method should return null.
        Object resultForMask = unmaskMethod.invoke(mapNullSafe, nullMask);
        assertNull("unmaskNullKey should return null for the internal null mask", resultForMask);

        // 2. When a regular (non‑masked) key is supplied, the method should return the same key.
        String regularKey = "regularKey";
        Object resultForRegular = unmaskMethod.invoke(mapNullSafe, regularKey);
        assertEquals("unmaskNullKey should return the original key when it is not the mask",
                regularKey, resultForRegular);
    }
}
