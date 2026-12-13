package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import org.mockito.Mockito;

/**
 * Tests the protected {@code unmaskNullValue(Object)} method of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_unmaskNullValue_4_SBTest {

    @Test
    public void testUnmaskNullValue() throws Exception {
        // Create a mock that calls real methods so we have an instance to invoke the protected method on.
        AbstractConcurrentNullSafeMap<String, String> map =
                Mockito.mock(AbstractConcurrentNullSafeMap.class, Mockito.CALLS_REAL_METHODS);

        // Obtain the protected method via reflection.
        Method unmaskMethod = AbstractConcurrentNullSafeMap.class
                .getDeclaredMethod("unmaskNullValue", Object.class);
        unmaskMethod.setAccessible(true);

        // 1. When the value is not the sentinel, the method should return the value unchanged.
        String normalValue = "testValue";
        Object returnedNormal = unmaskMethod.invoke(map, normalValue);
        assertEquals("The method should return the original non‑sentinel value.", normalValue, returnedNormal);

        // 2. When the value is the NullSentinel, the method should return null.
        Object sentinel = AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE;
        Object returnedSentinel = unmaskMethod.invoke(map, sentinel);
        assertNull("The method should convert the NullSentinel to null.", returnedSentinel);
    }
}
