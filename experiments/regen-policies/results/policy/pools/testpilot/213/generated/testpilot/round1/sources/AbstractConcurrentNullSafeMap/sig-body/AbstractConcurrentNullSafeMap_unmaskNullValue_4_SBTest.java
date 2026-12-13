package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Method;

/**
 * Tests the protected {@code unmaskNullValue(Object)} method of
 * {@link AbstractConcurrentNullSafeMap}. The method should return {@code null}
 * when the supplied value is the internal {@code NullSentinel.NULL_VALUE},
 * otherwise it should return the value itself (cast to the generic type).
 */
public class AbstractConcurrentNullSafeMap_unmaskNullValue_4_SBTest {

    @Test
    public void testUnmaskNullValue() throws Exception {
        // Create a mock that calls real methods (the class has a no‑arg constructor)
        AbstractConcurrentNullSafeMap<Object, Object> map =
                Mockito.mock(AbstractConcurrentNullSafeMap.class, Mockito.CALLS_REAL_METHODS);

        // Obtain the protected method via reflection
        Method unmaskMethod = AbstractConcurrentNullSafeMap.class
                .getDeclaredMethod("unmaskNullValue", Object.class);
        unmaskMethod.setAccessible(true);

        // 1. Normal (non‑sentinel) value should be returned unchanged
        String normal = "regularValue";
        Object normalResult = unmaskMethod.invoke(map, normal);
        assertEquals("The method should return the original value when it is not the sentinel",
                normal, normalResult);

        // 2. Sentinel value should be unmasked to null
        // The sentinel is a static inner class: AbstractConcurrentNullSafeMap.NullSentinel
        Class<?> sentinelClass = Class.forName(
                "com.cedarsoftware.util.AbstractConcurrentNullSafeMap$NullSentinel");
        Object sentinelInstance = sentinelClass.getField("NULL_VALUE").get(null);
        Object sentinelResult = unmaskMethod.invoke(map, sentinelInstance);
        assertNull("The sentinel value must be converted to null", sentinelResult);
    }
}
