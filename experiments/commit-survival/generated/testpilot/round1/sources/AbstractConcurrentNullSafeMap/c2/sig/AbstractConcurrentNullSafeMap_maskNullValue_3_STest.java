package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_maskNullValue_3_STest {

    @Test
    public void testMaskNullValue() throws Exception {
        // Create a mock of the abstract class that calls real methods for non‑abstract ones.
        @SuppressWarnings("unchecked")
        AbstractConcurrentNullSafeMap<String, String> map =
                (AbstractConcurrentNullSafeMap<String, String>) Mockito.mock(
                        AbstractConcurrentNullSafeMap.class,
                        Mockito.CALLS_REAL_METHODS);

        // Access the protected maskNullValue method via reflection.
        Method maskMethod = AbstractConcurrentNullSafeMap.class
                .getDeclaredMethod("maskNullValue", Object.class);
        maskMethod.setAccessible(true);

        // 1. Passing null should return a non‑null sentinel object.
        Object sentinel1 = maskMethod.invoke(map, (Object) null);
        Object sentinel2 = maskMethod.invoke(map, (Object) null);
        assertNotNull("maskNullValue(null) should not return null", sentinel1);
        assertSame("maskNullValue(null) should return the same sentinel each time", sentinel1, sentinel2);

        // 2. Passing a non‑null value should return the value itself.
        String original = "testValue";
        Object returned = maskMethod.invoke(map, original);
        assertEquals("maskNullValue(non‑null) should return the original value", original, returned);
        assertNotSame("Returned value for non‑null should not be the sentinel object", sentinel1, returned);
    }
}
