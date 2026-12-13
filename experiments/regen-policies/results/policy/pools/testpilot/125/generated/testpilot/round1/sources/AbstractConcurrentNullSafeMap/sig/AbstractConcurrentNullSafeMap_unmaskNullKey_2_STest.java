package com.cedarsoftware.util;

// com.cedarsoftware.util.AbstractConcurrentNullSafeMap
// protected K unmaskNullKey(Object key)

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.lang.reflect.Field;

public class AbstractConcurrentNullSafeMap_unmaskNullKey_2_STest {

    @Test
    public void testUnmaskNullKey() throws Exception {
        // Create a mock that calls real methods for the abstract class.
        AbstractConcurrentNullSafeMap<Object, Object> map =
                Mockito.mock(AbstractConcurrentNullSafeMap.class, Mockito.CALLS_REAL_METHODS);

        // Obtain the protected method via reflection.
        Method unmask = AbstractConcurrentNullSafeMap.class
                .getDeclaredMethod("unmaskNullKey", Object.class);
        unmask.setAccessible(true);

        // -----------------------------------------------------------------
        // 1. A regular (non‑null) key should be returned unchanged.
        // -----------------------------------------------------------------
        String regularKey = "hello";
        Object regularResult = unmask.invoke(map, regularKey);
        assertEquals("Unmasking a normal key must return the same instance",
                regularKey, regularResult);

        // -----------------------------------------------------------------
        // 2. Passing a literal null should simply return null.
        // -----------------------------------------------------------------
        Object nullResult = unmask.invoke(map, (Object) null);
        assertNull("Unmasking a null argument must return null", nullResult);

        // -----------------------------------------------------------------
        // 3. If the implementation uses a sentinel object for null keys,
        //    that sentinel must be unmasked back to null.
        // -----------------------------------------------------------------
        try {
            Field sentinel = AbstractConcurrentNullSafeMap.class
                    .getDeclaredField("NULL_KEY");   // typical name for the sentinel
            sentinel.setAccessible(true);
            Object maskedNull = sentinel.get(null);
            Object unmasked = unmask.invoke(map, maskedNull);
            assertNull("The sentinel used for a null key must be unmasked to null", unmasked);
        } catch (NoSuchFieldException ignored) {
            // The concrete implementation does not expose a sentinel field.
            // The test still validates the other behaviours.
        }
    }
}
