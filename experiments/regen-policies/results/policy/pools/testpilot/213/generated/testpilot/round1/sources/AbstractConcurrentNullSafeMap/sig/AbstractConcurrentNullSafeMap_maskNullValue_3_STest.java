package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import org.mockito.Mockito;

/**
 * Tests the protected {@code maskNullValue(V)} method of {@link AbstractConcurrentNullSafeMap}.
 * The method should replace a {@code null} value with an internal sentinel object,
 * while leaving non‑null values unchanged.
 */
public class AbstractConcurrentNullSafeMap_maskNullValue_3_STest {

    @Test
    public void testMaskNullValue() throws Exception {
        // Create a real‑method mock of the abstract class so we can invoke the protected method.
        AbstractConcurrentNullSafeMap<String, String> map =
                Mockito.mock(AbstractConcurrentNullSafeMap.class, Mockito.CALLS_REAL_METHODS);

        // Obtain the protected method via reflection.
        Method maskMethod = AbstractConcurrentNullSafeMap.class
                .getDeclaredMethod("maskNullValue", Object.class);
        maskMethod.setAccessible(true);

        // Invoke with a null value – should return a non‑null sentinel.
        Object sentinel1 = maskMethod.invoke(map, (Object) null);
        assertNotNull("Sentinel for null must not be null", sentinel1);

        // Invoke again with null – should return the same sentinel instance.
        Object sentinel2 = maskMethod.invoke(map, (Object) null);
        assertSame("Sentinel should be the same instance for repeated nulls", sentinel1, sentinel2);

        // Invoke with a non‑null value – should return the original value unchanged.
        String nonNull = "testValue";
        Object result = maskMethod.invoke(map, nonNull);
        assertSame("Non‑null value must be returned unchanged", nonNull, result);
    }
}
