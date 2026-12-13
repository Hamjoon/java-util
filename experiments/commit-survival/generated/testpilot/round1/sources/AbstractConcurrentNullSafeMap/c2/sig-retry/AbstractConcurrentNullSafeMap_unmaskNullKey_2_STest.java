package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_unmaskNullKey_2_STest {

    @Test
    public void testUnmaskNullKey() throws Exception {
        // Create a real‑method mock of the abstract class so we can invoke the protected methods.
        AbstractConcurrentNullSafeMap<Object, Object> map =
                Mockito.mock(AbstractConcurrentNullSafeMap.class, Mockito.CALLS_REAL_METHODS);

        // Obtain the sentinel that represents a masked null key by calling the protected maskNullKey method.
        Method maskMethod = AbstractConcurrentNullSafeMap.class
                .getDeclaredMethod("maskNullKey", Object.class);
        maskMethod.setAccessible(true);
        Object nullSentinel = maskMethod.invoke(map, null);   // passing null should return the sentinel

        // Access the protected unmaskNullKey method via reflection.
        Method unmaskMethod = AbstractConcurrentNullSafeMap.class
                .getDeclaredMethod("unmaskNullKey", Object.class);
        unmaskMethod.setAccessible(true);

        // 1. When the sentinel is supplied, the method must return null.
        Object unmaskedNull = unmaskMethod.invoke(map, nullSentinel);
        assertNull("unmaskNullKey should return null for the internal null sentinel", unmaskedNull);

        // 2. When a regular (non‑null) key is supplied, it must be returned unchanged.
        String regularKey = "regularKey";
        Object unmaskedRegular = unmaskMethod.invoke(map, regularKey);
        assertEquals("unmaskNullKey should return the original key when it is not the sentinel",
                regularKey, unmaskedRegular);
    }
}
