package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import org.mockito.Mockito;

public class AbstractConcurrentNullSafeMap_maskNullValue_3_SBTest {

    @Test
    public void testMaskNullValue() throws Exception {
        // Create a mock of the abstract class that will invoke real methods.
        AbstractConcurrentNullSafeMap<Object, Object> map =
                Mockito.mock(AbstractConcurrentNullSafeMap.class, Mockito.CALLS_REAL_METHODS);

        // Access the protected method via reflection.
        Method maskMethod = AbstractConcurrentNullSafeMap.class
                .getDeclaredMethod("maskNullValue", Object.class);
        maskMethod.setAccessible(true);

        // When the value is null the sentinel should be returned.
        Object nullResult = maskMethod.invoke(map, new Object[]{null});
        assertSame(AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE, nullResult);

        // When the value is non‑null the same instance should be returned.
        String value = "testValue";
        Object nonNullResult = maskMethod.invoke(map, value);
        assertSame(value, nonNullResult);
    }
}
